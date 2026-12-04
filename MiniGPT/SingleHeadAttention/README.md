<div align="center">

# Learning What to Look For
*<font color="#8b949e">Learned attention is Chapter 3's spotlight with its matching rule made of dials, so the blame from a wrong guess can teach it where to look.</font>*

</div>

---

> The hand-built spotlight found Order A's topping only because you wrote the rule that said what counts as a match. The archive has nobody to write rules. All it ever tells the machine is which token came next.

## <font color="#388bfd">Question to Carry</font>

> **If the text only says what came next, how does the machine learn where to look?**

## <font color="#388bfd">Nobody Labels Where to Look</font>

Start with the smallest spotlight there is: **one dial**.

- Two earlier positions each hold a topping: position 1 holds `pineapple`, position 3 holds `pepperoni`.
- The dial is how much more the asking position scores position 1 than position 3.
- Softmax turns the two scores into a **look**: the share of the spotlight that lands on each position (Chapter 3).
- The blend of what it hears becomes its forecast for the next token (Chapter 3's blend, then Chapter 4's softmax).

The dial starts at 0, so the look is 50 / 50 and the forecast is a coin flip. Then the next token turns out to be `pineapple`. Nobody says "you should have looked at position 1". The only message is "the next token was pineapple", and the only grade is Chapter 4's loss.

Follow the blame backward one link at a time, exactly as Chapter 6's audit does:

| Link in the chain | Its local sensitivity | At dial = 0 |
|---|---|---:|
| loss, back to the forecast | forecast minus answer sheet (Chapter 4's shortcut) | $0.5 - 1 = -0.5$ |
| forecast, back to the look | the blend holds one slot per topping, so a look that leaves one topping arrives at the other and counts twice | $2$ |
| look, back to the dial | softmax's slope: look × (1 − look) | $0.5 \times 0.5 = 0.25$ |

Multiply along the path: blame on the dial $= -0.5 \times 2 \times 0.25 = -0.25$. Negative blame means "turn this dial up". One nudge at a learning rate of 1:

| | The dial | Look at position 1 | Chance of `pineapple` | Loss |
|---|---:|---:|---:|---:|
| Before | 0 | 50.0% | 50.0% | 0.6931 |
| After one nudge | 0.25 | 56.2% | 53.1% | 0.6329 |

The spotlight moved toward the pineapple, and nothing ever told it to.

**The next token is the only teacher.** Where to look is never graded. It is learned because looking there makes the forecast better.

That only worked because every link was smooth. A `HashMap.get` either returns an entry or it does not: there is no "a little more toward this entry", so blame has nothing to turn. Chapter 3's softmax made the lookup soft, and a soft lookup is one that blame can flow through.

[Learning Where to Look](https://harvard-westlake.github.io/Topics/MiniGPT/SingleHeadAttention/demos/learning-where-to-look.html) ([source](demos/learning-where-to-look.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>One Nudge, Then a Real Head</strong></summary>

*Concept: Watch one wrong guess teach a spotlight where to look, with nobody telling it where.*

![A chain of four boxes. The loss on the right sends blame leftward through the forecast and the look to a single dial, with the three local sensitivities minus 0.5, 2 and 0.25 written on the arrows and their product, minus 0.25, on the dial. A second row shows the dial moving from 0 to 0.25 and the look at position 1 moving from 50 percent to 56.2 percent.](assets/blame-reaches-the-look.svg)

## Task

1. Open [Learning Where to Look](https://harvard-westlake.github.io/Topics/MiniGPT/SingleHeadAttention/demos/learning-where-to-look.html). In Step 1, before you press anything, multiply the three sensitivities by hand and write down where the dial will be after one step.
2. Press **Take one step** once. Record the look at position 1 and the chance of `pineapple`. They should read 56.2% and 53.1%.
3. Set **The next token really was** to `pepperoni` and take one step. Write which way the dial moved and why.
4. In Step 2, press **Play**. Record the step where the never-seen pairings pass 90%, and the final share of the look on the right topping.
5. In Step 3, press each of the three probes. For **Write order B first**, write one sentence saying what the head learned instead of the rule.

*(Standalone file: [activities/01-one-nudge-then-a-real-head.md](activities/01-one-nudge-then-a-real-head.md))*

</details>

## <font color="#388bfd">Three Learned Roles, One Old Pipeline</font>

In Chapter 3 one stat card played every role: it was the question, the label on the drawer, and the thing in the drawer. A learned head gives each role its own set of dials. Each one is Chapter 5's weigh-and-add layer with no gate.

| Role | Plain meaning | In `HashMap` terms | Made by |
|---|---|---|---|
| **Query** | what this position is looking for | the argument you pass to `get` | the card through the query dials |
| **Key** | how this position can be found | the key an entry was stored under | the card through the key dials |
| **Value** | what this position hands over when found | the stored value | the card through the value dials |

The card itself is now two learned cards added together: the **token card** (Chapter 5's stat card) and a **position card** (one learned card per position in the window).

```text
token card + position card            two lookups, added
        ↓
query, key, value                     three weigh-and-add layers, no gate
        ↓
score = query · key ÷ √(head width)   Chapter 3's dot product, on learned vectors
        ↓
causal mask, then softmax             Chapter 3, unchanged
        ↓
blend of the values                   Chapter 3, unchanged
        ↓
output dials, added back to the card  the position keeps what it knew and adds what it heard
        ↓
unrestricted scores, softmax, loss    Chapters 4 and 5, unchanged
```

Two facts about this pipeline carry the rest of the course:

- **You write no backward formulas.** Every step above is built from Chapter 6's six receipts. A softmax weight is $e^{\,\text{score} - \ln \sum e^{\text{scores}}}$, the same rewrite Chapter 6 used for the loss, so `backward` already knows how to audit it.
- **Position is data, not a built-in sense.** Without position cards the spotlight hears a bag of tokens. `A pineapple B pepperoni ? A` and `A pepperoni B pineapple ? A` hold the same six tokens, so they get the same forecast, and one of them is wrong. Measured: a head trained with no position cards scores exactly 50% on its own training tickets in six starts out of six.

| Term | Definition |
|---|---|
| Projection | A weigh-and-add layer with no gate, used to turn a card into a query, a key, or a value. |
| Attention head | One spotlight with its own query, key, value, and output dials. |
| Head width | How many numbers a query, key, or value holds. |
| Position card | A learned card for one position in the window, added to the token card. |
| Residual path | Adding a part's output to its input instead of replacing it. |
| Held-out pairing | Two toppings that never share a training ticket, kept back to test for a rule. |

> **Misconception:** A query, a key, and a value are not stored questions or dictionary entries: they are three learned views of the same card.

## <font color="#388bfd">A Rule or a List?</font>

The test is Chapter 3's diagnostic passage stripped to six tokens:

```text
A pineapple B pepperoni ? A        the next token should be: pineapple
A pineapple B pepperoni ? B        the next token should be: pepperoni
```

With six toppings there are 60 such tickets. A model with 457 dials could reach zero training loss by storing them like Chapter 4's table, one private row each. So "it fits the training tickets" proves nothing. Three pairings (pineapple with olive, pepperoni with basil, mushroom with onion) are held out in both orders: 48 tickets train, and 12 are never seen.

Measured on six different starting dials, plain gradient descent, learning rate 0.5, only the token after the question graded:

| Test | Result |
|---|---|
| The 48 training tickets | 100% in all six starts, within 46 steps |
| The 12 never-seen pairings | 100% in all six starts |
| Share of the look on the correct topping (never graded) | 91% to 97% |
| Swap the two toppings in a ticket, dials untouched | the answer follows the ticket |
| Write Order B first | 0 of 60 correct in all six starts: it names the other topping every time |

Read the rows in order:

- **It learned a rule, not a list.** A list has no entry for pairings it never saw.
- **The dials hold the procedure. The ticket holds the facts.** Training changed the dials once, and they stay. A new ticket changes only the cards flowing through, and it is gone when the forecast is read.
- **The rule it learned is the cheapest one the data allowed.** Every training ticket wrote Order A first, so "A's topping is at position 1" was always enough. That is a spot for each label, not a way to find a label.

Finding a label and then stepping to the token after it takes two looks. One head makes one. Chapter 9 gives the machine a second look, after Chapter 8 makes all of this fast enough to run.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Trace one nudge of a one-dial spotlight from the loss back to the dial.
- [ ] Build one trainable attention head from Chapter 6's receipts and train it on the ticket set.
- [ ] Use never-seen pairings and a swapped ticket to show whether a head learned a rule or a list.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Train the same head with no position cards, predict its accuracy before you run it, and explain the number you get.

---

[Assignment](ASSIGNMENT.md)

← [Following the Error Backward](../ScalarAutograd/) | Next: [From Glass Box to Engine](../DenseEngine/)
