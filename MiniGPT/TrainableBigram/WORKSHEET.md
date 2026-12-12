<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 4</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">4-trainable-bigram</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 4 - A Table That Learns

<header class="worksheet-header">
  <div class="worksheet-header__field"><span class="worksheet-header__label">Name</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Date</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Block</span><span class="worksheet-header__line"></span></div>
</header>

## Part 1: As You Read

<div class="callout">
  <span class="callout__label">Task</span>
  <p class="callout__text">Part 1 follows the lesson. Stop at each <strong>Worksheet</strong> line in the lesson and answer those questions with the page open. Answers to Part 1 are in the Worksheet Answers section near the end of the <a href="README.md">lesson</a>.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (4.1 to 4.57)</span></div>

<div class="exercise-body-text">

Values of $e^x$ you will need, so no calculator is required:

| $x$ | 0 | −0.3 | −1.1 | −1.6 |
| --- | ---: | ---: | ---: | ---: |
| $e^x$ | 1.0000 | 0.7408 | 0.3329 | 0.2019 |

Values of $-\ln p$, the natural logarithm with its sign flipped. Each one was worked out before $p$ was rounded, so it matches the lesson and your Tester:

| $p$ | $\frac{2}{3}$ | 0.5 | 0.4030 | 0.3509 | $\frac{1}{3}$ | 0.25 | 0.2169 | 0.0900 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| $-\ln p$ | 0.4055 | 0.6931 | 0.9089 | 1.0474 | 1.0986 | 1.3863 | 1.5284 | 2.4076 |

The entry under $\frac{1}{3}$ is the number the lesson writes as $\ln 3$.

The lesson's order history, used all through Part 1:

</div>

<div class="exercise-body-code">

```text
token 0 = pizza      token 1 = pineapple      token 2 = pepperoni

the history reads:  pineapple pizza pineapple pizza pepperoni pizza ...
as tokens:          1, 0, 1, 0, 2, 0, ...
```

</div>

<div class="exercise-body-text">

The table has one row for each current token and one column for each possible next token. The lesson's worked row is the row for `pizza`. It holds `[1.2, 0.1, -0.4]`, in the column order `[pizza, pineapple, pepperoni]`.

</div>
</div>

### The setup (chapter overview)

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- When the table is first made, its numbers are: **counts taken from the history** / **small random numbers**.
- After that, the numbers are changed by: **a person** / **the training loop only**.
- This chapter: **trains on orders that already happened** / **generates new orders**.
- The validation history is: **scored and trained on** / **scored, never trained on**.

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.2</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Three machines, three places their numbers came from. Fill in the right-hand column.

| Machine | Where its numbers came from |
| --- | --- |
| Chapter 2: the counter | |
| Chapter 3: the spotlight | |
| Chapter 4: this table | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.3</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Write the start of the history as token numbers, then size the model.

`pineapple pizza pineapple pizza pepperoni pizza` = ____ , ____ , ____ , ____ , ____ , ____

The vocabulary has ________ tokens, so the table has ________ rows and ________ columns. That is ________ numbers in all.

</div>
</section>

</div>

### The same table, a different filling (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.4</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The newborn row for `pizza` holds `0.017, -0.023, 0.008`. Is it a row of counts, a row of probabilities, or neither? Give one piece of evidence from the numbers themselves.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

The standard name for a score like these is a ________________ .

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.5</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

A probability must obey two rules that these scores do not. Name both rules, and say why that makes probabilities hard to nudge directly.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

Each of the nine numbers is also called a ________________ , because the training loop is allowed to change it.

</div>
</section>

</div>

### One row is a forecast (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.6</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Standing at the token `pizza`, how many rows of the table does the model read? ________ Which one? ________________ Does reading a forecast change any number in the table? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.7</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Run softmax on the worked row. Fill in every cell.

| Step | `pizza` | `pineapple` | `pepperoni` |
| --- | ---: | ---: | ---: |
| The logits | 1.2 | 0.1 | −0.4 |
| Subtract the largest logit | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

The bottom row is the forecast. Its formal name is the prediction ________________ .

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.8</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A nearly empty table holds logits that are random but very close to 0. Roughly what forecast does every row make? Why does it not matter which row you read?

</div>

<div class="response-box"></div>
</section>

</div>

### Grading one guess: the loss (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.9</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

When one guess is graded, where does the right answer come from: the table or the order history? ________________ How many of the three numbers in the forecast does the grade look at? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.10</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The worked row forecasts `[0.6516, 0.2169, 0.1315]`, and the next token in the history is `pineapple`. Fill in the target.

| | `pizza` | `pineapple` | `pepperoni` |
| --- | ---: | ---: | ---: |
| The forecast | 0.6516 | 0.2169 | 0.1315 |
| The target, as a one-hot vector | | | |

Loss = −ln( ________ ) = ________

The formal name for a loss worked out this way is ________________ loss. Chapter 2 added the same penalty over every prediction in a text and called the total the ________________________________ .

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.11</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A row of logits reads `[0, 0, 0]`. What forecast does it make, and what loss does it pay no matter which token the order history shows next?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.12</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Can a logit be $-3.8$? Can a probability? Can a loss?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.13</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Chapter 3's starter checked that softmax of `[2, 1, 0]` is `[0.6652, 0.2447, 0.0900]`. If the target is index 2, what is the loss?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.14</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

One guess gave the truth $p = 0.5$; another gave it $p = 0.25$. Compute both losses. What pattern do you notice about halving?

</div>

<div class="response-box"></div>
</section>

</div>

### The wiggle experiment (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.15</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

While $z_1$ is being nudged, what happens to $z_0$ and $z_2$? What would go wrong if all three moved at once?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.16</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Finish the measurement for $z_1$, the logit of `pineapple`.

| Nudge | $z_1$ becomes | Loss after rerunning softmax |
| --- | ---: | ---: |
| Raise by 0.01 | 0.11 | 1.52056 |
| Lower by 0.01 | 0.09 | 1.53622 |

Slope = ( ________ − ________ ) ÷ ________ = ________

The slope is negative. To shrink the loss, should $z_1$ be raised or lowered? ________ Measuring all three logits this way takes how many full reruns of softmax and loss? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.17</span><span class="exercise__hint">answer</span></div>

<div class="exercise-body-text">

Draw a line from each name to its meaning.

| Name | Meaning |
| --- | --- |
| Derivative | The whole list of slopes, one for each parameter |
| Partial derivative | Measuring a slope by nudging a number and recomputing |
| Gradient | How fast one quantity changes when another is nudged |
| Finite difference | A slope for one number, measured while every other number is frozen |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.18</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The slope for $z_0$, the logit of `pizza`, is $+0.6516$. Does that number say "the answer is `pineapple`"? Say exactly what it does tell the machine.

</div>

<div class="response-box"></div>
</section>

</div>

### The shortcut: prediction minus answer sheet (Day 1)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.19</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

One guess is graded using one row of the table. How many of the nine logits get a slope from the shortcut? ________ What does this one example say about the other rows, and why?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.20</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

A row's forecast is $[0.6516, 0.2169, 0.1315]$ and the target is index 1. Write the gradient without computing anything new.

[ ________ , ________ , ________ ]

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.21</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

In your answer to 4.20, why is entry 1 the only negative number? What will *subtracting* a negative slope do to that logit?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.22</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Add up the three gradient entries. What total must they always give, and why?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.23</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A different guess put $p = 0.98$ on the truth. What is the target's slope, and what does its small size mean the update will do?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.24</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Wiggle time: with the worked row, nudging $z_2$ gives $L(z_2 + 0.01) = 1.52970$ and $L(z_2 - 0.01) = 1.52707$. Compute the slope. Which entry of the shortcut formula did you just confirm?

</div>

<div class="response-box"></div>
</section>

</div>

### One step downhill (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.25</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Who chooses the learning rate: the training loop or you? ________ Chapter 2's word for a number chosen that way is ________________ .

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.26</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Take one step on the worked row with learning rate 0.5. Fill in every cell.

| | `pizza` | `pineapple` | `pepperoni` |
| --- | ---: | ---: | ---: |
| Old logit | 1.2 | 0.1 | −0.4 |
| Gradient | 0.6516 | −0.7831 | 0.1315 |
| Learning rate × gradient | | | |
| New logit: old logit minus the line above | | | |

The new row forecasts `[0.5144, 0.3509, 0.1347]`. New loss = −ln( ________ ) = ________ . The old loss was 1.5284. Did the step help? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.27</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

After the step, which token still has the largest share of the forecast? ________________ So was one step a correction or a nudge? Explain in one sentence.

</div>

<div class="response-box"></div>
</section>

</div>

### Every adjacent pair is a flashcard (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.28</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Nobody writes the flashcards. Where do they come from? On one flashcard, what is the front and what is the back?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.29</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The training history starts `1, 0, 1, 0, 2, 0`. Write the five flashcards those six tokens hold, each as `front -> back`.

1. ________ 2. ________ 3. ________ 4. ________ 5. ________

The whole training history has 122 tokens, which makes ________ flashcards. The validation history has 42 tokens, which makes ________ flashcards.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.30</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

`pizza` is the front of 60 flashcards: 40 say `pineapple` and 20 say `pepperoni`. What is the best forecast any table can make for the row `pizza`?

[ ________ , ________ , ________ ]

Can that forecast be right on every one of the 60 cards? ________

</div>
</section>

</div>

### The training loop (Day 2)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.31</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

One training step runs these beats in order: reset, accumulate (once for each flashcard in the batch), average, step. Which beat is the only one that moves a logit? ________________ Which history do the flashcards in a batch come from? ________________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.32</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The bucket holds the gradients of 24 flashcards added together. Why is it divided by 24 before the step? What would happen to the size of the step if the batch grew to 48 and nobody divided?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.33</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Why is the bucket wiped to zero before the next batch? What does a slope left over from the last step describe?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.34</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Fill in the names. The flashcards graded together in one step are a ________________ . Adding each card's gradient into one running total is gradient ________________ . Drawing the cards at random makes the method ________________ Gradient Descent. Walking from the loss back to the logits to find the gradient is the ________________ pass.

Questions 4.35 to 4.38 are one full training step by hand, on a one-card batch. An empty row for `pizza` reads `[0, 0, 0]`; the flashcard says `pizza -> pepperoni` (index 2); the learning rate is $0.3$.

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.35</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

What is the forecast, and what loss does the card charge?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.36</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write the gradient.

[ ________ , ________ , ________ ]

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.37</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write the row after the step.

[ ________ , ________ , ________ ]

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.38</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Compute the new forecast and the new loss, and confirm the step helped.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.39</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

With 121 flashcards and a batch of 24, roughly how many steps make one epoch, and why is "epoch" only approximate in our loop?

</div>

<div class="response-box"></div>
</section>

</div>

### Watching it learn (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.40</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The trace prints two losses. Which one is measured on the flashcards the loop practices on? ________________ Which one is measured on flashcards the table may never learn from? ________________ Does measuring either one move a logit? ________ The two columns stay close together for all 300 steps. What does that tell you?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.41</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Step 0 of the trace prints `1.0987`. Which number from the table at the top of this sheet is that, to three decimals? ________ Explain why a nearly empty table must start there.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.42</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Where the floor comes from. Use your best forecast for `pizza` from 4.30. The 61 cards whose front is a topping can be forecast almost perfectly, so they pay about 0.

| Cards | How many | Each one pays | Total |
| --- | ---: | ---: | ---: |
| `pizza -> pineapple` | 40 | $-\ln\frac{2}{3}$ = ________ | |
| `pizza -> pepperoni` | 20 | $-\ln\frac{1}{3}$ = ________ | |
| The front is a topping | 61 | 0 | 0 |
| **All cards** | 121 | | |

Average loss = total ÷ 121 = ________ . The trace ended at 0.3300. Is that above or below the floor? ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.43</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A row is trained forever on a deck where two thirds of its flashcards say `pineapple` and one third say `pepperoni`. Where do its probabilities settle, and why can its loss never reach zero?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.44</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate reports final training loss $0.0001$ on this order history. Without reading a line of their code, what do you know, and what is the likeliest kind of bug?

</div>

<div class="response-box"></div>
</section>

</div>

### Learning-rate sensitivity (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.45</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The same training is run three times. Name three things that stay the same in all three runs. What is the only thing that changes?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.46</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the table from the lesson's three runs. For the last column choose from *crawls*, *settles on the floor*, and *bounces*.

| Learning rate | Final training loss | What the loss does |
| ---: | ---: | --- |
| 0.01 | | |
| 0.5 | | |
| 20 | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.47</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

The step that is too large, by hand. An empty row `[0, 0, 0]`, one flashcard `pizza -> pineapple`, learning rate 20.

| | `pizza` | `pineapple` | `pepperoni` |
| --- | ---: | ---: | ---: |
| Old logit | 0 | 0 | 0 |
| Gradient | $\frac{1}{3}$ | $-\frac{2}{3}$ | $\frac{1}{3}$ |
| New logit: old logit − 20 × gradient | | | |

The new forecast gives `pepperoni` about 0.000000002. The next flashcard says `pizza -> pepperoni`. It is charged about ________ . An untouched empty row would have been charged ________ .

</div>
</section>

</div>

### Smooth enough to steer by (Day 2)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.48</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

In the lesson's table, `pineapple`'s score rises from 0.1 to 1.1 over four rows. Over those rows, does the loss change? ________ Does right-or-wrong change? ________ At which score does right-or-wrong finally flip? ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.49</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Why can the wiggle experiment steer by the loss, and not by right-or-wrong?

</div>

<div class="response-box"></div>
</section>

</div>

### The referee: the gradient check (Day 2)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.50</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The gradient check compares two ways of getting the same slopes. Name both. Which one is the referee, and how closely must the two agree?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.51</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A passing gradient check proves one thing. What is it? Name one thing it does not prove.

</div>

<div class="response-box"></div>
</section>

</div>

### The table it learns (Day 2)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.52</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

During the 300 steps, did the loop ever count transitions or keep a tally? ________ What was the only signal steering the table?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.53</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Counting says `pizza` after `pizza` has probability 0.000. The learned table says 0.009. Why can a learned table never say exactly 0? Which Chapter 2 repair does that stand in for?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.54</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

If counting gives the same forecasts, why does the course build gradients at all?

</div>

<div class="response-box"></div>
</section>

</div>

### Every row learns alone (Day 2)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.55</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

When does a row of the table get nudged: when its token is the front of a flashcard, the back, or both? ________________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">4.56</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A batch contains three flashcards: `pizza -> pineapple`, `pineapple -> pizza`, `pizza -> pepperoni`. Which rows of the gradient table are nonzero when `step` runs, and why is `pepperoni`'s row *not* one of them?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.57</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Both topping rows learned the same rule, yet the table is 0.986 sure after `pineapple` and 0.970 sure after `pepperoni`. Why the difference?

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

A vocabulary of 50,000 tokens would need a table of ________________ parameters. What would the row of a rare token look like after training?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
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
  <p class="callout__text">Part 2 asks the same ideas again on an order history you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (4.58 to 4.78)</span></div>

<div class="exercise-body-text">

Every question in this part uses a taco stand's order history, already turned into tokens:

</div>

<div class="exercise-body-code">

```text
token 0 = taco      token 1 = mild      token 2 = hot

the history reads:  mild taco hot taco hot taco mild taco hot
as tokens:          1, 0, 2, 0, 2, 0, 1, 0, 2
```

</div>

<div class="exercise-body-text">

The stand's table has one row for each current token and one column for each possible next token, in the column order `[taco, mild, hot]`. Its row for `taco` holds `[0.5, 0.9, -0.1]`.

Values you will need in this part:

| $x$ | 0 | −0.4 | −1.0 |
| --- | ---: | ---: | ---: |
| $e^x$ | 1.0000 | 0.6703 | 0.3679 |

| $p$ | $\frac{3}{4}$ | $\frac{1}{2}$ | $\frac{1}{3}$ | 0.2659 | $\frac{1}{4}$ | $\frac{1}{5}$ | 0.1805 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| $-\ln p$ | 0.2877 | 0.6931 | 1.0986 | 1.3246 | 1.3863 | 1.6094 | 1.7121 |

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.58</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| The table's first numbers are counts taken from the history. |   |
| A logit may be negative, and a probability may not. |   |
| Training this table makes the stand's next order appear, one token at a time. |   |
| Working out a loss changes the row that made the forecast. |   |
| A held-out stretch of the history may be graded, and it may never move a logit. |   |
| The learning rate is one of the numbers the training loop adjusts. |   |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.59</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Write every flashcard the history holds, each as `front -> back`. Then fill in the deck.

1. ________ 2. ________ 3. ________ 4. ________

5. ________ 6. ________ 7. ________ 8. ________

| Flashcard front | How many cards | The backs |
| --- | ---: | --- |
| `taco` | | |
| `mild` | | |
| `hot` | | |

The history has 9 tokens. Why does it not hold 9 flashcards?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.60</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The stand's table has ________ rows and ________ columns, so it has ________ parameters. Write **yes** or **no** in every cell.

| Number | Could it be a logit? | Could it be a probability? | Could it be a loss? |
| ---: | --- | --- | --- |
| −2.5 | | | |
| 0.4 | | | |
| 7.3 | | | |

Why does the table store logits and not probabilities?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.61</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Standing at the token `taco`, run softmax on its row.

| Step | `taco` | `mild` | `hot` |
| --- | ---: | ---: | ---: |
| The logits | 0.5 | 0.9 | −0.1 |
| Subtract the largest logit | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.62</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The flashcard being graded is `taco -> hot`. Write the target as a one-hot vector: [ ____ , ____ , ____ ]

Loss = −ln( ________ ) = ________ . Formal name of this loss: ________________________

A row that knew nothing, `[0, 0, 0]`, would have paid ________ on the same card. Which of the two rows is more surprised by the truth, and what does that say about the row `[0.5, 0.9, -0.1]`?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.63</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Use the table of values. A forecast that gives the truth $\frac{1}{2}$ pays ________ . One that gives the truth $\frac{1}{4}$ pays ________ . Without a table, what does one that gives the truth $\frac{1}{8}$ pay? ________ State the pattern.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.64</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The wiggle experiment on $z_2$, the logit of `hot`, for the flashcard `taco -> hot`: $L(z_2 + 0.01) = 1.70388$ and $L(z_2 - 0.01) = 1.72027$. What were the other two logits doing during the measurement? Compute the slope. Should $z_2$ be raised or lowered to shrink the loss?

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

Measuring all three logits this way takes ________ full reruns of softmax and loss. A slope for one logit, measured while the others stay frozen, is a ________________ derivative. Measuring it by nudging and recomputing is called a ________________________ . The list of all three slopes is the ________________ .

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.65</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Now use the shortcut for the same flashcard. Write the gradient: [ ________ , ________ , ________ ]

Which entry is negative, and why that one? What do the three entries add up to?

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

A better-trained row gives `hot` a probability of 0.95 on this flashcard. The target's entry is then ________ . Will the step move that logit more or less than in the gradient you just wrote? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.66</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Compare your slope in 4.64 with the matching entry in 4.65. A test that makes this comparison for every logit is called a ________________________ . Which of the two methods is the referee? ________________ If the test passes, has it shown that the learning rate is a good one? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.67</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate says: "The gradient told the table that the answer is `hot`." Correct them. Say what the entry for `mild` in 4.65 does tell the table, and where the right answer entered the calculation.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.68</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Take one step on the row for `taco` with learning rate 0.4.

| | `taco` | `mild` | `hot` |
| --- | ---: | ---: | ---: |
| Old logit | 0.5 | 0.9 | −0.1 |
| Gradient | | | |
| Learning rate × gradient | | | |
| New logit | | | |

The new row forecasts `[0.3061, 0.4280, 0.2659]`. New loss = ________ . Did the step help? ________ Which token still has the largest share? ________ What does that tell you about one step?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.69</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

A batch of two flashcards. Start again from an empty row for `taco`, `[0, 0, 0]`. The batch is `taco -> hot` and `taco -> mild`, and the learning rate is 0.6. Fractions are fine.

| | `taco` | `mild` | `hot` |
| --- | ---: | ---: | ---: |
| Gradient from `taco -> hot` | | | |
| Gradient from `taco -> mild` | | | |
| The bucket: both added | | | |
| The average | | | |
| New logit | | | |

If the loop forgot to average, what row would the step produce instead? [ ________ , ________ , ________ ]

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.70</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Write the four beats of one training step in order.

1. ________________ 2. ________________ 3. ________________ 4. ________________

What goes wrong if the first beat is skipped?

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

The two cards graded together in 4.69 are called a ________________ . With 8 flashcards and 2 cards in each step, about ________ steps make one epoch.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.71</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A batch holds `hot -> taco` and `taco -> mild`. Which rows of the gradient table are nonzero when the step runs? Why is the row for `mild` all zeros, even though `mild` is in the batch?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.72</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Before any training, the stand's nearly empty table is graded on the whole history. About what average loss should it print? ________ A different stand has a vocabulary of 5 tokens. About what should its nearly empty table print? ________ What should you suspect if a step-0 loss is far from these numbers?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.73</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

The floor. What is the best forecast any table can make for the row `taco`? [ ________ , ________ , ________ ]

Fill in what each card pays under that forecast. Cards whose front is `mild` or `hot` can pay about 0.

| Cards | How many | Each one pays | Total |
| --- | ---: | ---: | ---: |
| `taco -> hot` | | | |
| `taco -> mild` | | | |
| The front is `mild` or `hot` | | 0 | 0 |
| **All cards** | | | |

The floor is total ÷ cards = ________ . A classmate reports an average training loss of 0.05 on this history. What do you conclude?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.74</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

The stand keeps a later stretch of its history as a validation history. May the loop draw flashcards from it? ________ May it be graded? ________ After training, the validation loss sits very close to the training loss. What does that tell you?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">4.75</span><span class="exercise__hint">choose</span></div>

<div class="exercise-body-text">

The same training is run three times, and only the learning rate changes. Write *crawls*, *settles*, or *bounces* beside each.

- Far too small: ________________
- About right: ________________
- Far too large: ________________

Now the step that is too large, by hand. An empty row `[0, 0, 0]`, the flashcard `taco -> mild`, learning rate 30. The row after the step: [ ________ , ________ , ________ ]

The new forecast gives `hot` less than one chance in a trillion. The next flashcard says `taco -> hot`. Circle what it is charged: **about 0.3** / **about 1.1** / **about 30**

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.76</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The row for `taco` is `[0.5, 0.9, s]`, where `s` is the score of `hot`, and the true next token is `hot`. The score is raised a little at a time. Fill in the last two columns.

| Score of `hot` | Chance given to `hot` | Loss | The row's top pick | Right or wrong |
| ---: | ---: | ---: | --- | --- |
| −0.1 | 0.1805 | 1.7121 | | |
| 0.3 | 0.2473 | 1.3971 | | |
| 0.6 | 0.3072 | 1.1801 | | |
| 0.8 | 0.3514 | 1.0459 | | |
| 1.0 | 0.3982 | 0.9208 | | |

Which grade moved on every row? ________________ Why can training steer by that grade and not by the other one?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.77</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

After a long, well-behaved training run, the learned row for `taco` is compared with counting. Which three numbers will it be close to? [ ________ , ________ , ________ ]

Will its entry for `taco` after `taco` be exactly 0? Explain. Then say why the course builds a training loop when counting already gives these numbers.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">4.78</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

In this deck `taco` is the front of 4 cards, and `mild` and `hot` are each the front of 2. Which row gets nudged most often? ________ Does anything the row for `mild` learns help the row for `hot`? ________ A stand with a vocabulary of 1,000 tokens would need a table of ________________ parameters. What happens to the row of a token that is almost never the front of a card?

</div>

<div class="response-box"></div>
</section>

</div>

<footer class="worksheet-footer">
  4 Worksheet - A Table That Learns
</footer>
