<div align="center">

# From Glass Box to Engine
*<font color="#8b949e">The dense engine is the same arithmetic as the receipt engine, with the receipts grouped into loops over plain arrays.</font>*

</div>

---

> Your attention head learned its rule, and you waited for it. Every multiply and every add made a new object, and the head had only 457 dials. The final machine has about a hundred times as many, and the archive is far longer than 48 tickets.

## <font color="#388bfd">Question to Carry</font>

> **How can the same learning run fast without hiding what it does?**

**Worksheet:** this chapter has a printable [worksheet](WORKSHEET.md). Stop at each Worksheet line below and do the questions it names.

## <font color="#388bfd">Count the Receipts</font>

Take the smallest layer worth counting: three inputs feeding two neurons, each output squared into a loss. Here it is with the numbers the demo further down this page uses. Each row is one neuron, and each weight sits under the input it multiplies:

| | Weight on input 0 (holds 1) | Weight on input 1 (holds 2) | Weight on input 2 (holds 3) | Bias |
|---|---:|---:|---:|---:|
| **Neuron 0** | 0.5 | −1 | 0.5 | 0.5 |
| **Neuron 1** | 1 | 0.5 | −1 | −0.5 |

One pass forward, traced the way Chapter 5 traced a unit:

```text
neuron 0:    0.5 + (0.5)(1) + (-1)(2) + (0.5)(3)  =  0.5     gate: max(0,  0.5) = 0.5     squared: 0.25
neuron 1:   -0.5 + (1)(1)   + (0.5)(2) + (-1)(3)  = -1.5     gate: max(0, -1.5) = 0       squared: 0
loss:        0.25 + 0 = 0.25
```

Every number in the table, and every multiply, add, gate, and square in those lines, is one receipt in Chapter 6's engine:

- Three inputs, six weights, and two biases are 11 receipts before anything is computed.
- Each neuron multiplies three times, adds three times, passes the gate, and squares its output: 8 receipts.
- One more add joins the two squares into the loss.

That is $11 + 8 + 8 + 1 = 28$ receipts for a layer you can draw on a napkin. Now make the layer square, with as many neurons as inputs. That one count is the layer's **width**. At width 8 there are $8 \times 8 = 64$ weights and 8 biases, which is 72 dials. The same counting gives 231 receipts: 80 for the inputs, weights, and biases, 18 for each of the 8 neurons, and 7 adds to join the squares.

| Layer width | Dials | Receipts for one forward pass |
|---:|---:|---:|
| 8 | 72 | 231 |
| 32 | 1,056 | 3,231 |
| 128 | 16,512 | 49,791 |

Four times the width costs about sixteen times the receipts: the count grows with the **square** of the width, about three receipts per weight. One window of the final model would create more than a million.

A receipt is an object. Java has to find memory for it (that request is called an **allocation**), fill it in, link it to its ingredients, and later throw it away. The arithmetic inside it is one multiply.

**Worksheet:** to see if you understand counting receipts, do [questions 8.1 to 8.5](WORKSHEET.md).

## <font color="#388bfd">Same Numbers, Different Bookkeeping</font>

A layer's weights already form a grid: the table above has one row for each neuron and one column for each input. Store the grid as one `double[]`, row after row:

| Slot in the array | 0 | 1 | 2 | 3 | 4 | 5 |
|---|---:|---:|---:|---:|---:|---:|
| Weight stored there | 0.5 | −1 | 0.5 | 1 | 0.5 | −1 |
| Whose weight it is | neuron 0, input 0 | neuron 0, input 1 | neuron 0, input 2 | neuron 1, input 0 | neuron 1, input 1 | neuron 1, input 2 |

Keeping a grid in this order, the whole first row and then the whole second, is called row-major storage. Every row is 3 weights long, so the weight neuron 1 uses for input 0 sits at slot $1 \times 3 + 0 = 3$. The loops on this page write that slot as `weight[neuron][source]`, where `source` is the number of the input being weighed. With the numbers stored this way, the whole forward pass is a loop that makes no objects:

```text
for each neuron:
    sum = bias[neuron]
    for each source:
        sum += weight[neuron][source] * input[source]
    output[neuron] = max(0, sum)
```

**Worksheet:** to see if you understand the stored grid and the forward loop, do [questions 8.6 to 8.8](WORKSHEET.md).

The backward pass is a second loop over a second set of arrays, one **blame array** beside every value array. Here are both sets for the layer above, after one pass forward and one pass backward:

| Values | What they hold | The blame array beside them |
|---|---|---|
| `input` | the three inputs: `[1, 2, 3]` | `inputBlame`: `[0.5, −1, 0.5]` |
| `weight` | the grid, row after row: `[0.5, −1, 0.5, 1, 0.5, −1]` | `weightBlame`: `[1, 2, 3, 0, 0, 0]` |
| `bias` | one bias for each neuron: `[0.5, −0.5]` | the blame on each bias: `[1, 0]` |
| `sum` | each neuron's total before the gate: `[0.5, −1.5]` | `sumBlame`: `[1, 0]` |
| `output` | each neuron's value after the gate: `[0.5, 0]` | the blame on each output: `[1, 0]` |

Blame enters at the outputs. Each output was squared, and Chapter 6's square sends back two envelopes that add up to 2 × output: 1 for neuron 0 and 0 for neuron 1. Neuron 0's gate is awake, so its 1 passes on to its sum. Neuron 1's gate is silenced, so its sum gets 0. Those two numbers are `sumBlame`, and every other blame in the table is built from them. The backward loop says nothing the receipts did not already say:

| What Chapter 6's receipts did | The same thing as a loop | On the layer above |
|---|---|---|
| A multiply receipt sent blame to the weight: the other ingredient times the blame arriving | `weightBlame[neuron][source] += input[source] * sumBlame[neuron]` | neuron 0, input 2: $3 \times 1 = 3$ |
| The same multiply sent blame to the input | `inputBlame[source] += weight[neuron][source] * sumBlame[neuron]` | input 1: $(-1)(1) + (0.5)(0) = -1$ |
| An add receipt passed blame through unchanged | the bias collects `sumBlame[neuron]` | the two biases get 1 and 0 |
| A silenced gate returned its blame to sender | `sumBlame[neuron]` is 0 when `output[neuron]` is 0 | neuron 1: its output is 0, so its `sumBlame` is 0 |

Two habits make the loops safe:

- **Keep what backward will need.** The backward loop reads the inputs and the outputs of the forward loop, so the layer saves them. That saved copy is a forward cache. Watch what you save: `double[] saved = input;` copies nothing. It gives one array a second name, so a later write to `input` changes what `saved` reads. Two names for one array is called aliasing.
- **Always `+=`, never `=`.** A card used twice still collects two envelopes into one mailbox (Chapter 6). The loop must accumulate exactly as the receipts did.

You will see this layer written $y = Wx$ in other courses. That notation names the forward loop above and nothing more. Its three letters, on the layer above:

| Symbol | Read it as | In the layer above | In the loop |
|---|---|---|---|
| $x$ | the inputs, in order | `[1, 2, 3]` | `input` |
| $W$ | the grid of weights, one row for each neuron | rows `[0.5, −1, 0.5]` and `[1, 0.5, −1]` | `weight` |
| $y$ | one total for each neuron: its row of $W$ weighed against $x$ and added up | `[0, −1]`, before the bias and the gate | what the inner loop adds to `sum` |

**Worksheet:** to see if you understand the blame arrays, the backward loop, and the $y = Wx$ notation, do [questions 8.9 to 8.15](WORKSHEET.md).

[Glass Box and Engine](https://harvard-westlake.github.io/Topics/MiniGPT/DenseEngine/demos/glass-box-and-engine.html) ([source](demos/glass-box-and-engine.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Race the Two Engines</strong></summary>

*Concept: Run one layer both ways and check that every number matches while only the time changes.*

![Two panels side by side. On the left, labeled glass box, a layer is drawn as 28 small separate boxes, one per receipt. On the right, labeled engine, the same layer is drawn as two solid strips, one array of values and one array of blame. An equals sign between the panels is labeled same scores, same blame, and a time bar under each panel is long on the left and short on the right.](assets/receipts-become-arrays.svg)

## Task

1. Open [Glass Box and Engine](https://harvard-westlake.github.io/Topics/MiniGPT/DenseEngine/demos/glass-box-and-engine.html). Before you press anything, count on paper how many receipts the three-input, two-neuron layer needs.
2. Press **One operation** until both sides finish. Record the receipt total and the largest difference between the two versions.
3. The square layers of width 8 and 32 need 231 and 3,231 receipts. Predict the count for width 128, then press **128** and check.
4. Run the race at widths 8, 32, and 128. Record the "engine is faster by" number for each on your machine.
5. Write one sentence naming the column that changed between the two engines and the columns that did not.

*(Standalone file: [activities/01-race-the-two-engines.md](activities/01-race-the-two-engines.md))*

</details>

## <font color="#388bfd">Two Engines, Two Jobs</font>

The two versions need names. Chapter 6's engine keeps one receipt for every single number, and a single number is called a scalar, so it is the **scalar engine**. The loops keep their numbers packed side by side in plain arrays, and numbers packed that way are called dense, so the loops are the **dense engine**.

The scalar engine does not retire. It changes jobs.

| Engine | Its job from now on | Why it is the right tool |
|---|---|---|
| Scalar (receipts) | The referee | It needs no backward formulas, so it cannot share your mistake in one |
| Dense (loops) | The trainer | It makes no objects in its inner loops |

Every backward loop you write this week is hand-written, which means every one can be wrong. The check is the same for all of them:

1. Build one tiny model twice, once on each engine, with the same starting dials.
2. Run one flashcard forward and backward on both.
3. Compare every score, the loss, and the blame on every dial.

On the demo's layer the largest difference over every blame is exactly 0: both engines do the same additions in the same order. When your loops visit numbers in a different order, expect a gap near $10^{-12}$. A gap near $10^{-3}$ is a bug.

Once the layers agree, rerun Chapter 7's head on the dense engine from the same starting dials. Full-batch training has no randomness, so the loss must match the scalar run step for step. The only number allowed to change is the time.

| Term | Definition |
|---|---|
| Grid (matrix) | A rectangle of numbers with rows and columns. |
| Row-major storage | Keeping a grid in one array, the whole first row, then the whole second row. |
| Blame array | An array the same shape as a value array, holding the blame on each value. |
| Forward cache | Numbers a layer saves on the way forward because its backward loop needs them. |
| Allocation | Asking Java for memory for a new object or array. |
| Aliasing | Two names that point at the same array, so a write through one changes the other. |

> **Misconception:** The dense engine is not a different model: it is a faster way to carry out the same arithmetic.

**Worksheet:** to see if you understand the two engines and the check between them, do [questions 8.16 to 8.20](WORKSHEET.md).

Part 2 of the [worksheet](WORKSHEET.md) (questions 8.21 to 8.32) asks every idea once more on a layer you have not seen. Do it with this page closed.

## <font color="#388bfd">Worksheet Answers - Part 1</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**Count the Receipts**

1. **8.1:** already have receipts: the 3 inputs, 6 weights, and 2 biases are 11 receipts before anything is computed. How many inputs and neurons it has: every operation makes a receipt whatever numbers pass through it, a silenced gate included.
2. **8.2:** 3, 6, and 2, then 8 for each neuron (3 multiplies, 3 adds, 1 gate, 1 square), then 1. Total $11 + 8 + 8 + 1 = 28$.
3. **8.3:** $8 + 64 + 8 = 80$. One neuron makes 8 multiplies, 8 adds, 1 gate, and 1 square, which is 18, so eight neurons make 144. Seven adds join the squares. Total $80 + 144 + 7 = 231$. Dials: $64 + 8 = 72$.
4. **8.4:** the width is multiplied by 4, and the lesson rounds 15.4 to sixteen. The weights grow that fast: there are width × width of them, so four times the width is sixteen times the weights. One weight causes three receipts: its own, the multiply that uses it, and the add that puts that product into the sum.
5. **8.5:** find memory for it, fill it in, link it to its ingredients, and later throw it away. The arithmetic inside is one multiply. Asking for the memory is an allocation.

**The forward loop**

1. **8.6:** no. It uses the same 3 inputs, 6 weights, and 2 biases. Only the bookkeeping changed: the numbers sit in plain arrays, and no object is made for each operation.
2. **8.7:** `0.5, −1, 0.5, 1, 0.5, −1`. Slot 3. The rule is slot = neuron × 3 + source, because each row holds 3 weights.
3. **8.8:** neuron 0: `1, −1, 0.5`, output 0.5, squared 0.25. Neuron 1: `0.5, 1.5, −1.5`, output 0, squared 0. Loss $0.25 + 0 = 0.25$. The loop made 0 objects, and Chapter 6's engine made 28 receipts.

**The backward loop**

1. **8.9:** no. It writes only into blame arrays: one beside each value array, the same shape as it.
2. **8.10:** neuron 0: blame 1 arrives, the gate is awake, `sumBlame` is 1. Neuron 1: blame 0 arrives, the gate is silenced, `sumBlame` is 0. With a blame of 5 it would still be 0, because a silenced gate returns its blame to sender.
3. **8.11:** neuron 0: `1, 2, 3`. Neuron 1: `0, 0, 0`. For the 3, the other ingredient is input 2, which holds 3, and the blame arriving is neuron 0's `sumBlame`, 1. Neuron 1's `sumBlame` is 0, so every product in its row is 0.
4. **8.12:** from neuron 0: `0.5, −1, 0.5`. From neuron 1: `0, 0, 0`. Added: `0.5, −1, 0.5`. The biases get 1 and 0.
5. **8.13:** `0, 0, 0`. Neuron 1 wrote last, and its envelopes, all 0, replaced neuron 0's envelopes `0.5, −1, 0.5`.
6. **8.14:** `output`, to tell whether each gate was silenced, and `input`, the other ingredient in the weight blame. The saved copy is the forward cache. `saved[0]` reads 9, because `saved` and `input` are two names for one array: aliasing.
7. **8.15:** $W$ is the grid of weights, two rows of three. $x$ is the three inputs, `1, 2, 3`. $y$ is one total for each neuron, `0, −1`, before the bias and the gate.

**Two Engines, Two Jobs**

1. **8.16:** the same dials; the time.
2. **8.17:** scalar: the referee, because it needs no backward formulas and so cannot share your mistake in one. Dense: the trainer, because it makes no objects in its inner loops.
3. **8.18:** build one tiny model twice, once on each engine, with the same starting dials. Run one flashcard forward and backward on both. Compare every score, the loss, and the blame on every dial.
4. **8.19:** exactly 0: both engines did the same additions in the same order. About $10^{-12}$: the loops visited the numbers in a different order, which changes only the last digits. About $10^{-3}$: a bug.
5. **8.20:** the dense engine is the same model doing the same arithmetic, so the loss is the same at every step. Full-batch training has no randomness, so nothing can pull the two runs apart. Only the time changes.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Count the receipts one layer creates and say how that count grows with its width.
- [ ] Write a layer's forward and backward passes as loops over plain arrays.
- [ ] Prove the loops correct by matching the scalar engine on every score and every blame.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Find one hidden allocation inside an innermost loop, remove it, and measure what it cost.

---

[Assignment](ASSIGNMENT.md)

← [Learning What to Look For](../SingleHeadAttention/) | Next: [A Team of Readers](../TransformerBlock/)
