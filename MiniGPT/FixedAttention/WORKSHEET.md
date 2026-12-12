<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 3</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">3-fixed-attention</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 3 - The Hand-Built Spotlight

<header class="worksheet-header">
  <div class="worksheet-header__field"><span class="worksheet-header__label">Name</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Date</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Block</span><span class="worksheet-header__line"></span></div>
</header>

## Part 1: As You Read

<div class="callout">
  <span class="callout__label">Task</span>
  <p class="callout__text">Part 1 follows the lesson. Stop at each <strong>Worksheet</strong> line in the <a href="README.md">lesson</a> and answer those questions with the page open. Answers to Part 1 are at the bottom of <a href="Day1.md">Day 1</a> and <a href="Day2.md">Day 2</a>.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (3.1 to 3.39)</span></div>

<div class="exercise-body-text">

Values of $e^x$ you will need, so no calculator is required:

| $x$ | 0 | −0.5 | −1 | −2 | −4 |
| --- | ---: | ---: | ---: | ---: | ---: |
| $e^x$ | 1.0000 | 0.6065 | 0.3679 | 0.1353 | 0.0183 |

The lesson's table of cards, used all through Part 1:

</div>

<div class="exercise-body-code">

```text
position 0:  PINEAPPLE  (carries SWEET)   stat card [1, 1, 0, 0]
position 1:  PEPPERONI  (carries SAVORY)  stat card [1, 0, 1, 0]
position 2:  PINEAPPLE  (carries SWEET)   stat card [1, 1, 0, 0]  <- current
```

</div>

<div class="exercise-body-text">

Stat card slots, in order: `[topping, sweet, savory, laundry]`.

</div>
</div>

### The setup (chapter overview)

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- The three cards are: **generated one at a time** / **already on the table**.
- The numbers in this chapter are: **learned by the machine** / **written by a person**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.2</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

A card has two parts. Fill in the blanks for the card at position 1.

| Part of the card | On the card at position 1 | Its job: *finds the card* or *goes into the mix*? |
| --- | --- | --- |
| The face | | |
| What it carries | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.3</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

In Chapters 1 and 2 a token was only a name. Why can a mix not be made out of names alone? Use "half `PINEAPPLE` plus half `PEPPERONI`" in your answer.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.4</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Here is the grid from the overview with one row missing. Fill in the missing row.

| Standing at | Card 0 | Card 1 | Card 2 |
| --- | ---: | ---: | ---: |
| position 0 | 1 | 0 | 0 |
| position 1 | | | |
| position 2 | 1/3 | 1/3 | 1/3 |

Which card does the row you filled in belong to? ________ What must it add up to? ________ Which of its cells must be exactly 0? ________

</div>
</section>

</div>

### Stage 1: every card counts the same (Day 1)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.5</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

In Stage 1, does a card's face, or what it carries, change the share it gets? What is the only thing that decides the shares?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.6</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A sequence has five positions. Standing at position 3, which positions are mixed, and what share does each get?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.7</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Standing at position 0 of any sequence, what is the mix?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.8</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The sequence is `OLIVE, ONION, OLIVE, BACON`. What fraction of the mix at position 2 comes from cards whose face reads `OLIVE`? ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.9</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The card at position 3 is swapped for a completely different card. Does the mix at position 1 change? Why or why not?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.10</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate wants to stand at position 0 and mix all three cards. Is that allowed? Name the rule, and say what the rule protects.

</div>

<div class="response-box"></div>
</section>

</div>

### Stage 2, Part A: scores and the three roles (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.11</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

When position 2 hands out scores, what is being scored? Circle one, then list the cards that receive a score.

- (a) the card that will come next
- (b) cards already on the table

Cards that receive a score: ________________________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.12</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Apply the lesson's rule while standing at position 2: 4 points for an earlier card with the same face, 0 for an earlier card with a different face, 0 for the asking card.

| Card being scored | Earlier card with the face `PINEAPPLE`? | Score |
| --- | --- | ---: |
| position 0: `PINEAPPLE` | | |
| position 1: `PEPPERONI` | | |
| position 2: `PINEAPPLE`, the asking card | | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.13</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The asking card is a `PINEAPPLE`. Why does it get a score at all, and why is that score 0 and not 4?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.14</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Draw a line from each role to its picture. Then answer: which position writes the query? ________________

| Role | Picture |
| --- | --- |
| Query | What the card carries |
| Key | The request slip |
| Value | The face of the card |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.15</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The sequence is `MUSHROOM, SAUSAGE, MUSHROOM, MUSHROOM`, and you are standing at position 3. Apply the rule from 3.12. Write the four scores.

| position 0 | position 1 | position 2 | position 3 |
| ---: | ---: | ---: | ---: |
| | | | |

</div>
</section>

</div>

### Stage 2, Parts B and C: softmax and the mix (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.16</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The scores are `4, 0, 0`. Why can they not go straight into the grid as shares? Name the two things every row of shares must be.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.17</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Run softmax on the scores `4, 0, 0`. Fill in every cell.

| Step | Card 0 | Card 1 | Card 2 |
| --- | ---: | ---: | ---: |
| The scores | 4 | 0 | 0 |
| Subtract the largest score | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.18</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Run softmax on your four scores from 3.15.

| Step | position 0 | position 1 | position 2 | position 3 |
| --- | ---: | ---: | ---: | ---: |
| The scores | | | | |
| Subtract the largest score | | | | |
| Raise $e$ to each | | | | |
| Divide by the total, which is ________ | | | | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.19</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

What is softmax of `0, 0, 0, 0`? ________________ Which filling does that reproduce? ________________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.20</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Without computing: is softmax of `5, 1, 1` the same as softmax of `9, 5, 5`, or different? Why?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.21</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Can an attention score be −2.7? ________ Can an attention weight be −2.7? ________ Explain the difference in one sentence.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

</div>

### Words become numbers (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.22</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

`PINEAPPLE` is token 301 and `PEPPERONI` is token 17. Why does $301 \times 17$ tell the machine nothing about how alike the two words are?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.23</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the three stat cards.

| Card | topping | sweet | savory | laundry |
| --- | ---: | ---: | ---: | ---: |
| PINEAPPLE | | | | |
| PEPPERONI | | | | |
| GYM SOCK | | | | |

How many features does each card have? ________ What is the dimension of each feature vector? ________

</div>
</section>

</div>

### Stage 3: the dot product (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.24</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Compute `[1, 1, 0, 0] · [1, 0, 1, 0]` slot by slot.

| Feature | First card | Second card | Product |
| --- | ---: | ---: | ---: |
| topping | 1 | 1 | |
| sweet | 1 | 0 | |
| savory | 0 | 1 | |
| laundry | 0 | 0 | |
| **total** | | | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.25</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

`[1, 1, 0, 0] · [0, 0, 0, 1]` = ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.26</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

`[2, 1, 0, 0] · [1, 1, 0, 0]` = ________ (Features are not limited to 0 and 1.)

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.27</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

`[1, 1, 0, 0] · [1, −1, 0, 0]` = ________ What did the negative feature do to the score?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.28</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The cards have 4 slots. What is the *scaled* score for 3.26? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.29</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

In Stage 3 one stat card plays three roles at once. Name the three roles. What does that do to the asking card's score for itself?

</div>

<div class="response-box"></div>
</section>

</div>

### The whole calculation (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.30</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Stand at position 1 of the lesson's table and run all four steps.

| Step | Card 0 | Card 1 | Card 2 |
| --- | ---: | ---: | ---: |
| Score: dot product divided by 2 | | | |
| Mask: cross out any card to the right | | | |
| Softmax: the weights | | | |

Blend: $y_1$ = [ ________ , ________ , ________ , ________ ]

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.31</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

The card at position 2 is replaced with `GYM SOCK`. Which of the mixes $y_0$, $y_1$, $y_2$ change? ________________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.32</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

In the 4-position example matrix on the Day 2 page, the entry at row 1, column `pos3` is exactly 0.000. Why is it exactly zero and not just small?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.33</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

What must each row of any attention matrix add up to? ________ Which required test checks it?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

</div>

### What the mix is for (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.34</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair, then fill in the blank.

- The card being guessed is: **on the table** / **not on the table**.
- The choices for the guess are: **the positions on the table** / **the cards in the vocabulary**.

The mix built at position 2 is used to guess the card at position ________.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.35</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Standing at position 2 of the lesson's table, what share of the mix does the asking card get from each reader?

| Reader | Share of the asking card |
| --- | ---: |
| Chapter 2: the current token only | |
| Filling 1: equal scores | |
| Filling 2: manual scores | |
| Filling 3: computed scores | |

Which reader used the asking card and nothing else? ________________ What did the spotlight add to it? ________________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.36</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Stand at position 0 of the lesson's table. Its mix is the `PINEAPPLE` stat card alone, `[1, 1, 0, 0]`. Use the lesson's hand-written rule to turn that mix into a forecast for position 1. The third vocabulary card, `GYM SOCK`, is `[0, 0, 0, 1]`.

| Step | `PINEAPPLE` | `PEPPERONI` | `GYM SOCK` |
| --- | ---: | ---: | ---: |
| Dot product with the mix | | | |
| Subtract the largest score | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

The rule guesses: ________ The card really at position 1: ________ The probability the rule gave it: ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.37</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Two tables end in the same card: `PINEAPPLE, PEPPERONI, PINEAPPLE` and `PEPPERONI, PEPPERONI, PINEAPPLE`. Does Chapter 2's reader give them the same forecast for position 3? Does the spotlight reader? Explain what changed.

</div>

<div class="response-box"></div>
</section>

</div>

### A lookup made soft (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.38</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Give one difference between what `HashMap.get` returns and what the spotlight returns. Which of the two responds to a small change in the question?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.39</span><span class="exercise__hint">choose</span></div>

<div class="exercise-body-text">

Write the four steps of the calculation in order. Circle the one step that differs between Filling 1, Filling 2, and Filling 3.

1. ________________ 2. ________________ 3. ________________ 4. ________________

</div>
</section>

</div>

## Part 2: On Your Own

<header class="worksheet-header">
  <div class="worksheet-header__field"><span class="worksheet-header__label">Name</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Date</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Block</span><span class="worksheet-header__line"></span></div>
</header>

<div class="callout">
  <span class="callout__label">Task</span>
  <p class="callout__text">Part 2 asks the same ideas again on a table of cards you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (3.40 to 3.54)</span></div>

<div class="exercise-body-text">

Every question in this part uses this new table of cards:

</div>

<div class="exercise-body-code">

```text
position 0:  BACON  (carries SAVORY)  stat card [1, 0, 1, 0]
position 1:  HONEY  (carries SWEET)   stat card [0, 1, 0, 0]
position 2:  BACON  (carries SAVORY)  stat card [1, 0, 1, 0]  <- current
```

</div>

<div class="exercise-body-text">

Stat card slots, in order: `[topping, sweet, savory, laundry]`.

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.40</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| The three cards are produced one at a time while the chapter runs. |   |
| The cards on the table are the text the machine was trained on. |   |
| The card at position 0 may use the card at position 2 in its mix. |   |
| Every score and every stat card in this chapter was written by a person. |   |
| The mix built at position 2 is the evidence for guessing the card at position 3. |   |
| The card with the largest attention weight is the machine's guess for the next card. |   |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.41</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the whole grid for Filling 1, equal scores.

| Standing at | Card 0 `BACON` | Card 1 `HONEY` | Card 2 `BACON` |
| --- | ---: | ---: | ---: |
| position 0 | | | |
| position 1 | | | |
| position 2 | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.42</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Under Filling 1, what fraction of the mix at position 2 is `SAVORY`? ________ Did the rule look at what any card carries to arrive at that? Say in one sentence what Filling 1 cannot do.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.43</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Use this manual rule: 2 points for an earlier card with the same face, 0 for an earlier card with a different face, 0 for the asking card. Stand at position 2. Which cards receive a score? Is the card that comes after position 2 one of them?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Now fill in Filling 2's bottom row.

| Step | Card 0 | Card 1 | Card 2 |
| --- | ---: | ---: | ---: |
| The scores | | | |
| Subtract the largest score | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.44</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate says: "`HONEY` scored 0, so its weight is 0." Correct them. Then say where the exact zeros in an attention matrix do come from.

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">3.45</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Standing at position 2 of this table, name the query, one key, and one value.

| Role | On this table |
| --- | --- |
| Query | |
| A key | |
| A value | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.46</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Compute the two dot products, then scale each one. The cards have 4 slots.

| Pair | Dot product | Scaled score |
| --- | ---: | ---: |
| `BACON · BACON` | | |
| `BACON · HONEY` | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.47</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Fill in Filling 3's bottom row: the weights at position 2.

| Step | Card 0 | Card 1 | Card 2 |
| --- | ---: | ---: | ---: |
| The scaled scores | | | |
| Subtract the largest score | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.48</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Blend the three stat cards using your weights from 3.47, and compare with the equal mix.

| Mix at position 2 | topping | sweet | savory | laundry |
| --- | ---: | ---: | ---: | ---: |
| Filling 1: equal scores | | | | |
| Filling 3: dot-product scores | | | | |

Which features rose under Filling 3, and why those?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.49</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The `HONEY` card at position 1 is replaced with `GYM SOCK`, `[0, 0, 0, 1]`. Which of the mixes $y_0$, $y_1$, $y_2$ change, and which one cannot? Name the step that guarantees it.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.50</span><span class="exercise__hint">choose</span></div>

<div class="exercise-body-text">

Write the four steps of the calculation in order. Circle the one step that differs between the three fillings.

1. ________________ 2. ________________ 3. ________________ 4. ________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.51</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Under the manual rule in 3.43 the asking card scored 0. Under Filling 3 in 3.47 it took one of the largest shares of its own mix. Explain why Filling 3 could not give it 0.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.52</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The lesson calls the spotlight a lookup made soft: a dial where `HashMap.get` is a switch. Explain the difference, and say why the rest of the course needs the dial.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.53</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Change card 0, so the table reads `HONEY, HONEY, BACON`. Fill in Filling 3's weights at position 2.

| Step | Card 0 `HONEY` | Card 1 `HONEY` | Card 2 `BACON` |
| --- | ---: | ---: | ---: |
| The scaled scores | | | |
| Subtract the largest score | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

This table and the original both end in `BACON`. Is the mix at position 2 the same on both? Would a reader that uses only the current card tell the two tables apart?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">3.54</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Go back to the original table and stand at position 0. Its mix is the `BACON` stat card alone, `[1, 0, 1, 0]`. The vocabulary is two cards, `BACON` and `HONEY`. Turn the mix into a forecast for position 1: score each vocabulary card against the mix, then run softmax.

| Step | `BACON` `[1, 0, 1, 0]` | `HONEY` `[0, 1, 0, 0]` |
| --- | ---: | ---: |
| Dot product with the mix | | |
| Subtract the largest score | | |
| Raise $e$ to each | | |
| Divide by the total, which is ________ | | |

The rule guesses: ________ The card really at position 1: ________ The probability the rule gave it: ________

</div>
</section>

</div>

<footer class="worksheet-footer">
  3 Worksheet - The Hand-Built Spotlight
</footer>
