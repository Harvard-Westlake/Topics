<div align="center">

# A Team of Readers
*<font color="#8b949e">A transformer block is one round of attention, which moves information between positions, followed by one small network that computes at each position.</font>*

</div>

---

> The head from Chapter 7 passed every test until someone wrote Order B first. Then it named the wrong topping on every ticket. It had learned where Order A usually sits, not how to find Order A.

## <font color="#388bfd">Question to Carry</font>

> **What can the machine do with two looks that it cannot do with one?**

**Worksheet:** this chapter has a printable [worksheet](WORKSHEET.md). Stop at each Worksheet line below and do the questions it names.

## <font color="#388bfd">One Look Is Not Enough</font>

Chapter 7's tickets always wrote Order A first. A shuffled ticket may write either order first. Read one the way a person would:

```text
B pepperoni A pineapple ? A        the next token should be: pineapple
```

A person takes two steps and does not notice the first one.

1. **Each topping learns whose it is.** `pineapple` looks one token back and notes "I belong to A".
2. **The asking position finds the match.** `? A` looks for the topping that carries the note "I belong to A".

Step 2 needs the note that step 1 wrote. One round of attention runs every position at the same moment, so nothing written during the round can be read during it. One round, with the small network that follows it, is called a **block**, and the next section opens one up. A machine with a single block has only the first look. With Order A always first, the head could skip step 1 and memorize a spot. Shuffle the order and the shortcut is gone.

Writing either order first doubles Chapter 7's 60 tickets to 120. The same three pairings are held out, which leaves 96 tickets to train on and 24 never seen.

Measured on shuffled tickets (96 to train on, 24 never-seen pairings), six starting dials each, plain gradient descent at a learning rate of 0.1 for 400 steps:

| Machine | Dials | Right on its training tickets | Right on never-seen tickets |
|---|---:|---|---|
| One block | 2,489 | 49% to 51% in all six starts | 33% to 50% |
| Two blocks | 4,585 | 100% in all six starts | 96% to 100% |

The one-block machine is flipping a coin between the two toppings on the ticket. Given 2,000 steps, one start in six begins to memorize its training tickets (72%) and still fails the never-seen ones (46%). More practice is not what it is missing. A second round is.

**Depth is composition.** Depth is the number of blocks run one after another. Composition means one step working on the result of another: the second block reads what the first block wrote. That is the entire reason blocks are stacked, and it is why this course's standard machine has two.

[Two Hops](https://harvard-westlake.github.io/Topics/MiniGPT/TransformerBlock/demos/two-hops.html) ([source](demos/two-hops.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>One Block or Two</strong></summary>

*Concept: Train a one-block machine and a two-block machine on the same shuffled tickets and see which one can find a label.*

![A ticket of six tokens, B pepperoni A pineapple question mark A, drawn twice. In the top copy, labeled first look, an arrow runs from each topping back to the label in front of it, and pineapple gains a small tag reading belongs to A. In the bottom copy, labeled second look, one arrow runs from the final A to the tagged pineapple. A note under the bottom copy says the second look reads what the first look wrote.](assets/two-looks.svg)

## Task

1. Open [Two Hops](https://harvard-westlake.github.io/Topics/MiniGPT/TransformerBlock/demos/two-hops.html). Before you press anything, predict which machine will pass the never-seen tickets, and write down why.
2. Press **Play** and let both machines train. Record each machine's share of training tickets and never-seen tickets answered correctly.
3. In Step 2, choose a ticket with Order B written first. In the Block 1 grid, find the row for the topping the question asks about, and write down which position it looks at most.
4. In the Block 2 grid, read the bottom row, which is the asking position. Write down which position it looks at most, and what that position could have picked up in block 1.
5. In Step 3 the page changes only the first topping. Record the stage where each position first changes, and write which kind of stage never changes a new position.

*(Standalone file: [activities/01-one-block-or-two.md](activities/01-one-block-or-two.md))*

</details>

**Worksheet:** to see if you understand why one look is not enough, do [questions 9.1 to 9.7](WORKSHEET.md).

## <font color="#388bfd">Inside One Block: Move, Then Compute</font>

A block has two parts, and each does one job. The first is a round of attention. The second is Chapter 5's network (weigh and add, gate, weigh and add), run once at every position with the same dials. Inside a block that network is called the **feed-forward network**.

| Part | Its job | What it can never do |
|---|---|---|
| **Attention** | Move information from earlier positions into this one | Compute anything new from what it moved |
| **Feed-forward network** | Compute at one position, using only that position's card | See any other position |

Edit one token on a ticket and the feed-forward part changes only that position's card. Attention is the only place positions talk.

**Several heads are several spotlights.** One head can track "whose topping am I" while another tracks "what came just before me". Each head gets its own query, key, and value dials and a share of the card's width, which is how many numbers the card holds. With a card width of 32 and four heads, each head works with 8 numbers, and the four results are set side by side to make 32 again. The width must divide evenly by the number of heads.

| | Head 1 | Head 2 | Head 3 | Head 4 | All four |
|---|---|---|---|---|---|
| Numbers in its result | 8 | 8 | 8 | 8 | 32 |
| Where they sit, side by side | slots 0 to 7 | slots 8 to 15 | slots 16 to 23 | slots 24 to 31 | slots 0 to 31 |

Put together, one block runs in this order:

```text
card for each position
        ↓
rescale the card → attention (several heads side by side) → add the result to the card
        ↓
rescale the card → feed-forward network → add the result to the card
        ↓
card for each position, ready for the next block
```

| Term | Definition |
|---|---|
| Transformer block | One round of attention followed by one feed-forward network, each added back to the card. |
| Multi-head attention | Several attention heads run side by side on the same cards. |
| Feed-forward network | A small gated network applied at each position separately, with shared dials. |
| Depth | The number of blocks stacked one after another. |
| Model width | How many numbers one position's card holds. |

> **Misconception:** The feed-forward network does not pass information between tokens: only attention moves information from one position to another.

**Worksheet:** to see if you understand the two parts of a block, do [questions 9.8 to 9.14](WORKSHEET.md).

## <font color="#388bfd">Two Stabilizers, Each Answering a Failure</font>

The diagram has two details that look like decoration: "add the result to the card" and "rescale the card". Each one is there because the machine fails without it. Both failures are measured on the two-block machine.

Two phrases in the table need a key first. "Not a number" is Java's `NaN`: what a `double` holds when arithmetic has no answer to give, for example once values grow past the largest number it can store. "The size of the blame" is a single number that says how large the blame on the dials is.

| Take away | What happens (six starting dials) | Put it back |
|---|---|---|
| **The add-back.** Each part replaces the card instead of adding to it. | Two starts never fit their own training tickets (91% and 50%), and never-seen tickets land anywhere from 8% to 96%. | All six fit, and never-seen tickets land at 96% to 100%. |
| **The rescaling**, while raising the learning rate from 0.1 to 0.5. | Every start becomes "not a number" by step 5. The size of the blame passes 4,000 before it breaks. | All six train, never-seen tickets land at 92% to 100%, and the size of the blame never passes 4.5. |

- **The add-back is a residual path.** A block that replaces the card must rebuild everything worth keeping. A block that adds to the card only has to write its note. On the way back, blame flows straight down the same path to the early dials.
- **The rescaling is normalization, and it keeps the cards one size.** One large step makes some dials large. Large dials make large cards, large cards make large blame, and large blame makes the next step larger still. Dividing each card by its own size before a part reads it breaks that loop.

This course uses the simplest normalization, the root mean square: square every number on the card, average, take the square root, and divide the card by that.

| Card | Mean of the squares | Size (square root) | Normalized card |
|---|---:|---:|---|
| $[3,\ 4]$ | $(9 + 16) \div 2 = 12.5$ | $3.5355$ | $[0.8485,\ 1.1314]$ |
| $[30,\ 40]$ | $1250$ | $35.355$ | $[0.8485,\ 1.1314]$ |

A card ten times larger comes out the same. Direction survives, and size is thrown away.

| Term | Definition |
|---|---|
| Residual path | Adding a part's output to its input instead of replacing it. |
| Normalization | Rescaling a card to a standard size before a part reads it. |

**Worksheet:** to see if you understand the two stabilizers, do [questions 9.15 to 9.20](WORKSHEET.md).

## <font color="#388bfd">Worksheet Answers - Part 1</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**One look is not enough**

1. **9.1:** Order A first, every time; either order first; all at the same moment.
2. **9.2:** first look: position 3 looks one token back at position 2, the label `A`, and comes away with the note "I belong to A". Second look: position 5 looks at position 3, the topping that carries that note, and comes away with `pineapple`.
3. **9.3:** the note "I belong to A". One round of attention runs every position at the same moment, so nothing written during the round can be read during it.
4. **9.4:** it memorized a spot: Order A's topping always sat at position 1. On this ticket Order B is written first, so position 1 holds `pepperoni` and the right answer sits at position 3.
5. **9.5:** 50%. The one-block machine.
6. **9.6:** memorizing a list. Only the training score rose, and 46% on never-seen tickets is still a coin flip. A rule would work on tickets it never saw.
7. **9.7:** what the first block wrote. Two.

**Inside one block**

1. **9.8:** the same at every position; only the card at position 3.
2. **9.9:** A, F, F, A, F, A.
3. **9.10:** position 1 only. Attention. No: the causal rule lets a position use only itself and the positions to its left, and position 1 is to the right of position 0.
4. **9.11:** 6 weights and 3 biases, then 6 weights and 2 biases: 17 dials. Still 17 for all 6 positions, because every position uses the same dials.
5. **9.12:** 8, and 32. The head counts 1, 2, 4, and 8, because 32 divides evenly by each. Each head has its own query, key, and value dials.
6. **9.13:** step 2 is attention (several heads side by side), step 3 adds the result to the card, step 5 is the feed-forward network, and step 6 adds the result to the card.
7. **9.14:** $4{,}585 - 2{,}489 = 2{,}096$ dials in the second block. The first block is the same size, so $2{,}489 - 2{,}096 = 393$ dials sit outside the blocks.

**Two stabilizers**

1. **9.15:** the two-block machine; one stabilizer; from 0.1 to 0.5.
2. **9.16:** added: `[3.5, 3]`. Replaced: `[0.5, −1]`. Only the added card still depends on the 3 and the 4. The add-back is a residual path.
3. **9.17:** a block that replaces the card must rebuild everything worth keeping, where a block that adds only has to write its note. On the way back, blame flows straight down the add-back path to the early dials.
4. **9.18:** squares 9 and 16; average 12.5; size 3.5355; normalized card `[0.8485, 1.1314]`.
5. **9.19:** `[0.8485, 1.1314]` again. Direction survives, and size is thrown away. For `[1, 7]`: mean of the squares $(1 + 49) \div 2 = 25$, size 5, normalized card `[0.2, 1.4]`.
6. **9.20:** cards, blame, step, card. The add-back (the residual path) answers the starts that never fit. Normalization answers the blame that grows until the numbers become "not a number".

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Explain why a shuffled ticket needs two rounds of attention and a fixed-order ticket needs one.
- [ ] Build one block (attention, feed-forward network, both add-backs, normalization) and stack two of them.
- [ ] Remove one stabilizer, record what breaks, and put it back.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Silence one attention head at a time in your trained machine and report which head the answer depends on.

---

[Assignment](ASSIGNMENT.md)

← [From Glass Box to Engine](../DenseEngine/) | Next: [The Machine Writes](../TrainingAndGeneration/)
