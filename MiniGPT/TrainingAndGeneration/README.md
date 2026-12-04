<div align="center">

# The Machine Writes
*<font color="#8b949e">Training grades every position of a window at once, and writing feeds the machine its own picks back in, one token at a time.</font>*

</div>

---

> The machine can find Order A wherever it was written. It has still never produced a single token on its own. Every forecast so far was graded against an answer sheet and thrown away.

## <font color="#388bfd">Question to Carry</font>

> **What changes when the machine reads its own writing instead of the archive?**

## <font color="#388bfd">Every Position Is a Flashcard</font>

Until now one ticket was one flashcard: only the token after the question was graded. That wastes most of the ticket. The causal mask already guarantees that position 2 cannot see position 3, so position 2 can be graded on guessing it. Slide the ticket one step against itself:

```text
input   A  pineapple  B  pepperoni  ?  A
target  pineapple  B  pepperoni  ?  A  pineapple
```

A ticket of seven tokens is six flashcards, graded in one pass. The same shift turns a window of 32 archive tokens into 32 flashcards.

Train the two-block machine this way on every ticket and the loss stops at 0.6825. That looks like failure next to Chapter 9's losses near zero. It is not. Look at the loss one position at a time:

| The machine has read | It must guess | Can it know? | Best possible loss |
|---|---|---|---:|
| `A` | the first topping | No: any of six | $\ln 6 = 1.792$ |
| `A pineapple` | the other label | Yes | $0$ |
| `A pineapple B` | the second topping | No: any of the other five | $\ln 5 = 1.609$ |
| `A pineapple B pepperoni` | the question mark | Yes | $0$ |
| `… ?` | which label is asked | No: either of two | $\ln 2 = 0.693$ |
| `… ? A` | the answer | Yes | $0$ |

The average of those six floors is $0.6824$. The machine reached $0.6825$.

**Loss measures surprise, and some surprise belongs to the data.** No amount of training can tell the machine which topping a customer is about to order. This is Chapter 4's floor again, now visible position by position. A falling loss tells you the machine is learning. Only a floor tells you when it has finished.

## <font color="#388bfd">It Writes by Reading Its Own Picks</font>

Writing uses the same machine and the same dials, with no answer sheet:

1. Read everything written so far and forecast the next token.
2. Draw one token from the forecast.
3. Append it and go back to step 1.

Step 3 is the new part. While training, the machine always read the true archive. While writing, it reads its own earlier picks, so an odd pick becomes part of the context it must continue from.

**Temperature** reshapes the forecast before the draw: divide every unrestricted score by the temperature, then apply softmax as usual.

| Temperature | What it does to the forecast | 500 tickets written by the trained machine |
|---:|---|---|
| 0 | always takes the likeliest token | every ticket identical for a given start |
| 1 | uses the forecast as it is | 500 well formed, 500 answer their own question correctly |
| 1.5 | flattens it a little | 500 well formed, 500 correct |
| 2 | flattens it more | 499 well formed, 494 of those correct |
| 3 | nearly ignores the scores | 455 well formed, 437 of those correct |

The toppings on a ticket the machine wrote were never stored in its dials. It picked them a moment ago, and it answers its own question by looking back at its own picks. **The dials hold the procedure, and the page holds the facts.** That stays true when the machine wrote the page.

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

| Tool | The failure it answers | Measured on the two-block machine |
|---|---|---|
| **Clipping** | One huge blame throws the dials so far that the loss becomes "not a number". | Learning rate 0.5 with no clipping: dead by step 5 in six starts of six. With the blame's size capped at 1: all six train. |
| **Adam** | Plain descent learns only inside a narrow band of learning rates: 0.01 is too slow to pass in 300 steps, and 0.3 kills half the starts. | Adam passes in at least five starts of six across a tenfold band, 0.001 to 0.01. |
| **Checkpoint** | The program closes and the dials are gone. | A reloaded machine must produce the same forecasts, to the last digit. |

- **Clipping** measures the size of all the blame together: square every blame, add them up, take the square root. If that size is over the limit, every blame is scaled down by the same factor. The direction is kept and only the length is cut.
- **Adam** keeps two running averages for every dial: the blame itself, and the blame squared. It steps by the first divided by the square root of the second. A dial whose blame is steady takes full steps, and a dial whose blame keeps flipping takes small ones. On the very first step, every dial that received blame moves by the learning rate, whatever the size of that blame. Adam widens the band of learning rates that work. It does not remove the choice: at 0.1 it dies in six starts of six.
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

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Build the input and target lists for a window and explain why every position can be graded at once.
- [ ] Work out the lowest loss a perfect machine could reach on the tickets, position by position.
- [ ] Write text one token at a time and show what temperature changes.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Save a checkpoint in the middle of a run, reload it, and show the next 20 losses match an uninterrupted run exactly.

---

[Assignment](ASSIGNMENT.md)

← [A Team of Readers](../TransformerBlock/) | Next: [The Trial of the Archive](../Capstone/)
