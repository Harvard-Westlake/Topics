<div align="center">

# A Team of Readers
*<font color="#8b949e">A transformer block is one round of attention, which moves information between positions, followed by one small network that computes at each position.</font>*

</div>

---

> The head from Chapter 7 passed every test until someone wrote Order B first. Then it named the wrong topping on every ticket. It had learned where Order A usually sits, not how to find Order A.

## <font color="#388bfd">Question to Carry</font>

> **What can the machine do with two looks that it cannot do with one?**

## <font color="#388bfd">One Look Is Not Enough</font>

Read a shuffled ticket the way a person would:

```text
B pepperoni A pineapple ? A        the next token should be: pineapple
```

A person takes two steps and does not notice the first one.

1. **Each topping learns whose it is.** `pineapple` looks one token back and notes "I belong to A".
2. **The asking position finds the match.** `? A` looks for the topping that carries the note "I belong to A".

Step 2 needs the note that step 1 wrote. One round of attention runs every position at the same moment, so nothing written during the round can be read during it. A single block has only the first look. With Order A always first, the head could skip step 1 and memorize a spot. Shuffle the order and the shortcut is gone.

Measured on shuffled tickets (96 to train on, 24 never-seen pairings), six starting dials each, plain gradient descent at a learning rate of 0.1 for 400 steps:

| Machine | Dials | Right on its training tickets | Right on never-seen tickets |
|---|---:|---|---|
| One block | 2,489 | 49% to 51% in all six starts | 33% to 50% |
| Two blocks | 4,585 | 100% in all six starts | 96% to 100% |

The one-block machine is flipping a coin between the two toppings on the ticket. Given 2,000 steps, one start in six begins to memorize its training tickets (72%) and still fails the never-seen ones (46%). More practice is not what it is missing. A second round is.

**Depth is composition.** The second block reads what the first block wrote. That is the entire reason blocks are stacked, and it is why this course's standard machine has two.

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

## <font color="#388bfd">Inside One Block: Move, Then Compute</font>

A block has two parts, and each does one job.

| Part | Its job | What it can never do |
|---|---|---|
| **Attention** | Move information from earlier positions into this one | Compute anything new from what it moved |
| **Feed-forward network** | Compute at one position, using only that position's card | See any other position |

The feed-forward network is Chapter 5's network (weigh and add, gate, weigh and add), run once at every position with the same dials. Edit one token on a ticket and the feed-forward part changes only that position's card. Attention is the only place positions talk.

```text
card for each position
        ↓
normalize → attention (several heads side by side) → add the result to the card
        ↓
normalize → feed-forward network → add the result to the card
        ↓
card for each position, ready for the next block
```

**Several heads are several spotlights.** One head can track "whose topping am I" while another tracks "what came just before me". Each head gets its own query, key, and value dials and a share of the card's width. With a card width of 32 and four heads, each head works with 8 numbers, and the four results are set side by side to make 32 again. The width must divide evenly by the number of heads.

| Term | Definition |
|---|---|
| Transformer block | One round of attention followed by one feed-forward network, each added back to the card. |
| Multi-head attention | Several attention heads run side by side on the same cards. |
| Feed-forward network | A small gated network applied at each position separately, with shared dials. |
| Residual path | Adding a part's output to its input instead of replacing it. |
| Normalization | Rescaling a card to a standard size before a part reads it. |
| Depth | The number of blocks stacked one after another. |
| Model width | How many numbers one position's card holds. |

> **Misconception:** The feed-forward network does not pass information between tokens: only attention moves information from one position to another.

## <font color="#388bfd">Two Stabilizers, Each Answering a Failure</font>

The diagram has two details that look like decoration: "add the result to the card" and "normalize". Each one is there because the machine fails without it. Both failures are measured on the two-block machine.

| Take away | What happens (six starting dials) | Put it back |
|---|---|---|
| **The add-back.** Each part replaces the card instead of adding to it. | Two starts never fit their own training tickets (91% and 50%), and never-seen tickets land anywhere from 8% to 96%. | All six fit, and never-seen tickets land at 96% to 100%. |
| **Normalization**, while raising the learning rate from 0.1 to 0.5. | Every start becomes "not a number" by step 5. The size of the blame passes 4,000 before it breaks. | All six train, never-seen tickets land at 92% to 100%, and the size of the blame never passes 4.5. |

- **The add-back is a residual path.** A block that replaces the card must rebuild everything worth keeping. A block that adds to the card only has to write its note. On the way back, blame flows straight down the same path to the early dials.
- **Normalization keeps the cards one size.** One large step makes some dials large. Large dials make large cards, large cards make large blame, and large blame makes the next step larger still. Dividing each card by its own size before a part reads it breaks that loop.

This course uses the simplest normalization, the root mean square: square every number on the card, average, take the square root, and divide the card by that.

| Card | Mean of the squares | Size (square root) | Normalized card |
|---|---:|---:|---|
| $[3,\ 4]$ | $(9 + 16) \div 2 = 12.5$ | $3.5355$ | $[0.8485,\ 1.1314]$ |
| $[30,\ 40]$ | $1250$ | $35.355$ | $[0.8485,\ 1.1314]$ |

A card ten times larger comes out the same. Direction survives, and size is thrown away.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Explain why a shuffled ticket needs two rounds of attention and a fixed-order ticket needs one.
- [ ] Build one block (attention, feed-forward network, both add-backs, normalization) and stack two of them.
- [ ] Remove one stabilizer, record what breaks, and put it back.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Silence one attention head at a time in your trained machine and report which head the answer depends on.

---

[Assignment](ASSIGNMENT.md)

← [From Glass Box to Engine](../DenseEngine/) | Next: [The Machine Writes](../TrainingAndGeneration/)
