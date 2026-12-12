<div align="center">

# The Hand-Built Spotlight - Day 2 of 2

*<font color="#8b949e">Day 2 turns each card into a list of numbers, so that arithmetic can write the scores a person wrote by hand on Day 1.</font>*

</div>

---

Read [Day 1](Day1.md) first. This page keeps the same three cards, the same grid, and the same softmax, and replaces only the way the scores are written.

Keep one picture from the [chapter overview](README.md) in view all the way down this page:

```text
position:      0            1            2            3
card:          PINEAPPLE    PEPPERONI    PINEAPPLE    ?
                                         ^            ^
                                    standing here    the card to guess
```

The card at position 2 is the newest card read. The mix it builds is what a guess about position 3 is made from, and this page ends by making that guess.

## <font color="#388bfd">Vocabulary</font>

Every term below is used on this page, in the order it appears. Each one is explained again where it first comes up.

| Term | Definition | Picture to hold |
| --- | --- | --- |
| Feature | One property of a token, stored as a number. | One slot on a stat card |
| Feature vector | The ordered list of a token's features. | The whole stat card |
| Vector dimension | How many numbers a vector holds. | How many slots the card has |
| Dot product | Multiply two vectors slot by slot, then add up the products. | Compare two cards slot by slot |
| Causal mask | The step that takes the cards to the right out of the calculation, so softmax never sees them. | A hand covering the cards to the right |
| Weighted sum | A sum in which each item is first multiplied by its weight. | 38% of this card plus 23% of that one |
| Forecast | A probability for every card that could come next (Chapter 2). | The guess, with a number on every choice |

Every table on this page can be recomputed live, with any card swapped, in this demo:

[The Spotlight Bench](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/spotlight-bench.html) ([source](demos/spotlight-bench.html))

## <font color="#388bfd">Words Become Numbers</font>

Day 1's rule was *"does this card's face read PINEAPPLE?"*. A person answers that at a glance. A machine needs the score to come out of **arithmetic**, because arithmetic is the only thing later chapters can teach it to adjust. So before any formula: what has to happen to the words `PINEAPPLE` and `PEPPERONI` so that a loop of multiplications and additions can compare them?

**First idea: use the token identifiers from Chapter 1.** Say `PINEAPPLE` is token 301 and `PEPPERONI` is token 17. Multiply them? $301 \times 17$ says nothing about pizza. Chapter 1 already warned you that **identifiers are labels**. Token 301 is not "more" than token 17, and no arithmetic on labels produces meaning. One number cannot hold what a word means.

**The fix: give every token a list of numbers instead of one number.** Picture a **stat card** from a game. On Day 1 each card carried one word. Now it carries four numbers, one in each of four slots:

- Each slot is a **feature**: one property, stored as a number.
- The whole list is a **feature vector**.
- The number of slots is the vector's **dimension**. Here the dimension is 4.

With the four features `[topping, sweet, savory, laundry]`:

| Card | topping | sweet | savory | laundry |
| --- | ---: | ---: | ---: | ---: |
| PINEAPPLE | 1.0 | 1.0 | 0.0 | 0.0 |
| PEPPERONI | 1.0 | 0.0 | 1.0 | 0.0 |
| GYM SOCK | 0.0 | 0.0 | 0.0 | 1.0 |

![Three stat cards side by side: PINEAPPLE, PEPPERONI and GYM SOCK. Each card has four labeled slots: topping, sweet, savory and laundry. PINEAPPLE holds 1, 1, 0, 0. PEPPERONI holds 1, 0, 1, 0. GYM SOCK holds 0, 0, 0, 1. The topping slot is highlighted on PINEAPPLE and PEPPERONI with the note both hold 1 here: something a machine can find. A caption reads one slot is a feature, the whole card is a feature vector, four slots means dimension 4.](assets/stat-cards.svg)

Now `PINEAPPLE` and `PEPPERONI` share something a machine can find: both hold 1.0 in the `topping` slot. `GYM SOCK` shares nothing with either. `GYM SOCK` is not on the table of three cards. It is a spare card, kept to show what a complete mismatch looks like.

These numbers were written by a person and typed into the starter file. Chapter 5 is where the machine begins to learn its own.

**Worksheet:** to see if you understand why words become lists of numbers, do [questions 3.22 and 3.23](WORKSHEET.md).

## <font color="#388bfd">Stage 3: Arithmetic Writes the Scores</font>

*<font color="#8b949e">Filling 3 of 3: computed scores. Same grid, and now nobody picks the points: the numbers on the cards do.</font>*

Here is the entire matching machine, as a loop. Meet it as code before any notation:

```java
double total = 0.0;
for (int slot = 0; slot < queryCard.length; slot++) {
    total += queryCard[slot] * keyCard[slot];
}
```

`queryCard` is the asking card's stat card. `keyCard` is the stat card of one card being scored. The loop walks the two cards slot by slot, multiplies each pair, and adds everything up. That calculation is called the **dot product**, and from here on the chapter calls Filling 3's scores *dot-product scores*.

Why is multiply-then-add a way of *matching*? Because of what multiplication does in each slot:

- Both cards have the feature (`1.0 × 1.0 = 1.0`): the slot **adds to the score**.
- Either card lacks it (`1.0 × 0.0 = 0.0`): the slot **adds nothing**.

A feature only scores when **both** cards have it.

![Three side by side comparisons of the asking card PINEAPPLE, holding 1, 1, 0, 0, against another card, slot by slot. Against PINEAPPLE, 1, 1, 0, 0, the products are 1, 1, 0, 0 and the total is 2: a perfect match. Against PEPPERONI, 1, 0, 1, 0, the products are 1, 0, 0, 0 and the total is 1: a partial match. Against GYM SOCK, 0, 0, 0, 1, the products are 0, 0, 0, 0 and the total is 0: a complete mismatch. Slots where both cards hold 1 are highlighted.](assets/dot-product-slots.svg)

Watch it run three times, with every number visible.

**Perfect match.** Query PINEAPPLE `[1, 1, 0, 0]` against key PINEAPPLE `[1, 1, 0, 0]`:

| Feature | queryCard | keyCard | product |
| --- | ---: | ---: | ---: |
| topping | 1.0 | 1.0 | 1.0 |
| sweet | 1.0 | 1.0 | 1.0 |
| savory | 0.0 | 0.0 | 0.0 |
| laundry | 0.0 | 0.0 | 0.0 |
| **total** | | | **2.0** |

**Partial match.** Query PINEAPPLE against key PEPPERONI `[1, 0, 1, 0]`:

| Feature | queryCard | keyCard | product |
| --- | ---: | ---: | ---: |
| topping | 1.0 | 1.0 | 1.0 |
| sweet | 1.0 | 0.0 | 0.0 |
| savory | 0.0 | 1.0 | 0.0 |
| laundry | 0.0 | 0.0 | 0.0 |
| **total** | | | **1.0** |

**Complete mismatch.** Query PINEAPPLE against key GYM SOCK `[0, 0, 0, 1]`:

| Feature | queryCard | keyCard | product |
| --- | ---: | ---: | ---: |
| topping | 1.0 | 0.0 | 0.0 |
| sweet | 1.0 | 0.0 | 0.0 |
| savory | 0.0 | 0.0 | 0.0 |
| laundry | 0.0 | 1.0 | 0.0 |
| **total** | | | **0.0** |

The scores 2.0, 1.0, and 0.0 put the cards in the order a person would: same topping first, another topping second, a sock last. No rule about words exists anywhere. The order **came out of the numbers**. That is the jump from Stage 2 to Stage 3.

The same loop in notation:

$$a \cdot b = \sum_{k=0}^{d-1} a_k b_k$$

| Symbol | Read it as | In the perfect match above | In the starter code |
| --- | --- | --- | --- |
| $a$ | the first vector | `[1, 1, 0, 0]` | `queryCard` |
| $b$ | the second vector | `[1, 1, 0, 0]` | `keyCard` |
| $k$ | one slot, from 0 up to $d - 1$ | 0, 1, 2, 3 | `slot` |
| $d$ | the dimension: how many slots | 4 | `slotsPerCard` |
| $a \cdot b$ | the dot product | 2.0 | `total` |

### <font color="#79c0ff">Two details before the scores are used</font>

**Scaling.** Two shared slots produced a score of 2.0. If stat cards had 400 slots, the totals would grow large only because the cards got longer, and softmax would then hand almost the whole mix to one card. Dividing every score by $\sqrt{d}$ keeps scores comparable when cards get longer. With 4 slots, $\sqrt{d} = 2$:

$$s_{ij} = \frac{q_i \cdot k_j}{\sqrt{d}}$$

| Symbol | Read it as | At position 2, scoring card 1 | In the starter code |
| --- | --- | --- | --- |
| $i$ | the position of the asking card | 2 | `queryPosition` |
| $j$ | the position of the card being scored | 1 | `keyPosition` |
| $q_i$ | the asking card's vector, used as the query | `[1, 1, 0, 0]` | `queryCard` |
| $k_j$ | the scored card's vector, used as the key | `[1, 0, 1, 0]` | `keyCard` |
| $d$ | the dimension | 4, so $\sqrt{d} = 2$ | `slotsPerCard` |
| $s_{ij}$ | the score position $i$ gives position $j$ | $1.0 / 2 = 0.5$ | one entry of the scores |

The divisor depends only on how long the cards are. It never depends on the scores themselves, because a divisor that changed with the score would change the very order it is supposed to keep.

**One card, three roles.** On Day 1 a card had a face (its key) and something it carried (its value), and the asking card wrote a query. This week one stat card does all three jobs: `query = key = value`, the same four numbers. That has an honest consequence. These cards are made of 0s and 1s, so a card compared with itself scores one point for every feature it has, and no other card can score more against it. Stage 3 therefore cannot make Day 1's exception of giving the asking card 0: the asking card always holds the largest share of its own row, or ties for it. That is expected, not a bug, and *What the Mix Is For*, below, shows why it does not make the row pointless. Chapter 7 gives each role its own learned list of numbers, which is when the roles separate.

**Worksheet:** to see if you understand the dot product, do [questions 3.24 to 3.29](WORKSHEET.md).

## <font color="#388bfd">The Whole Calculation at One Position</font>

Every piece now exists. This section names the one piece that has gone unnamed, then runs all of them in order at position 2.

### <font color="#79c0ff">The causal mask</font>

Day 1's one-way rule said a card may use itself and the cards to its left. The step that enforces it is the **causal mask**: standing at position $i$, the cards to the right are taken out *before* softmax runs, and their weights are written down as exactly `0.0`.

![The row of three cards with the asking card, PEPPERONI at position 1, outlined in purple. Card 2 is greyed out and labeled covered: the causal mask. Under the cards are three rows. Row 1, score: card 0 has 0.5, card 1 has 1.0, and card 2 has no score. Row 2, mask: cards 0 and 1 are kept and card 2 is removed. Row 3, softmax: the weights are 0.378, 0.622, and 0.000, marked exactly 0. A note reads softmax runs on the two kept scores only, so the two weights add up to 1.](assets/causal-mask.svg)

A masked card is not "scored low". Softmax never sees a score for it at all, which is why a card to the right holds the only exact zero in a row. The mask makes a promise you can test: **changing a later card cannot change any earlier mix.** Your Tester proves it by swapping the last card for `GYM SOCK` and confirming that positions 0 and 1 produce identical results.

### <font color="#79c0ff">Four steps at position 2</font>

The query, the keys, and the values all come from the stat cards. The dimension is 4, so $\sqrt{d} = 2$.

![Four boxes in a row joined by arrows, showing the calculation at position 2. Box 1, score: the asking card PINEAPPLE against each card gives 1.0, 0.5, 1.0. Box 2, mask: position 2 is the last position, so nothing is removed. Box 3, softmax: the scores become the weights 0.384, 0.233, 0.384, which add up to 1. Box 4, blend: the three stat cards are multiplied by their weights and added, giving topping 1.000, sweet 0.767, savory 0.233, laundry 0.000. Under the boxes a line reads only box 1 differs between the three fillings.](assets/pipeline-at-position-2.svg)

**Step 1: score.** The query is position 2's own card, `[1, 1, 0, 0]`:

```text
s(2,0) = ([1,1,0,0] . [1,1,0,0]) / 2 = 2.0 / 2 = 1.0     (PINEAPPLE)
s(2,1) = ([1,1,0,0] . [1,0,1,0]) / 2 = 1.0 / 2 = 0.5     (PEPPERONI)
s(2,2) = ([1,1,0,0] . [1,1,0,0]) / 2 = 2.0 / 2 = 1.0     (itself)
```

**Step 2: mask.** Position 2 is the last position, so there is nothing to remove. At position 1, the score for position 2 would never have been computed.

**Step 3: softmax.** The scores `1.0, 0.5, 1.0` become:

```text
subtract the max 1.0:  [ 0.0,    -0.5,     0.0  ]
raise e to each:       [ 1.0000,  0.6065,  1.0000]
divide by 2.6065:      [ 0.3837,  0.2327,  0.3837]
```

**Step 4: blend.** Multiply each card's value vector by its weight and add, slot by slot. A sum like this, in which every item is first multiplied by its weight, is a **weighted sum**:

```text
y2 = 0.3837*[1,1,0,0] + 0.2327*[1,0,1,0] + 0.3837*[1,1,0,0]
   = [1.0000, 0.7673, 0.2327, 0.0000]
```

$$y_i = \sum_{j=0}^{i} a_{ij} v_j$$

| Symbol | Read it as | At position 2 | In the starter code |
| --- | --- | --- | --- |
| $a_{ij}$ | the weight position $i$ gives position $j$ | 0.3837, 0.2327, 0.3837 | one row of `attentionWeights` |
| $v_j$ | the value vector of the card at position $j$ | the three stat cards | one row of `values` |
| $y_i$ | the blended result at position $i$ | `[1.0000, 0.7673, 0.2327, 0.0000]` | one row of the output |

Put that next to Stage 1's equal mix at the same position:

| Mix at position 2 | topping | sweet | savory | laundry |
| --- | ---: | ---: | ---: | ---: |
| Stage 1: equal scores | 1.000 | 0.667 | 0.333 | 0.000 |
| Stage 3: dot-product scores | 1.000 | **0.767** | **0.233** | 0.000 |

The `sweet` number rose and `savory` fell, because the query found the pineapple cards, and **no line of code anywhere mentions the word "pineapple"**. The preference came entirely from multiply-and-add over four slots.

### <font color="#79c0ff">The four steps never changed</font>

All three fillings are now built. Line them up, with the one Chapter 7 will add, and watch which column moves:

```text
              where the scores come from              mask      softmax     blend
Filling 1:    every allowed card scores the same  ->  same  ->   same  ->   same
Filling 2:    your hand-written rule              ->  same  ->   same  ->   same
Filling 3:    queryCard . keyCard / sqrt(slots)   ->  same  ->   same  ->   same
Chapter 7:    learned query . learned key         ->  same  ->   same  ->   same
```

> **The four steps (score, mask, softmax, blend) never change. Only where the scores come from does.**

This also settles a bug students write every year. If an implementation of Filling 3 ever *uses* Filling 1's matrix as an ingredient, something has been misunderstood. The fillings replace each other's scores. They never stack.

### <font color="#79c0ff">From one row to the whole grid</font>

You have been comparing one query against one key per loop call. Stack every card's vector as one **row** of a table:

```text
                 topping  sweet  savory  laundry
row 0  PINEAPPLE   1.0     1.0    0.0     0.0
row 1  PEPPERONI   1.0     0.0    1.0     0.0
row 2  PINEAPPLE   1.0     1.0    0.0     0.0
```

A stack of vectors is all a **matrix** is. Running your dot-product loop once per row, one query against the whole stack, gives one score per row in a single sweep. Mathematicians call that sweep a matrix multiplication. **Matrix notation is bookkeeping for the loop you already wrote, not new math.** This course keeps the loops, and Chapter 8 makes them fast.

Do the four steps for *every* position's query, and collect each row of weights. That is the attention matrix from the overview, and your code must print it. A 4-position example in the required format, with made-up weights that show the layout only:

```text
                 pos0    pos1    pos2    pos3
position 0      1.000   0.000   0.000   0.000
position 1      0.420   0.580   0.000   0.000
position 2      0.110   0.190   0.700   0.000
position 3      0.080   0.690   0.100   0.130
```

Every row adds up to 1. Everything above the diagonal is exactly 0: the mask's staircase.

**Worksheet:** to see if you understand the whole calculation, do [questions 3.30 to 3.33](WORKSHEET.md).

## <font color="#388bfd">What the Mix Is For</font>

The four steps end in a mix, `[1.0000, 0.7673, 0.2327, 0.0000]`, and a fair question is what anyone does with it. This section answers three things students ask at this point: why the asking card is inside its own mix, whether its own share always wins, and how a mix becomes a guess about the next card.

### <font color="#79c0ff">Why the asking card is in its own mix</font>

Row 2 of the grid has one job: collect the evidence for guessing the card at position 3.

- **The asking card writes the query because the guess is made from where it stands.** Position 2 is the last card read, so the card that follows it is the one to guess.
- **The asking card is in the mix because it is evidence too.** It is the newest card on the table. Leaving it out would mean guessing the next card while ignoring the one just read.

Chapter 2's reader did the opposite: it used the newest card and nothing else. Written as a row of this grid, that reader hands the current card the whole mix:

| Reader, standing at position 2 | Card 0 `PINEAPPLE` | Card 1 `PEPPERONI` | Card 2 `PINEAPPLE`, the asking card |
| --- | ---: | ---: | ---: |
| Chapter 2: the current token only | 0 | 0 | 1 |
| Filling 1: equal scores | 0.333 | 0.333 | 0.333 |
| Filling 2: manual scores | 0.965 | 0.018 | 0.018 |
| Filling 3: computed scores | 0.384 | 0.233 | 0.384 |

So the spotlight did not add the current card to the calculation. The current card was all Chapter 2 had. What the spotlight added is the two columns to its left.

### <font color="#79c0ff">Does the asking card's own share always win?</font>

In Filling 3 the asking card always holds the largest share or ties for it, for the reason given under *One card, three roles*. The largest share is not the same as most of the mix. Keep the asking card and change only card 0:

| Table of cards | Share of card 0 | Share of card 1 | Share of the asking card | Mix: `sweet` | Mix: `savory` |
| --- | ---: | ---: | ---: | ---: | ---: |
| `PINEAPPLE, PEPPERONI, PINEAPPLE` | 0.3837 | 0.2327 | 0.3837 | 0.7673 | 0.2327 |
| `PEPPERONI, PEPPERONI, PINEAPPLE` | 0.2741 | 0.2741 | 0.4519 | 0.4519 | 0.5481 |

On the second table the asking card has the largest share, 45%, and the two earlier cards together still hold 55%. Their `savory` outweighs its `sweet`. Both tables end in the same `PINEAPPLE`, and the two mixes are different. That difference is the information the earlier cards added.

A weight is also not an answer. Standing at position 1 of the lesson's table, `PEPPERONI` gave itself 62% and the earlier `PINEAPPLE` 38%. The card that came next was `PINEAPPLE`. A weight says where the mix was collected from. It does not say what comes next.

### <font color="#79c0ff">From a mix to a guess</font>

Nothing so far has guessed a card. Here is one way to do it, written by hand like everything else this week. It is not in the starter code. It is on this page so you can watch a mix being used.

The guess is about a card that is **not on the table**, so the choices cannot be positions. The choices are every card the machine knows, which Chapter 1 called its vocabulary. This week that is three cards: `PINEAPPLE`, `PEPPERONI`, and `GYM SOCK`. The rule has two steps, and you already own both tools:

1. **Score every vocabulary card against the mix,** with the plain dot product. A card that resembles the mix scores high.
2. **Run softmax on those scores.** The result is a probability for every card that could come next. Chapter 2 called that a **forecast**, and it is what Chapter 2's loss grades.

At position 2 of the lesson's table the mix is `[1.0000, 0.7673, 0.2327, 0.0000]`:

| Vocabulary card | Its stat card | Dot product with the mix | After softmax |
| --- | --- | ---: | ---: |
| `PINEAPPLE` | `[1, 1, 0, 0]` | 1.0000 + 0.7673 = 1.7673 | 0.5693 |
| `PEPPERONI` | `[1, 0, 1, 0]` | 1.0000 + 0.2327 = 1.2327 | 0.3335 |
| `GYM SOCK` | `[0, 0, 0, 1]` | 0.0000 | 0.0972 |

The forecast for position 3 is 57% `PINEAPPLE`, 33% `PEPPERONI`, 10% `GYM SOCK`. Now run the same rule on the second table from above, which ends in the same card:

| Table of cards | The mix at position 2 | `PINEAPPLE` | `PEPPERONI` | `GYM SOCK` | Guess |
| --- | --- | ---: | ---: | ---: | --- |
| `PINEAPPLE, PEPPERONI, PINEAPPLE` | `[1.0000, 0.7673, 0.2327, 0.0000]` | 0.5693 | 0.3335 | 0.0972 | `PINEAPPLE` |
| `PEPPERONI, PEPPERONI, PINEAPPLE` | `[1.0000, 0.4519, 0.5481, 0.0000]` | 0.4282 | 0.4715 | 0.1003 | `PEPPERONI` |

**Two tables end in the same card and get two different forecasts.** Chapter 2's reader could never do that: it reads only the last card, so it has to answer both tables the same way. That is what the earlier columns of the grid buy, and it is the reason for every calculation on this page.

Is the rule any good? Check it where the answer is already on the table. Standing at position 1, the mix is `[1.0000, 0.3775, 0.6225, 0.0000]`, and the rule's forecast is 0.3953 `PINEAPPLE`, 0.5050 `PEPPERONI`, 0.0997 `GYM SOCK`. Uncover position 2: the card is `PINEAPPLE`. The rule gave the right card a probability of 0.3953, and Chapter 2's loss charges $-\ln(0.3953) = 0.928$ for that.

So the rule guessed wrong, and that is no surprise: "the next card resembles the mix" is something a person made up in a minute. Two things in this chapter were written by a person, and later chapters replace both with numbers the machine finds for itself:

| Written by hand this week | What replaces it | Where |
| --- | --- | --- |
| The rule that turns a mix into a forecast | Numbers the machine adjusts until the loss goes down | Chapters 4 and 5 |
| The numbers on the stat cards, which produce the scores | Learned cards, then a learned query, key, and value | Chapters 5 and 7 |

The only teacher either one ever gets is the one used above: uncover the next card and grade the forecast.

**Worksheet:** to see if you understand what the mix is for, do [questions 3.34 to 3.37](WORKSHEET.md).

## <font color="#388bfd">A Lookup Made Soft</font>

You already own a tool that finds earlier information by matching: `HashMap.get`. Put the two side by side.

| | `HashMap.get(key)` | The spotlight |
| --- | --- | --- |
| What counts as a match | the key is exactly equal | the dot product is large |
| What comes back | one stored value, or nothing | a blend of every allowed value |
| How much each entry contributes | all of it or none of it | a weight between 0 and 1 |
| Change the question a little | the answer stays put, or jumps to another entry | every weight shifts a little |

Attention is a lookup with the all-or-nothing taken out. At position 2 it returned 38% of the first card, 23% of the second, and 38% of the third.

The last row of the table is why the rest of this course works. A dial can be improved by small turns. A switch cannot: turn it slightly and nothing happens. Chapter 4 teaches a machine to improve itself by small turns, and that only works on machinery that responds to them. Softmax is what makes this lookup respond.

Two more facts follow from the blend being a weighted sum:

- **The blend is a graded answer.** The mix `[1.000, 0.767, 0.233, 0.000]` says "mostly sweet, some savory". It never picks one card.
- **The sum has no sense of order.** Swap the two earlier cards and each weight travels with its card, so the blend at position 2 is the same to the last digit. The spotlight cannot tell which card came first, and Chapter 7 has to give it a way.

[The Soft Lookup](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/soft-lookup.html) ([source](demos/soft-lookup.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Dial or Switch</strong></summary>

*Concept: Slide the asking card and compare a lookup that jumps with a lookup that shifts.*

![Two panels showing the same three cards: PINEAPPLE at position 0, PEPPERONI at position 1, and the asking card itself at position 2. On the left, labeled HashMap.get, one arrow reaches PINEAPPLE, marked 100 percent, and the other two cards are marked 0, with the caption a switch. On the right, labeled the spotlight, three arrows of different thickness reach all three cards with weights 0.384, 0.233 and 0.384, with the caption a dial.](assets/hard-and-soft-lookup.svg)

## Task

1. Open [The Soft Lookup](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/soft-lookup.html). Press **The lesson's row** and confirm the spotlight's weights read 0.384, 0.233, 0.384.
2. Slide the asking card slowly from sweet to savory. Record where `HashMap.get` changes its answer, and what the spotlight's weights did at that same moment.
3. In Step 2, describe each of the two curves in one sentence. Write which one is the dial and which one is the switch.
4. Set the sharpness to 0, then to 8. Record the weights each time, and name the filling that sharpness 0 reproduces.
5. In Step 3, press **Swap positions 0 and 1**. Record what changed and what did not.

*(Standalone file: [activities/01-dial-or-switch.md](activities/01-dial-or-switch.md))*

</details>

### <font color="#79c0ff">What changed since Chapter 2</font>

```text
Chapter 2 - the bigram reader           Chapter 3 - the spotlight reader

one current token                       one current position
        |                                       |
look up ONE row of                      compare its query against the key of
transition counts                       EVERY allowed position (itself + earlier)
        |                                       |
        |                               one score per allowed position
        |                                       |
        |                               softmax: scores -> weights (sum to 1)
        |                                       |
        |                               weighted blend of those positions' values
        |                                       |
next-token probabilities                next-token probabilities
(counted from the training text)        (a hand-written rule this week,
                                         learned from Chapter 4 on)
```

The bigram reader's whole context was one token and one table lookup. The spotlight reader's context is every allowed position, each weighted by how well it matched. Both readers end in the same place: a probability for every token that could come next.

Students always ask whether this is part of training, or evaluation, or generation. It is the **engine all three call**. Whether a model is training, being graded on held-out text, or writing for a user, this same score, mask, softmax, blend calculation is how it reads its context. What differs is what happens to the forecast afterwards:

- **Training** uncovers the next token, grades the forecast, and uses the grade to improve the machine.
- **Evaluation** uncovers the next token and grades the forecast. It improves nothing.
- **Generation** has no next token to uncover. It draws one from the forecast, puts it on the table, and reads again from the new position.

In this chapter nothing is trained at all, which is why the mechanism is easy to see.

**Worksheet:** to see if you understand the soft lookup, do [questions 3.38 and 3.39](WORKSHEET.md).

## <font color="#388bfd">In-Class Activity: The Classmate Matrix</font>

Feature vectors feel abstract until the vector is *you*. In this activity the class builds a real attention matrix over itself. Nothing typed into the page leaves the browser.

[The Classmate Matrix](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/classmate-matrix.html) ([source](demos/classmate-matrix.html))

1. **Choose the feature slots together.** As a class, pick six to nine qualities, for example: stressed, happy, overworked, friendly, skilled at cooking, athletic, funny, charismatic, frugal.
2. **Fill in your stat card.** Rank yourself 0–10 on every quality. A nickname or an invented persona works as well as your real name. The math cannot tell the difference, which is a lesson in what a feature vector does and does not know.
3. **One dot product by hand first.** Pair up. Pick three of the qualities ($d = 3$), divide each ranking by 10 so the features sit between 0 and 1, and compute your score against your partner's card: multiply slot by slot, add, divide by $\sqrt{3}$. This is TODO 4 with people instead of toppings.
4. **Enter the roster.** Type or paste everyone's rankings into the page. It scores every pair and runs softmax on each row to make the class attention matrix.
5. **Read the matrix.** Row $i$ is student $i$'s attention. Whose row concentrates on one or two classmates? Whose spreads out almost evenly, and what would that row have looked like in Stage 1?
6. **Run a retrieval query.** Switch the spotlight to a custom request ("looking for a study partner: happy 9, funny 7, overworked 2") and see whom the weights land on. A query does not have to be one of the keys.
7. **Turn on the causal mask.** Mask by roster order: student 0 may attend only to themselves, and the last student may attend to everyone. Same cards, same math: only the permission rule changed.

> **Warning:** A dark cell between two students describes a handful of self-reported numbers, not friendship, compatibility, or worth.

Say that out loud before showing the matrix. It is the same reason a large attention weight is never a complete explanation of a model's decision.

**Day 2 homework:** finish [worksheet](WORKSHEET.md) questions 3.22 to 3.39 on paper, do [Assignment](ASSIGNMENT.md) Part 2 (TODOs 4 to 7 and the concept questions), then do worksheet Part 2 with both day pages closed.

## <font color="#388bfd">Worksheet Answers - Part 1, Questions 3.22 to 3.39</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**Words become numbers**

1. **3.22:** identifiers are labels. Token 301 is not "more" than token 17, so their product says nothing about what the words mean.
2. **3.23:** PINEAPPLE `1, 1, 0, 0`; PEPPERONI `1, 0, 1, 0`; GYM SOCK `0, 0, 0, 1`. Each card has 4 features, so the dimension is 4.

**Stage 3**

1. **3.24:** products `1, 0, 0, 0`, total 1.0. Only `topping` is shared.
2. **3.25:** 0.0.
3. **3.26:** 3.0.
4. **3.27:** 0.0. The `sweet` slot contributed $1 \times (-1) = -1$, which cancelled the `topping` slot. A feature can subtract as well as add.
5. **3.28:** $3.0 / \sqrt{4} = 1.5$.
6. **3.29:** query, key, and value. Every card matches itself perfectly, so the asking card always gets a large share of its own mix.

**The whole calculation**

1. **3.30:** scaled scores `0.5, 1.0`; weights `0.3775, 0.6225`; $y_1$ = `[1.0, 0.3775, 0.6225, 0.0]`.
2. **3.31:** only $y_2$. Positions 0 and 1 never use position 2.
3. **3.32:** position 3 is to the right of position 1. The mask removed it before softmax, so it never had a small score: it had no score.
4. **3.33:** 1, approximately, in floating point. The required test that each attention-matrix row sums to approximately one.

**What the mix is for**

1. **3.34:** not on the table; the cards in the vocabulary; position 3.
2. **3.35:** Chapter 2's reader 1; Filling 1 0.333; Filling 2 0.018; Filling 3 0.384. Chapter 2's reader used the asking card and nothing else. The spotlight added the earlier cards.
3. **3.36:** dot products `2, 1, 0`; subtract 2 to get `0, −1, −2`; raise $e$ to each to get `1.0000, 0.3679, 0.1353`; divide by 1.5032 to get `0.6652, 0.2447, 0.0900`. The rule guesses `PINEAPPLE`. The card at position 1 is `PEPPERONI`, which got 0.2447, so the rule guessed wrong.
4. **3.37:** Chapter 2's reader gives both tables the same forecast, because it reads only the last card and that is `PINEAPPLE` both times. The spotlight reader gives different forecasts: card 0 changed, so the mix went from 0.7673 `sweet` and 0.2327 `savory` to 0.4519 `sweet` and 0.5481 `savory`, and the guess went from `PINEAPPLE` to `PEPPERONI`.

**A lookup made soft**

1. **3.38:** `HashMap.get` returns all of one entry or nothing, and the spotlight returns a share of every allowed card. The spotlight responds to a small change: every weight shifts a little.
2. **3.39:** score, mask, softmax, blend. Only the score step differs between the fillings.

---

← [Day 1](Day1.md) | Back to [chapter overview](README.md)
