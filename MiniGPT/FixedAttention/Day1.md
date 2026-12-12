<div align="center">

# The Hand-Built Spotlight - Day 1 of 2

*<font color="#8b949e">Day 1 mixes the cards by hand: first in equal shares, then in shares set by scores you write yourself.</font>*

</div>

---

Read the [chapter overview](README.md) first. It sets up the table of three cards and the grid this page fills in.

## <font color="#388bfd">Vocabulary</font>

Every term below is used on this page, in the order it appears. Each one is explained again where it first comes up.

| Term | Definition | Picture to hold |
| --- | --- | --- |
| Attention weight | The share one card gets in another card's mix. The weights in a row add up to 1. | One slice of a pie chart |
| Attention matrix | The grid of attention weights: one row for each card doing the mixing. | One pie chart per row |
| Context window | The tokens a model can look at while it works on one position. | The cards on the table |
| Causal | Allowed to use only itself and earlier positions. | Reading left to right, with no peeking ahead |
| Attention score | A number saying how much one card should count for another. Any number at all. | Points written on a scratchpad |
| Query | What the current position is looking for. | The request slip the asking card fills out |
| Key | How a card announces itself so it can be matched. | The face of the card |
| Value | The information a card adds to a mix. | What the card carries |
| Softmax | The calculation that turns a row of scores into weights that add up to 1. | The machine that turns points into pie slices |
| Attention | Scoring the available cards, turning the scores into weights, and mixing by those weights. | A pie chart, then a mix |
| Self-attention | Attention in which the cards being scored come from the same sequence as the asking card. | The cards on one table reading each other |

## <font color="#388bfd">Stage 1: Every Card Counts the Same</font>

*<font color="#8b949e">Filling 1 of 3: equal scores. Nobody decides anything, so every allowed card gets the same share.</font>*

Before one card can count for *more* than another, information has to be able to travel from earlier cards to later ones at all. Stage 1 builds that with the simplest rule there is:

> At each position, mix that card with **every card to its left**, all in equal shares.

The table of cards does not change while this happens. All three cards stay where they are. Those cards, the ones a position can look across, are its **context window**. The only thing that changes from one row to the next is **where you are standing**, and where you stand decides which cards you may mix.

![The same three cards, PINEAPPLE, PEPPERONI and PINEAPPLE, drawn three times, once for each place to stand. Standing at position 0, only card 0 is lit, with share 1, and the two cards to its right are greyed out and marked not allowed. Standing at position 1, cards 0 and 1 are lit with share one half each and card 2 is greyed out. Standing at position 2, all three cards are lit with share one third each. A note reads the table never changes, only where you stand.](assets/stage1-equal-shares.svg)

| Standing at | Share of card 0 `PINEAPPLE` | Share of card 1 `PEPPERONI` | Share of card 2 `PINEAPPLE` |
| --- | ---: | ---: | ---: |
| position 0 | $1$ | not allowed: 0 | not allowed: 0 |
| position 1 | $\frac{1}{2}$ | $\frac{1}{2}$ | not allowed: 0 |
| position 2 | $\frac{1}{3}$ | $\frac{1}{3}$ | $\frac{1}{3}$ |

That table is the grid from the overview: Filling 1 of the attention matrix. The columns are the cards on the table, and they never move. Each row is one place to stand. No column stands for a card that might come next: every number in the grid is about cards already read.

### <font color="#79c0ff">Can position 0 mix all three cards?</font>

No. The cards at positions 1 and 2 are on the table the whole time, but position 0 is not allowed to read them. A card may use itself and the cards to its left, and nothing to its right. Mixing that obeys this one-way rule is called **causal**.

The rule exists because of what the mix is for:

- The mix built at each position is what the machine uses to forecast the token that comes right after that position. [Day 2](Day2.md) ends by doing that once by hand.
- For position 0, the token that comes right after it is the card at position 1.
- If position 0's mix already contained card 1, the machine would read the answer before guessing it. That is the data leakage Chapter 2 warned about, happening inside one sequence.

So the position you stand at decides the cards you mix, and you never get to choose them separately.

### <font color="#79c0ff">The same rule in notation</font>

Only after the numbers make sense, here is Stage 1 as a formula:

$$y_i = \frac{1}{i+1} \sum_{j=0}^{i} x_j$$

| Symbol | Read it as | At position 2 of the table | In the starter code |
| --- | --- | --- | --- |
| $i$ | the position you are standing at | 2 | `queryPosition` |
| $j$ | one position being mixed in, from 0 up to $i$ | 0, then 1, then 2 | `keyPosition` |
| $x_j$ | what the card at position $j$ carries | `SWEET`, `SAVORY`, `SWEET` | one row of `values` |
| $i + 1$ | how many cards are allowed | 3 | the count of permitted positions |
| $y_i$ | the finished mix at position $i$ | one third of each card | one row of the output |

### <font color="#79c0ff">What Stage 1 gets right, and where it fails</font>

Stage 1 proves information can flow forward, and it fails on purpose. Treating every earlier card as equally important **blurs** useful and useless information together. At position 2 the mix is two thirds `SWEET` and one third `SAVORY`, only because two of the three cards happen to be pineapples. Nothing looked at what any card was. The repair is not more mixing. It is *unequal* mixing.

**Worksheet:** to see if you understand Stage 1, do [questions 3.5 to 3.10](WORKSHEET.md).

## <font color="#388bfd">Stage 2: Scores Written by Hand</font>

*<font color="#8b949e">Filling 2 of 3: manual scores. Same grid, but now a person decides which cards matter more.</font>*

Stage 2 has three parts, and each one is finished before the next begins:

| Part | What it does | Result at position 2 |
| --- | --- | --- |
| A | Give every allowed card a score, using a rule we make up. | `4, 0, 0` |
| B | Turn the scores into weights that add up to 1. | `0.965, 0.018, 0.018` |
| C | Mix what the cards carry, using those weights. | 98% `SWEET`, 2% `SAVORY` |

Stage 3, on Day 2, replaces Part A only. Parts B and C are built once, here, and reused unchanged.

### <font color="#79c0ff">Part A: Score the cards already on the table</font>

**What is being scored.** A score is not a guess about the next card. The three cards are already on the table. We stand at one position and give one score to every card that position is allowed to use. A score answers a single question: *how useful is that card to the card I am standing at?* The guess about the next card comes afterwards, from the finished mix.

**Where we stand.** Every position gets a turn, and each turn fills one row of the grid. This page works the turn of position 2, because it has the most cards to choose from. The card standing there is called the **asking card**.

![The three cards on the table, with the asking card at position 2 outlined in purple. Three arrows leave the asking card and point backward at the cards already on the table: one to card 0 PINEAPPLE labeled score 4, same face on an earlier card; one to card 1 PEPPERONI labeled score 0, different face; and one looping to the asking card itself labeled score 0, not an earlier card. To the right of the table an empty dashed outline is labeled the next card: not on the table, never scored.](assets/stage2-scoring.svg)

**What the asking card wants.** The asking card is a `PINEAPPLE`, and a `PINEAPPLE` has been on this table before, at position 0, carrying `SWEET`. The most useful thing position 2 can do is find its own earlier appearance and collect what that card carries. Real text works the same way. Read this out loud:

```text
Order A was topped with pineapple. Order B was topped with pepperoni. The topping on Order A was ____
```

The second `Order A` has to find the first `Order A`, because the answer is written right beside it. So we *want* an earlier card with the same face to count for the most, and we write a rule that says so.

**The rule.** We make it up ourselves, right now, and it is short enough to fit on an index card:

- An earlier card whose face matches the asking card's face: **4 points**.
- An earlier card whose face does not match: **0 points**.
- The asking card itself: **0 points**.
- A card to the right: no score at all. It is not allowed.

Applying the rule while standing at position 2:

| Card being scored | Is it an earlier card with the face `PINEAPPLE`? | Score |
| --- | --- | ---: |
| position 0: `PINEAPPLE`, carrying `SWEET` | Yes | 4 |
| position 1: `PEPPERONI`, carrying `SAVORY` | No, different face | 0 |
| position 2: `PINEAPPLE`, the asking card itself | No, it is not an earlier card | 0 |

Three questions students ask about those numbers:

- **Why does the asking card get a score at all?** Because it is one of the cards position 2 is allowed to mix: itself and everything to its left. It is also the newest card read, the only card Chapter 2's reader ever used, so a mix that left it out would throw away the most recent evidence. Every allowed card needs a score before Part B can run.
- **It is a `PINEAPPLE`. Why is its score not 4?** Because this rule has one job, finding an *earlier* card with the same face, and the asking card is not an earlier card. A score of 0 does not take it out of the mix: Part B still leaves it a small share. A rule that gave it 4 as well would be just as legal: the mix would then split almost evenly between the two pineapples.
- **Why 4?** No reason. It could have been 100, or 4 for a match and −50 for a mismatch. In Stage 2 a person picks the points. What matters is the order they put the cards in: which card counts most, which counts least.

A hand-written rule should make sense for the job, and this one does: it says *find my earlier appearance*. The assignment gives you a second rule, for the Order A sentence above, and asks you to write a third.

### <font color="#79c0ff">Naming the three roles</font>

You have been using three ideas without names. Attach the names now, while the example is small.

![The three cards with three labels. A request slip beside the asking card at position 2 reads QUERY: looking for PINEAPPLE. The face of every card is labeled KEY: how the card announces itself. The tag under every card is labeled VALUE: what gets mixed in. An arrow shows the one query being compared against each of the three keys.](assets/query-key-value.svg)

- When position 2 asks *"which card back there has the face PINEAPPLE?"*, that request is the **query**. It is written by the **current position alone**: one card asks.
- Each card's face (`PINEAPPLE`, `PEPPERONI`) is how the card announces itself for matching. That is its **key**. One query is compared against many keys.
- What each card carries (`SWEET`, `SAVORY`) is what goes into the mix. That is its **value**.

So Part A, restated: *compare the query against every allowed key, and give matching keys high scores.* The scores then decide how much of each value goes into the mix.

Diagrams sometimes label the current card "QUERY PINEAPPLE". The word QUERY names the job the card is doing at that moment, the way "(goalie)" beside a player's name does. The token on the card is still just `PINEAPPLE`.

**Worksheet:** to see if you understand scoring and the three roles, do [questions 3.11 to 3.15](WORKSHEET.md).

### <font color="#79c0ff">Part B: Softmax turns the scores into weights</font>

The scores at position 2 are `4, 0, 0`. They cannot go into the grid yet, for two reasons:

- **A weight is a share, so the weights in a row must add up to 1.** These scores add up to 4.
- **A share cannot be negative.** A score can be any number: 4, 0, −2.7.

Compare Stage 1, where the shares $\frac{1}{3}, \frac{1}{3}, \frac{1}{3}$ were never negative and added up to exactly 1. **Softmax** is the calculation that turns any row of scores into numbers like that. It takes three steps, always in this order:

1. **Subtract the largest score from every score.** The final answer does not change, and it keeps `Math.exp` from overflowing on large scores.
2. **Raise $e$ to each result.** Every entry becomes positive, and the gaps stretch: a higher score ends up with far more than its neighbor.
3. **Divide each entry by the total.** Now the row adds up to 1.

Here $e$ is the constant 2.718…, and raising $e$ to a number is `Math.exp` in Java.

![Four panels from left to right, each holding one number for each of the three cards. Panel 1, the scores: 4, 0, 0, drawn as one tall bar and two flat ones, with the note any numbers, these add up to 4. Panel 2, subtract the largest: 0, minus 4, minus 4. Panel 3, raise e to each: 1.0000, 0.0183, 0.0183, with the total 1.0366. Panel 4, divide by the total: 0.9647, 0.0177, 0.0177, drawn as one tall bar and two slivers, with the note the weights, these add up to 1. Underneath, three equal bars labeled one third each show Stage 1 for comparison.](assets/softmax-three-steps.svg)

Run it on the scores from Part A:

```text
scores:                [ 4.0,     0.0,     0.0  ]
subtract the max 4.0:  [ 0.0,    -4.0,    -4.0  ]
raise e to each:       [ 1.0000,  0.0183,  0.0183]
divide by 1.0366:      [ 0.9647,  0.0177,  0.0177]
```

Those three numbers are the bottom row of Filling 2. A second row to practice on, with three different scores, `2, 1, 0`:

```text
scores:                [ 2.0,     1.0,     0.0  ]
subtract the max 2.0:  [ 0.0,    -1.0,    -2.0  ]
raise e to each:       [ 1.0000,  0.3679,  0.1353]
divide by 1.5032:      [ 0.6652,  0.2447,  0.0900]
```

Two facts about softmax matter for the rest of the chapter.

**Equal scores give equal shares.** Run softmax on three equal scores, `0, 0, 0`:

```text
subtract the max:  [0, 0, 0]    raise e to each:  [1, 1, 1]    divide by 3:  [1/3, 1/3, 1/3]
```

That is Stage 1's row. **Stage 1 was never a different mechanism: it is Stage 2 with every score equal.** That is why Filling 1 is named *equal scores*.

**An allowed card never gets exactly zero.** `PEPPERONI` scored 0 and still kept a weight of 0.0177. Softmax can shrink a share to almost nothing, never to nothing. The only exact zeros in the grid belong to the cards to the right, which never receive a score in the first place.

### <font color="#79c0ff">Part C: Mix what the cards carry</font>

The weights say how much of each card goes into the mix at position 2:

| Card | Carries | Weight |
| --- | --- | ---: |
| position 0: `PINEAPPLE` | `SWEET` | 0.9647 |
| position 1: `PEPPERONI` | `SAVORY` | 0.0177 |
| position 2: `PINEAPPLE` | `SWEET` | 0.0177 |

Add up the weights by what is carried: `SWEET` gets 0.9647 + 0.0177 = 0.982, and `SAVORY` gets 0.018. The mix at position 2 is 98% sweet and 2% savory. Under Stage 1 it was 67% sweet and 33% savory. The earlier pineapple was found, and the mix shows it. That is the spotlight.

Read the 98% carefully. It describes the mix at position 2: almost all of it came from cards carrying `SWEET`. It is not a 98% chance that the next card is a pineapple. No guess about the next card has been made yet.

The whole thing (score the cards, turn the scores into weights, mix by the weights) is called **attention**. Because the cards being scored sit in the same sequence as the asking card, it is **self-attention**.

**Worksheet:** to see if you understand softmax and the mix, do [questions 3.16 to 3.21](WORKSHEET.md).

## <font color="#388bfd">Where Stage 3 Is</font>

Stages 1 and 2 each produced a finished grid. Stage 3 is the whole of [Day 2](Day2.md), and it changes exactly one part:

| | Part A: who writes the scores | Part B: scores become weights | Part C: mix |
| --- | --- | --- | --- |
| Stage 1 | Nobody: all equal | softmax | same |
| Stage 2 | You, with a points rule | softmax | same |
| Stage 3 | Arithmetic on numbers written on the cards | softmax | same |

Stage 2's rule was *"does this face read PINEAPPLE?"*, which a person answers at a glance and a machine cannot adjust. Day 2 replaces the words on the cards with numbers, so the score can come out of arithmetic.

**Day 1 homework:** finish [worksheet](WORKSHEET.md) questions 3.5 to 3.21 on paper, then do [Assignment](ASSIGNMENT.md) Part 1: equal shares, softmax, and the mix (TODOs 1 to 3).

## <font color="#388bfd">Worksheet Answers - Part 1, Questions 3.1 to 3.21</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**The setup**

1. **3.1:** already on the table; written by a person.
2. **3.2:** face `PEPPERONI`, carries `SAVORY`; the face finds a card; what it carries goes into the mix.
3. **3.3:** a name cannot be combined, so half of one name plus half of another describes nothing. A description such as `SWEET` can be mixed.
4. **3.4:** the missing row is $\frac{1}{2}, \frac{1}{2}, 0$. It belongs to the card at position 1, it adds up to 1, and its last cell (card 2, to the right) must be exactly 0.

**Stage 1**

1. **3.5:** no. Only the position you stand at decides the shares: every allowed card gets one share out of the number of allowed cards.
2. **3.6:** positions 0, 1, 2, and 3, each with share $\frac{1}{4}$.
3. **3.7:** the card's own information, with share 1.
4. **3.8:** each of the three cards gets $\frac{1}{3}$, and two of them read `OLIVE`, so $\frac{2}{3}$.
5. **3.9:** no. Position 3 is to the right of position 1, so it was never part of position 1's mix.
6. **3.10:** no. The causal rule allows itself and the cards to its left. It keeps a position from reading the token it will later be asked to forecast.

**Stage 2, Part A and the three roles**

1. **3.11:** (b), cards already on the table: card 0, card 1, and the asking card itself.
2. **3.12:** 4, 0, 0.
3. **3.13:** it is one of the allowed cards, and every allowed card needs a score. The rule rewards only an earlier card with the same face, and the asking card is not an earlier card.
4. **3.14:** query is the request slip, key is the face, value is what the card carries. The current position alone writes the query.
5. **3.15:** `4, 0, 4, 0`. Positions 0 and 2 are earlier cards with the same face, position 1 is a different face, and the asking card scores 0.

**Stage 2, Parts B and C**

1. **3.16:** they add up to 4 instead of 1, and scores in general can be negative. A share must be zero or more, and a row of shares must add up to 1.
2. **3.17:** subtract 4 to get `0, −4, −4`; raise $e$ to each to get `1.0000, 0.0183, 0.0183`; divide by 1.0366 to get `0.9647, 0.0177, 0.0177`.
3. **3.18:** subtract 4 to get `0, −4, 0, −4`; raise $e$ to each to get `1, 0.0183, 1, 0.0183`; divide by 2.0366 to get `0.491, 0.009, 0.491, 0.009`.
4. **3.19:** $\frac{1}{4}$ four times, which is Filling 1.
5. **3.20:** the same. The second list is the first with 4 added to every score, and step 1 of softmax subtracts that away.
6. **3.21:** a score can be −2.7, because a score is any number. A weight cannot, because a weight is a share.

---

← Back to [chapter overview](README.md) | Next: [Day 2](Day2.md)
