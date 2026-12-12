<div align="center">

# The Hand-Built Spotlight - Day 2 of 2

*<font color="#8b949e">Day 2 turns each card into a list of numbers, so that arithmetic can write the scores a person wrote by hand on Day 1.</font>*

</div>

---

Read [Day 1](Day1.md) first. This page keeps the same three cards, the same grid, and the same softmax, and replaces only the way the scores are written.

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

**One card, three roles.** On Day 1 a card had a face (its key) and something it carried (its value), and the asking card wrote a query. This week one stat card does all three jobs: `query = key = value`, the same four numbers. That has an honest consequence. Every card matches *itself* perfectly, so Stage 3 cannot make Day 1's exception of giving the asking card 0. The asking card always gets a large share of its own mix. That is expected, not a bug. Chapter 7 gives each role its own learned list of numbers, which is when the roles separate.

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

Do the four steps for *every* position's query, and collect each row of weights. That is the attention matrix from the overview, and your code must print it. A 4-position example in the required format:

```text
                 pos0    pos1    pos2    pos3
position 0      1.000   0.000   0.000   0.000
position 1      0.420   0.580   0.000   0.000
position 2      0.110   0.190   0.700   0.000
position 3      0.080   0.690   0.100   0.130
```

Every row adds up to 1. Everything above the diagonal is exactly 0: the mask's staircase.

**Worksheet:** to see if you understand the whole calculation, do [questions 3.30 to 3.33](WORKSHEET.md).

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
next-token probabilities                one score per allowed position
                                                |
                                        softmax: scores -> weights (sum to 1)
                                                |
                                        weighted blend of those positions' values
```

The bigram reader's whole context was one token and one table lookup. The spotlight reader's context is every allowed position, each weighted by how well it matched.

Students always ask whether this is part of training, or evaluation, or generation. It is the **engine all three call**. Whether a model is training, being graded on held-out text, or writing for a user, this same score, mask, softmax, blend calculation is how it reads its context. In this chapter nothing is trained at all, which is why the mechanism is easy to see.

**Worksheet:** to see if you understand the soft lookup, do [questions 3.34 and 3.35](WORKSHEET.md).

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

**Day 2 homework:** finish [worksheet](WORKSHEET.md) questions 3.22 to 3.35 on paper, do [Assignment](ASSIGNMENT.md) Part 2 (TODOs 4 to 7 and the concept questions), then do worksheet Part 2 with both day pages closed.

## <font color="#388bfd">Worksheet Answers - Part 1, Questions 3.22 to 3.35</font>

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

**A lookup made soft**

1. **3.34:** `HashMap.get` returns all of one entry or nothing, and the spotlight returns a share of every allowed card. The spotlight responds to a small change: every weight shifts a little.
2. **3.35:** score, mask, softmax, blend. Only the score step differs between the fillings.

---

← [Day 1](Day1.md) | Back to [chapter overview](README.md)
