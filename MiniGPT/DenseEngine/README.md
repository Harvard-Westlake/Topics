<div align="center">

# From Glass Box to Engine
*<font color="#8b949e">The dense engine is the same arithmetic as the receipt engine, with the receipts grouped into loops over plain arrays.</font>*

</div>

---

> Your attention head learned its rule, and you waited for it. Every multiply and every add made a new object, and the head had only 457 dials. The final machine has about a hundred times as many, and the archive is far longer than 48 tickets.

## <font color="#388bfd">Question to Carry</font>

> **How can the same learning run fast without hiding what it does?**

## <font color="#388bfd">Count the Receipts</font>

Take the smallest layer worth counting: three inputs feeding two neurons, each output squared into a loss.

- Three inputs, six weights, and two biases are 11 receipts before anything is computed.
- Each neuron multiplies three times, adds three times, passes the gate, and squares its output: 8 receipts.
- One more add joins the two squares into the loss.

That is $11 + 8 + 8 + 1 = 28$ receipts for a layer you can draw on a napkin. Now make the layer square, with as many neurons as inputs:

| Layer width | Dials | Receipts for one forward pass |
|---:|---:|---:|
| 8 | 72 | 231 |
| 32 | 1,056 | 3,231 |
| 128 | 16,512 | 49,791 |

Four times the width costs about sixteen times the receipts: the count grows with the **square** of the width, about three receipts per weight. One window of the final model would create more than a million.

A receipt is an object. Java has to find memory for it, fill it in, link it to its ingredients, and later throw it away. The arithmetic inside it is one multiply.

## <font color="#388bfd">Same Numbers, Different Bookkeeping</font>

A layer's weights already form a grid. Store the grid as one `double[]`, row after row, and the whole forward pass is a loop that makes no objects:

```text
for each neuron:
    sum = bias[neuron]
    for each source:
        sum += weight[neuron][source] * input[source]
    output[neuron] = max(0, sum)
```

The backward pass is a second loop over a second set of arrays, one **blame array** beside every value array. It says nothing the receipts did not already say:

| What Chapter 6's receipts did | The same thing as a loop |
|---|---|
| A multiply receipt sent blame to the weight: the other ingredient times the blame arriving | `weightBlame[neuron][source] += input[source] * sumBlame[neuron]` |
| The same multiply sent blame to the input | `inputBlame[source] += weight[neuron][source] * sumBlame[neuron]` |
| An add receipt passed blame through unchanged | the bias collects `sumBlame[neuron]` |
| A silenced gate returned its blame to sender | `sumBlame[neuron]` is 0 when `output[neuron]` is 0 |

Two habits make the loops safe:

- **Keep what backward will need.** The backward loop reads the inputs and the outputs of the forward loop, so the layer saves them. That saved copy is a forward cache.
- **Always `+=`, never `=`.** A card used twice still collects two envelopes into one mailbox (Chapter 6). The loop must accumulate exactly as the receipts did.

You will see this layer written $y = Wx$ in other courses. That notation names the forward loop above and nothing more.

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

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Count the receipts one layer creates and say how that count grows with its width.
- [ ] Write a layer's forward and backward passes as loops over plain arrays.
- [ ] Prove the loops correct by matching the scalar engine on every score and every blame.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Find one hidden allocation inside an innermost loop, remove it, and measure what it cost.

---

[Assignment](ASSIGNMENT.md)

← [Learning What to Look For](../SingleHeadAttention/) | Next: [A Team of Readers](../TransformerBlock/)
