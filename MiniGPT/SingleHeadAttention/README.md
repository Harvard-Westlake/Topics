<div align="center">

# Learning What to Look For
*<font color="#8b949e">Learned attention is Chapter 3's spotlight with its matching rule made of dials, so the blame from a wrong guess can teach it where to look.</font>*

</div>

---

> The hand-built spotlight found Order A's topping only because you wrote the rule that said what counts as a match. The archive has nobody to write rules. All it ever tells the machine is which token came next.

## <font color="#388bfd">Question to Carry</font>

> **If the text only says what came next, how does the machine learn where to look?**

**Worksheet:** this chapter has a printable [worksheet](WORKSHEET.md). Stop at each Worksheet line below and do the questions it names.

## <font color="#388bfd">Nobody Labels Where to Look</font>

Start with the smallest spotlight there is: **one dial**. It reads the six-token line from the end of Chapter 3: the three order slips, written one token at a time. This chapter calls a line like that a **ticket**:

| Position | 0 | 1 | 2 | 3 | 4 | 5 |
| --- | --- | --- | --- | --- | --- | --- |
| Token | `A` | `pineapple` | `B` | `pepperoni` | `?` | `A` |
| Read it as | Order A | had pineapple | Order B | had pepperoni | which topping was on | Order A |

Position 5 is the asking position. The token that should come next is `pineapple`.

- Two earlier positions each hold a topping: position 1 holds `pineapple`, position 3 holds `pepperoni`.
- The dial is how much more the asking position scores position 1 than position 3.
- Softmax turns the two scores into a **look**: the share of the spotlight that lands on each position. These shares are Chapter 3's attention weights.
- The mix of what it hears becomes its forecast for the next token (Chapter 3's mix, then a second softmax, as on the order desk).

Here is the whole calculation with the dial at 0:

| Step | Position 1: `pineapple` | Position 3: `pepperoni` |
| --- | ---: | ---: |
| Score: the two differ by the dial | 0 | 0 |
| Look: softmax of the scores | 50% | 50% |
| Mix: each position hands over one slot for its topping, weighted by the look | 0.5 | 0.5 |
| Forecast: softmax of the mix | 50% | 50% |

The dial starts at 0, so the look is 50 / 50 and the forecast is a coin flip. Then the next token turns out to be `pineapple`. Nobody says "you should have looked at position 1". The only message is "the next token was pineapple", and the only grade is Chapter 4's loss.

Follow the blame backward one link at a time, exactly as Chapter 6's audit does:

| Link in the chain | Its local sensitivity | At dial = 0 |
|---|---|---:|
| loss, back to the forecast | forecast minus answer sheet (Chapter 4's shortcut) | $0.5 - 1 = -0.5$ |
| forecast, back to the look | the mix holds one slot per topping, so a look that leaves one topping arrives at the other and counts twice | $2$ |
| look, back to the dial | softmax's slope: look × (1 − look) | $0.5 \times 0.5 = 0.25$ |

The formula in the third link is new. Check it the Chapter 4 way, with a wiggle: with the dial at +0.01 the look at position 1 is 0.5025, and with the dial at −0.01 it is 0.4975, so the slope is $(0.5025 - 0.4975) \div 0.02 = 0.25$.

Multiply along the path, which is Chapter 6's chain rule: blame on the dial $= -0.5 \times 2 \times 0.25 = -0.25$. Negative blame means "turn this dial up". One nudge at a learning rate of 1 moves the dial to $0 - 1 \times (-0.25) = 0.25$. Run the four steps again with the new dial:

| | The dial | Look at position 1 | Chance of `pineapple` | Loss |
|---|---:|---:|---:|---:|
| Before | 0 | 50.0% | 50.0% | 0.6931 |
| After one nudge | 0.25 | 56.2% | 53.1% | 0.6329 |

The spotlight moved toward the pineapple, and nothing ever told it to.

**The next token is the only teacher.** Where to look is never graded. It is learned because looking there makes the forecast better.

That only worked because every link was smooth. A `HashMap.get` either returns an entry or it does not: there is no "a little more toward this entry", so blame has nothing to turn. Chapter 3's softmax made the lookup soft, and a soft lookup is one that blame can flow through.

The demo below runs this one dial first. Then it trains a whole spotlight, which it calls a **head**, on many tickets. The next two sections explain what is inside a head and how it is tested.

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

**Worksheet:** to see if you understand how one wrong guess teaches the dial where to look, do [questions 7.1 to 7.8](WORKSHEET.md).

## <font color="#388bfd">Three Learned Roles, One Old Pipeline</font>

In Chapter 3 a person handed each position its three roles: the tag was both its query and its key, and the topping message was its value. A learned spotlight makes all three from the one card at a position, and gives each role its own set of dials. One such spotlight is called an **attention head**, or a head for short. Each set of dials is Chapter 5's weigh-and-add layer with no gate.

| Role | Plain meaning | In `HashMap` terms | Made by |
|---|---|---|---|
| **Query** | what this position is looking for | the argument you pass to `get` | the card through the query dials |
| **Key** | how this position can be found | the key an entry was stored under | the card through the key dials |
| **Value** | what this position hands over when found | the stored value | the card through the value dials |

The card itself is now two learned cards added together: the **token card** (Chapter 5's stat card) and a **position card** (one learned card per position in Chapter 3's context window, so six of them for a six-token ticket).

```text
token card + position card            two lookups, added
        ↓
query, key, value                     three weigh-and-add layers, no gate
        ↓
score = query · key ÷ √(head width)   Chapter 3's dot product, on learned vectors
        ↓
causal mask, then softmax             Chapter 3, unchanged
        ↓
mix of the values                     Chapter 3, unchanged
        ↓
output dials, added back to the card  the position keeps what it knew and adds what it heard
        ↓
unrestricted scores, softmax, loss    Chapters 4 and 5, unchanged
```

Two phrases in that pipeline are new. Everything else comes from Chapters 3 to 5.

| In the pipeline | Read it as | In the head measured in the next section |
| --- | --- | --- |
| head width | how many numbers a query, a key, or a value holds: Chapter 3's number of matching slots | 8, so every dot product is divided by $\sqrt{8} \approx 2.83$ |
| output dials | one more weigh-and-add layer with no gate, which turns the mix back into a list as long as the card | 8 numbers in, 8 numbers out |

Two facts about this pipeline carry the rest of the course:

- **You write no backward formulas.** Every step above is built from Chapter 6's six receipts. A softmax weight is $e^{\,\text{score} - \ln \sum e^{\text{scores}}}$, the same rewrite Chapter 6 used for the loss, so `backward` already knows how to audit it. Read the formula as: raise $e$ to every allowed score and add those up, take the natural logarithm of that sum, subtract it from one score, and raise $e$ to the result. For the one-dial scores 0 and 0 the sum is $1 + 1 = 2$, and $e^{\,0 - \ln 2} = \frac{1}{2}$: the 50% look.
- **Position is data, not a built-in sense.** Without position cards the spotlight hears a bag of tokens. `A pineapple B pepperoni ? A` and `A pepperoni B pineapple ? A` hold the same six tokens, so they get the same forecast, and one of them is wrong. Measured on the tickets of the next section: a head trained with no position cards scores exactly 50% on its own training tickets in six starts out of six. A start is one random set of starting dials, as in Chapter 6.

The names for the new parts, now that each one has been shown:

| Term | Definition |
|---|---|
| Projection | A weigh-and-add layer with no gate, used to turn a card into a query, a key, or a value. |
| Attention head | One spotlight with its own query, key, value, and output dials. |
| Head width | How many numbers a query, key, or value holds. |
| Position card | A learned card for one position in the window, added to the token card. |
| Residual path | Adding a part's output to its input instead of replacing it. |

> **Misconception:** A query, a key, and a value are not stored questions or dictionary entries: they are three learned views of the same card.

**Worksheet:** to see if you understand the three learned roles and the pipeline, do [questions 7.9 to 7.15](WORKSHEET.md).

## <font color="#388bfd">A Rule or a List?</font>

The test is the ticket the one dial read, asked about either order:

```text
A pineapple B pepperoni ? A        the next token should be: pineapple
A pineapple B pepperoni ? B        the next token should be: pepperoni
```

Order A is always written first. With six toppings that makes 60 such tickets: 6 toppings for Order A, 5 left for Order B, and 2 labels to ask about give $6 \times 5 \times 2 = 60$. The head measured below has 457 dials. A model that size could reach zero training loss by storing the tickets like Chapter 4's table, one private row each. So "it fits the training tickets" proves nothing.

Three pairings (pineapple with olive, pepperoni with basil, mushroom with onion) are held out in both orders. A **held-out pairing** is two toppings that never share a training ticket, kept back to test for a rule. Each pairing can be written in 2 orders and asked about 2 labels, so $3 \times 2 \times 2 = 12$ tickets are never seen, and the other 48 train.

Measured on six different starting dials, plain gradient descent, learning rate 0.5, only the token after the question graded:

| Test | Result |
|---|---|
| The 48 training tickets | 100% in all six starts, within 46 steps |
| The 12 never-seen tickets | 100% in all six starts |
| Share of the look on the correct topping (never graded) | 91% to 97% |
| Swap the two toppings in a ticket, dials untouched | the answer follows the ticket |
| Write Order B first | 0 of 60 correct in all six starts: it names the other topping every time |

The last two rows change a ticket after training, with every dial left alone. Here is each change made to the first ticket above:

```text
A pineapple B pepperoni ? A        a training ticket: the next token should be pineapple
A pepperoni B pineapple ? A        its two toppings swapped: now it should be pepperoni
B pepperoni A pineapple ? A        Order B written first: it should be pineapple again
```

Read the rows in order:

- **It learned a rule, not a list.** A list has no entry for pairings it never saw.
- **The dials hold the procedure. The ticket holds the facts.** Training changed the dials once, and they stay. A new ticket changes only the cards flowing through, and it is gone when the forecast is read.
- **The rule it learned is the cheapest one the data allowed.** Every training ticket wrote Order A first, so "A's topping is at position 1" was always enough. That is a spot for each label, not a way to find a label. On the third ticket above, position 1 holds `pepperoni`, and that is the topping the head names.

Finding a label and then stepping to the token after it takes two looks. One head makes one. Chapter 9 gives the machine a second look, after Chapter 8 makes all of this fast enough to run.

**Worksheet:** to see if you understand how to tell a rule from a list, do [questions 7.16 to 7.20](WORKSHEET.md).

Part 2 of the [worksheet](WORKSHEET.md) (questions 7.21 to 7.32) asks every idea once more on a ticket you have not seen. Do it with this page closed.

## <font color="#388bfd">Worksheet Answers - Part 1</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**Nobody labels where to look**

1. **7.1:** only which token came next; 0, so neither topping is favored.
2. **7.2:** the look is `0.5, 0.5`, the mix is `0.5, 0.5`, and the forecast is `0.5, 0.5`. Loss $= -\ln(0.5) = 0.693$.
3. **7.3:** $0.5 - 1 = -0.5$, then 2, then $0.5 \times 0.5 = 0.25$. Blame $= -0.5 \times 2 \times 0.25 = -0.25$. The chain rule: along a path, sensitivities multiply. The wiggle gives $(0.5025 - 0.4975) \div 0.02 = 0.25$, the same as the third link.
4. **7.4:** new dial $= 0 - 1 \times (-0.25) = 0.25$. Scores `0.25, 0`; subtract 0.25 to get `0, −0.25`; raise $e$ to each to get `1.0000, 0.7788`; divide by 1.7788 to get `0.5622, 0.4378`. That is the lesson's 56.2% look at position 1.
5. **7.5:** mix `0.5622, 0.4378`; subtract 0.5622 to get `0, −0.1244`; raise $e$ to each to get `1.0000, 0.8830`; divide by 1.8830 to get `0.531, 0.469`. New loss $= -\ln(0.531) = 0.633$, smaller than 0.693. The lesson prints the same loss to four places: 0.6329.
6. **7.6:** blame $= +0.5 \times 2 \times 0.25 = +0.25$, so the new dial is $0 - 1 \times 0.25 = -0.25$. The look moves toward position 3. Positive blame tells a dial to turn down.
7. **7.7:** nobody. The only message was "the next token was pineapple". The look moved because looking at position 1 made the forecast better.
8. **7.8:** `get` is all or nothing. There is no "a little more toward this entry", so a small nudge changes nothing and blame has nothing to turn. Chapter 3's softmax made the lookup soft.

**Three learned roles, one old pipeline**

1. **7.9:** learned; learned; unchanged; unchanged; unchanged. You write 0 backward formulas. `backward` delivers the blame.
2. **7.10:** query: what this position is looking for, the argument you pass to `get`. Key: how this position can be found, the key an entry was stored under. Value: what this position hands over when found, the stored value. All three are made from the same card. Each one goes through its own set of dials.
3. **7.11:** position 0: `[1, 1, 2, 0]`. Position 5: `[3, 0, 1, 1]`. No, the two cards differ. With no position cards both would be the token card `[1, 0, 2, 0]`, so yes.
4. **7.12:** position 1: dot product 8, score 4. Position 3: dot product 4, score 2. Position 5: dot product 0, score 0. Every dot product was divided by $\sqrt{4} = 2$. The lesson's head divides by $\sqrt{8} \approx 2.83$.
5. **7.13:** scores `0, 4, 0, 2, 0, 0`; subtract 4 to get `−4, 0, −4, −2, −4, −4`; raise $e$ to each to get `0.0183, 1.0000, 0.0183, 0.1353, 0.0183, 0.0183`; divide by 1.2085 to get `0.015, 0.827, 0.015, 0.112, 0.015, 0.015`. The correct topping, at position 1, gets 0.827 of the look, about 83%. At position 3 the mask removes positions 4 and 5, so no: a change at position 5 cannot change position 3's row.
6. **7.14:** the mix is 0.827 × `[1, 0, 1, 0]` plus 0.112 × `[0, 1, 1, 0]`, which is `[0.827, 0.112, 0.939, 0]`. Position 5 now holds `[3, 0, 1, 1]` plus `[1, −1, 0, 2]`, which is `[4, −1, 1, 3]`. A replaced card would have lost what the position already knew: its own token, `A`, and where it sits.
7. **7.15:** with no position cards a token's card is the same wherever it sits, so the two tickets are the same six cards and get the same forecast. Their answers differ, so the head can be right on only one of them. The training tickets come in such pairs, and one right out of each pair is 50%.

**A rule or a list?**

1. **7.16:** always Order A; only the token after the question; only as a test.
2. **7.17:** $6 \times 5 \times 2 = 60$. Never seen: $3 \times 2 \times 2 = 12$. Left to train on: $60 - 12 = 48$.
3. **7.18:** 457 dials are enough to store all 48 training tickets, one private row each, like Chapter 4's table. So a perfect score on them could come from a list. The never-seen row shows a rule: 100% on 12 tickets it never trained on, and a list has no entry for a pairing it never saw.
4. **7.19:** `A basil B olive ? A`, and the correct next token is `basil`. No dial changed. The dials hold the procedure. The ticket holds the facts.
5. **7.20:** `B basil A olive ? A`. The correct next token is `olive`, and the head names `basil`. It took its answer from position 1, because Order A's topping sat at position 1 in every training ticket. It learned a spot for each label, not a way to find a label. Finding a label and stepping to the token after it takes two looks, and one head makes one.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Trace one nudge of a one-dial spotlight from the loss back to the dial.
- [ ] Build one trainable attention head from Chapter 6's receipts and train it on the ticket set.
- [ ] Use never-seen pairings and a swapped ticket to show whether a head learned a rule or a list.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Train the same head with no position cards, predict its accuracy before you run it, and explain the number you get.

---

[Assignment](ASSIGNMENT.md)

← [Following the Error Backward](../ScalarAutograd/) | Next: [From Glass Box to Engine](../DenseEngine/)
