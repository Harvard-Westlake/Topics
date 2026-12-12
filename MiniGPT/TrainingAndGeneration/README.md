<div align="center">

# The Machine Writes
*<font color="#8b949e">Training grades every position of a window at once, and writing feeds the machine its own picks back in, one token at a time.</font>*

</div>

---

> The machine can find Order A wherever it was written. It has still never produced a single token on its own. Every forecast so far was graded against an answer sheet and thrown away.

## <font color="#388bfd">Question to Carry</font>

> **What changes when the machine reads its own writing instead of the archive?**

**Worksheet:** this chapter has a printable [worksheet](WORKSHEET.md). Stop at each Worksheet line below and do the questions it names.

## <font color="#388bfd">Every Position Is a Flashcard</font>

Until now one ticket was one flashcard: only the token after the question was graded. That wastes most of the ticket. Slide the ticket one step against itself:

```text
position   0          1          2          3          4          5          6
ticket     A          pineapple  B          pepperoni  ?          A          pineapple

input      A          pineapple  B          pepperoni  ?          A
target     pineapple  B          pepperoni  ?          A          pineapple
```

Read the column under position 2. The machine has read `A pineapple B`, and its target is `pepperoni`, the token at position 3 of the ticket. The causal mask already guarantees that position 2 cannot see position 3, so position 2 can be graded on guessing it.

A ticket of seven tokens is six flashcards, graded in one pass: each column of the input and target rows is one. The same shift turns a window of 32 archive tokens into 32 flashcards, because the last target is the archive token that comes right after the window.

**Worksheet:** to see if you understand the shift, do [questions 10.1 to 10.4](WORKSHEET.md).

Train the two-block machine this way on every ticket and the loss stops at 0.6825. That looks like failure next to Chapter 9's losses near zero. It is not. Look at the loss one position at a time:

| The machine has read | It must guess | Can it know? | Best possible loss |
|---|---|---|---:|
| `A` | the first topping | No: any of six | $\ln 6 = 1.792$ |
| `A pineapple` | the other label | Yes | $0$ |
| `A pineapple B` | the second topping | No: any of the other five | $\ln 5 = 1.609$ |
| `A pineapple B pepperoni` | the question mark | Yes | $0$ |
| `… ?` | which label is asked | No: either of two | $\ln 2 = 0.693$ |
| `… ? A` | the answer | Yes | $0$ |

The last column is Chapter 4's loss on the best forecast the machine could give. Six toppings that are equally likely get a chance of $\frac{1}{6}$ each, and the loss on a chance of $\frac{1}{6}$ is $-\ln \frac{1}{6} = \ln 6$. A token that can be known gets a chance of 1, and $-\ln 1 = 0$.

The average of those six floors is $0.6824$. The machine reached $0.6825$.

**Loss measures surprise, and some surprise belongs to the data.** No amount of training can tell the machine which topping a customer is about to order. This is Chapter 4's floor again, now visible position by position. A falling loss tells you the machine is learning. Only a floor tells you when it has finished.

**Worksheet:** to see if you understand the floor, do [questions 10.5 to 10.9](WORKSHEET.md).

## <font color="#388bfd">It Writes by Reading Its Own Picks</font>

Writing uses the same machine and the same dials, with no answer sheet:

1. Read everything written so far and forecast the next token.
2. Draw one token from the forecast.
3. Append it and go back to step 1.

Step 3 is the new part. While training, the machine always read the true archive. While writing, it reads its own earlier picks, so an odd pick becomes part of the context it must continue from.

**Worksheet:** to see if you understand how the machine writes, do [questions 10.10 to 10.12](WORKSHEET.md).

One number reshapes the forecast before the draw: divide every unrestricted score by it, then apply softmax as usual. Here are three unrestricted scores, `2, 1, 0`, divided three ways:

| Divide every score by | The scores become | The forecast after softmax | What changed |
|---:|---|---|---|
| 0.5 | `4, 2, 0` | `0.867, 0.117, 0.016` | Sharper: the likeliest token takes more. |
| 1 | `2, 1, 0` | `0.665, 0.245, 0.090` | Nothing: this is the forecast as it is. |
| 2 | `1, 0.5, 0` | `0.506, 0.307, 0.186` | Flatter: the three chances move toward equal. |

The number you divide by is the **temperature**. Nothing can be divided by 0, so a temperature of 0 is read as a rule instead: skip the draw and take the likeliest token.

The trained machine wrote 500 tickets at each temperature. A ticket is **well formed** when it has the shape of a real ticket: a label, a topping, the other label, a topping, the question mark, a label. It answers its own question correctly when its last token is the topping written after the label it asked about.

| Temperature | What it does to the forecast | 500 tickets written by the trained machine |
|---:|---|---|
| 0 | always takes the likeliest token | every ticket identical for a given start |
| 1 | uses the forecast as it is | 500 well formed, 500 answer their own question correctly |
| 1.5 | flattens it a little | 500 well formed, 500 correct |
| 2 | flattens it more | 499 well formed, 494 of those correct |
| 3 | nearly ignores the scores | 455 well formed, 437 of those correct |

The toppings on a ticket the machine wrote were never stored in its dials. It picked them a moment ago, and it answers its own question by looking back at its own picks. **The dials hold the procedure, and the page holds the facts.** That stays true when the machine wrote the page.

**Worksheet:** to see if you understand temperature, do [questions 10.13 to 10.18](WORKSHEET.md).

[The Machine Writes](https://harvard-westlake.github.io/Topics/MiniGPT/TrainingAndGeneration/demos/the-machine-writes.html) ([source](demos/the-machine-writes.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Six Guesses, Then It Writes</strong></summary>

*Concept: See why a trained machine's loss stops above zero, then watch it write a ticket by reading its own picks.*

![A ticket of seven tokens in a row with an arrow from each of the first six tokens to the token after it. Under the arrows a bar shows the best possible loss at each position: tall bars of 1.792, 1.609 and 0.693 where the next token cannot be known, and no bar where it can. Below, a loop arrow labeled fed back in as context runs from the newest token of a half-written ticket back to its start.](assets/shift-and-write.svg)

## Task

1. Open [The Machine Writes](https://harvard-westlake.github.io/Topics/MiniGPT/TrainingAndGeneration/demos/the-machine-writes.html). In Step 1, before reading the table, mark each of the six positions as "can know" or "cannot know".
2. Press **Another ticket** three times. Record which positions always have a loss near 0 and which never do.
3. Add up the three floors $\ln 6$, $\ln 5$, and $\ln 2$, divide by 6, and compare with the average loss the page reports.
4. In Step 2, set the temperature to 1 and press **Write one token** until the ticket is finished. Record whether the last token answers the question the machine asked itself.
5. Press **Write 200 tickets at this temperature** at temperatures 1, 2, and 3. Record how many are well formed and how many answer correctly at each.

*(Standalone file: [activities/01-six-guesses-then-it-writes.md](activities/01-six-guesses-then-it-writes.md))*

</details>

## <font color="#388bfd">Keeping a Long Run Alive</font>

The final machine trains for thousands of steps on windows drawn from the archive. Three tools keep that run from dying or being lost. Each answers something already measured.

| The failure | The tool that answers it | Measured on the two-block machine |
|---|---|---|
| One huge blame throws the dials so far that the loss becomes "not a number". | **Clipping:** cut an oversized blame down to a limit before the step. | Learning rate 0.5 with no clipping: dead by step 5 in six starts of six. With the blame's size capped at 1: all six train. |
| Plain descent learns only inside a narrow band of learning rates: 0.01 is too slow to pass in 300 steps, and 0.3 kills half the starts. | **Adam:** give every dial its own step size. | Adam passes in at least five starts of six across a tenfold band, 0.001 to 0.01. |
| The program closes and the dials are gone. | **Checkpoint:** save the machine and its training state to a file. | A reloaded machine must produce the same forecasts, to the last digit. |

- **Clipping** measures the size of all the blame together: square every blame, add them up, take the square root. If that size is over the limit, every blame is scaled down by the same factor. The direction is kept and only the length is cut. Two dials with blame 6 and 8 have a size of $\sqrt{36 + 64} = 10$. With a limit of 1, both are divided by 10, which leaves 0.6 and 0.8.
- **Adam** keeps two running averages for every dial: the blame itself, and the blame squared. A running average is updated a little at every step, so the newest steps count the most. Each step moves the dial by the learning rate times the first average divided by the square root of the second. A dial whose blame is steady takes full steps, and a dial whose blame keeps flipping takes small ones. On the very first step, every dial that received blame moves by the learning rate, whatever the size of that blame. On that step each average holds a single blame, and a number divided by the square root of its own square is 1 or −1. Adam widens the band of learning rates that work. It does not remove the choice: at 0.1 it dies in six starts of six.
- **A checkpoint** holds everything needed to continue as if nothing happened: the tokenizer's merge rules, the machine's shape, every dial, Adam's two averages, the step count, and the random seed.

| Term | Definition |
|---|---|
| Autoregressive | Producing one token at a time and feeding each one back in as input. |
| Input-target shift | Using a window as input and the same window moved one token later as the targets. |
| Temperature | A number that divides the unrestricted scores before softmax when writing. |
| Greedy decoding | Always taking the likeliest token, which is temperature 0. |
| Gradient clipping | Scaling all the blame down together when its total size passes a limit. |
| Adam | A way of stepping that gives each dial its own step size from its recent blame. |
| Checkpoint | A saved file holding the tokenizer, the machine's shape, its dials, and its training state. |

> **Misconception:** Fluent writing is not evidence of truth: a machine that writes "bake at 900 degrees for an hour" writes it just as smoothly.

**Worksheet:** to see if you understand clipping, Adam, and checkpoints, do [questions 10.19 to 10.26](WORKSHEET.md).

Part 2 of the [worksheet](WORKSHEET.md) (questions 10.27 to 10.42) asks every idea once more on examples you have not seen. Do it with this page closed.

## <font color="#388bfd">Worksheet Answers - Part 1</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**The shift**

1. **10.1:** written before training began; more flashcards from the same ticket; the token at position 3 of the same ticket.
2. **10.2:** input `B olive A basil ? B`; target `olive A basil ? B olive`.
3. **10.3:** six. The last token, `olive` at position 6, is never an input. The first token, `B` at position 0, is never a target. The window makes 32 flashcards and reads 33 archive tokens.
4. **10.4:** the causal mask: a position may use itself and the positions to its left, and nothing to its right. Without it position 2 would read its own answer, which is data leakage, and a low loss would prove nothing.

**The floor**

1. **10.5:** the last one, which guesses the answer after the question. Yes: the answer is written earlier on the ticket. Six. No: three of the six cannot be known.
2. **10.6:** position 0: the first topping, no, $\ln 6 = 1.792$. Position 1: the other label, yes, 0. Position 2: the second topping, no, $\ln 5 = 1.609$. Position 3: the question mark, yes, 0. Position 4: which label is asked, no, $\ln 2 = 0.693$. Position 5: the answer, yes, 0.
3. **10.7:** a chance of $\frac{1}{6}$; $-\ln \frac{1}{6} = \ln 6$; a chance of 1; a loss of 0.
4. **10.8:** the sum is 4.094 and the average is 0.682. The lesson's 0.6824 uses more digits of each logarithm. The machine has finished: it sits on the floor.
5. **10.9:** zero was never possible. Three of the six positions ask for a free choice by the customer, and their best possible losses bring the average to 0.6824, so 0.6825 is a machine that has learned all there is to learn. A loss clearly below the floor would mean the measurement is broken, for example a position reading its own answer.

**Writing**

1. **10.10:** does not exist; stay exactly as training left them; the start it was given and its own earlier picks.
2. **10.11:** read and forecast is 1, draw is 2, append is 3. Training never did the append step: it always read the true archive, never its own pick.
3. **10.12:** no. It reads `A olive olive`. During training the input came from a real ticket, so after `A olive` it would have read the true label, whatever it had guessed.

**Temperature, and where the facts are kept**

1. **10.13:** while writing; only the forecast the draw is made from; every temperature.
2. **10.14:** divide by 2 to get `1, 0.5, 0`; subtract 1 to get `0, −0.5, −1`; raise $e$ to each to get `1.0000, 0.6065, 0.3679`; divide by 1.9744 to get `0.5065, 0.3072, 0.1863`, which the lesson's table shows as `0.506, 0.307, 0.186`.
3. **10.15:** 0.867, 0.665, 0.506. All three move toward $\frac{1}{3}$. No: dividing every score by the same positive number keeps their order.
4. **10.16:** nothing can be divided by 0. The machine skips the draw and takes the likeliest token. With no random draw, the same start gives the same picks every time.
5. **10.17:** temperature 1: 0, 0, 500. Temperature 3: 45, 18, 437. A higher temperature flattens every forecast, so unlikely tokens are drawn more often. One odd pick stays on the page, and the machine has to continue from it.
6. **10.18:** `mushroom`. No. It is on the page, at position 3, and the machine put it there itself a few picks earlier. The dials hold only the procedure: find the label, then read the topping after it.

**Keeping a long run alive**

1. **10.19:** the two-block machine reading tickets. Clipping answers one huge blame turning the loss into "not a number", and it changes the blame. Adam answers plain descent working only in a narrow band of learning rates, and it changes the step. A checkpoint answers the program closing with the dials gone, and it changes neither.
2. **10.20:** squares 36 and 64, sum 100, size 10, divide by 10, clipped blame 0.6 and 0.8. It is still three quarters: clipping kept the direction and cut the length. The second blame has size 0.5, under the limit, so clipping leaves it alone.
3. **10.21:** P lands on 0.468 under plain descent and 0.49 under Adam. Q lands on 0.50004 under plain descent and 0.51 under Adam. Plain descent moved P 800 times as far as Q. Adam moved both the same distance, 0.01.
4. **10.22:** steady: 2, 4, 2, 1. Flipping: 0, 4, 2, 0. The steady dial takes full steps. The flipping dial's blame keeps reversing, so large steps would only throw the dial back and forth. Adam's own running averages give slightly different numbers and the same pattern.
5. **10.23:** 0.01; 0.3; 0.001 to 0.01. No: at a learning rate of 0.1 Adam dies in six starts of six. Adam widens the band of learning rates that work, and the choice remains.
6. **10.24:** the tokenizer's merge rules, the machine's shape, every dial, Adam's two averages, the step count, the random seed. The forecasts would match, because a forecast needs only the merge rules, the shape, and the dials. The next 20 losses would not: Adam's averages and the step count start over, and without the seed the run draws different windows.
7. **10.25:** autoregressive is producing one token at a time and feeding each one back in. The input-target shift is a window as input and the same window moved one token later as the targets. Greedy decoding is always taking the likeliest token. Gradient clipping is scaling all the blame down together when its size passes a limit.
8. **10.26:** text that continues the way the archive does. Training never checked whether anything was true, so smooth writing is not evidence of truth, and a reader has to check the facts somewhere else.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Build the input and target lists for a window and explain why every position can be graded at once.
- [ ] Work out the lowest loss a perfect machine could reach on the tickets, position by position.
- [ ] Write text one token at a time and show what temperature changes.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Save a checkpoint in the middle of a run, reload it, and show the next 20 losses match an uninterrupted run exactly.

---

[Assignment](ASSIGNMENT.md)

← [A Team of Readers](../TransformerBlock/) | Next: [The Trial of the Archive](../Capstone/)
