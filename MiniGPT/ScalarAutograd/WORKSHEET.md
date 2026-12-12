<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 6</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">6-scalar-autograd</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 6 - Following the Error Backward

<header class="worksheet-header">
  <div class="worksheet-header__field"><span class="worksheet-header__label">Name</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Date</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Block</span><span class="worksheet-header__line"></span></div>
</header>

## Part 1: As You Read

<div class="callout">
  <span class="callout__label">Task</span>
  <p class="callout__text">Part 1 follows the lesson. Stop at each <strong>Worksheet</strong> line in the lesson and answer those questions with the page open. Answers to Part 1 are near the bottom of the <a href="README.md">lesson</a>, under Worksheet Answers.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (6.1 to 6.49)</span></div>

<div class="exercise-body-text">

Values of $e^x$ and of the natural logarithm $\ln x$ you will need, so no calculator is required:

| $x$ | 0 | −1 | −2 | −2.7007 | −3.1664 |
| --- | ---: | ---: | ---: | ---: | ---: |
| $e^x$ | 1.0000 | 0.3679 | 0.1353 | 0.0672 | 0.0422 |

| $x$ | 1 | 1.1093 | 1.5032 | 2 | 4 |
| --- | ---: | ---: | ---: | ---: | ---: |
| $\ln x$ | 0.0000 | 0.1037 | 0.4076 | 0.6931 | 1.3863 |

The lesson's three running examples, used all through Part 1:

</div>

<div class="exercise-body-code">

```text
first trace:      c = a * b        L = c + a
                  a = 2, b = 3

practice graph:   z = w * x + b    a = max(0, z)    L = a * a
                  w = 2, x = 3, b = -5

featured flashcard:
  context    pineapple pizza pineapple        truth: pizza
  order      [ pizza,  pineapple, pepperoni ]
  scores     [ 1.5504, -1.6160,   -1.1503 ]
  forecast   [ 0.9015,  0.0380,    0.0605 ]
```

</div>
</div>

### The setup: the loop and the starting line

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- This week's training starts from: **Chapter 5's frozen weights** / **49 brand-new random numbers**.
- Every training step grades: **a random handful of flashcards** / **every flashcard in the training history**.
- From one training step to the next, the machine keeps: **only the 49 parameters** / **every record written during the last forecast**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.2</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Chapter 4's loop has four beats. Write **on** or **off** in every cell.

| Beat of the loop | Chapter 5 | This chapter |
| --- | --- | --- |
| 1. Forecast | | |
| 2. Grade | | |
| 3. Measure the slope | | |
| 4. Nudge | | |

</div>
</section>

</div>

### The dead end, receipts, and the six sensitivities (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.3</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

A receipt is written at the moment its operation runs. At that moment, does it know anything about the loss, or about what happens to its result later? List the three things it does hold.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.4</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The wiggle experiment needs two full runs of the pipeline to measure the slope of one parameter.

| Machine | Parameters | Pipeline runs for one flashcard, by wiggling |
| --- | ---: | ---: |
| This chapter's network | 49 | |
| The final course model | about 42,000 | |

What does this chapter promise in place of all those runs?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.5</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the sensitivity each receipt records.

| Operation | Sensitivity to $x$ | Sensitivity to $y$ |
| --- | --- | --- |
| $x + y$ | | |
| $x - y$ | | |
| $x \cdot y$ | | |

| Operation | Sensitivity to $x$ |
| --- | --- |
| $\max(0, x)$ when $x$ is above 0 | |
| $\max(0, x)$ when $x$ is 0 or below | |
| $e^{x}$ | |
| $\ln(x)$ | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.6</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

The receipt for $p = u \cdot v$ with $u = -2$, $v = 5$: what result does it hold, and what sensitivity does it record for each ingredient?

Result: ________ Sensitivity for $u$: ________ Sensitivity for $v$: ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.7</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

The gate $r = \max(0, z)$: what sensitivity does its receipt record at $z = 3$? At $z = -3$? At exactly $z = 0$?

At $z = 3$: ________ At $z = -3$: ________ At exactly $z = 0$: ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.8</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

The receipt for $d = u - v$ with $u = 1$, $v = 4$: the result and both sensitivities. Now blame of $-2$ arrives at $d$: how much reaches $u$, and how much reaches $v$?

Result: ________ Sensitivity for $u$: ________ Sensitivity for $v$: ________

Blame reaching $u$: ________ Blame reaching $v$: ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.9</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The receipt for $e^{x}$ at $x = 0$: result and sensitivity. The receipt for $\ln(x)$ at $x = 2$: result and sensitivity.

| Receipt | Result | Sensitivity |
| --- | ---: | ---: |
| $e^{x}$ at $x = 0$ | | |
| $\ln(x)$ at $x = 2$ | | |

</div>
</section>

</div>

### The chain rule and the first trace (Day 1)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.10</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

In the first trace, $a = 2$ and $b = 3$ are given. Which two numbers does the forward pass compute? The audit then says the blame for $a$ is 4. Is 4 the new value of $a$? Say what the 4 means.

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.11</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the blanks. Along one path, sensitivities ________________. When blame reaches the same number by two different paths, the deliveries ________________. The first rule is called the ________________ and the second is called ________________.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.12</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Audit the first trace by hand.

| Path from $a$ to $L$ | Sensitivity entering $c$ | Sensitivity entering $L$ | Blame delivered |
| --- | ---: | ---: | ---: |
| through $c$ | | | |
| direct | not on this path | | |
| **total blame for $a$** | | | |

Blame for $b$, which has one path: ________ × ________ = ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.13</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Check the blame for $a$ with a wiggle. Raise $a$ from 2 to 2.01 and keep $b = 3$.

$c$ = ________ $L$ = ________ $L$ moved by ________ for a wiggle of 0.01, so the rate is ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.14</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Rerun the first trace with $a = 4$, $b = 2$: forward values of $c$ and $L$, and both leaf blames.

$c$ = ________ $L$ = ________ Blame for $a$: ________ Blame for $b$: ________

</div>
</section>

</div>

### The receipt as an object, and the practice graph (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.15</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Read this line of code: `Value L = a.multiply(b).add(a);` Which `Value`s in it are leaves? How many new receipts does the line write? Does either operation change `a` or `b`?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.16</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Fill in the trace table for the practice graph.

| Receipt | How it was made | Forward number | Accumulated blame |
| --- | --- | ---: | ---: |
| $L$ | $a \cdot a$ | | 1, the seed |
| $a$ | $\max(0, z)$ | | |
| $z$ | product $+\, b$ | | |
| product | $w \cdot x$ | | |
| $b$ | leaf | −5 | |
| $w$ | leaf | 2 | |
| $x$ | leaf | 3 | |

The blame for $a$ is not 1. Explain where each part of it comes from.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.17</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The practice graph with $x = 1$ (keep $w = 2$, $b = -5$): trace forward, then explain what the audit delivers to $w$, $x$, and $b$, and why.

product = ________ $z$ = ________ $a$ = ________ $L$ = ________

</div>

<div class="response-box"></div>
</section>

</div>

### The audit order and `backward` (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.18</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Before the audit may grade a receipt, what must already be finished? And before the audit starts, what gradient does every receipt in a newly built graph hold?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.19</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Each list below orders the four receipts of the first trace. Write **valid** or **not valid** beside each one as a topological order.

- `[a, b, c, L]` ________________
- `[b, a, c, L]` ________________
- `[a, c, b, L]` ________________
- `[L, c, b, a]` ________________

In which direction does the audit walk a valid list? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.20</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The diamond graph: $s = a + b$, $\,p = a \cdot b$, $\,L = s \cdot p$, with $a = 2$, $b = 3$. Forward all three values, then audit by hand: show the two-path addition for both $a$ and $b$.

$s$ = ________ $p$ = ________ $L$ = ________ Blame for $s$: ________ Blame for $p$: ________

| Leaf | Delivered through $s$ | Delivered through $p$ | Total blame |
| --- | ---: | ---: | ---: |
| $a$ | | | |
| $b$ | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.21</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Call `backward` a second time on the diamond's graph, with no zeroing anywhere. What does $a$'s blame read now, and which single character of the audit loop made it happen?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.22</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The line inside the audit loop is `parent.gradient += localDerivative * receipt.gradient;` Which part of the line is the chain rule, and which part is gradient accumulation? If the line used `=` in place of `+=`, what would the blame for $a$ read in the practice graph?

</div>

<div class="response-box"></div>
</section>

</div>

### The network rebuilt, and the loss written for the audit (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.23</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

This week, when the network looks up a token's card, does the joined row hold a copy of the card or the real card `Value`? What would go wrong the other way? Does a forecast still leave every parameter's number unchanged?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.24</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Run the rewritten loss on the featured flashcard. The truth is `pizza`.

| Step | pizza | pineapple | pepperoni |
| --- | ---: | ---: | ---: |
| The scores | 1.5504 | −1.6160 | −1.1503 |
| Subtract the largest score, which is ________ | | | |
| Raise $e$ to each | | | |

Before rounding, the three numbers in the last row add up to 1.1093.

Natural logarithm of that sum: ________ The truth's entry in the middle row: ________ Subtract it: $L$ = ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.25</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The largest score is found with a plain loop and wrapped as a constant leaf. What is subtracting it for? Is its blame ever read?

</div>

<div class="response-box"></div>
</section>

</div>

### One backward through the whole machine (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.26</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

While `backward` runs, does it compute any forward number again? Where do the numbers it multiplies come from?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.27</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the score blames for the featured flashcard.

| | pizza | pineapple | pepperoni |
| --- | ---: | ---: | ---: |
| Forecast | 0.9015 | 0.0380 | 0.0605 |
| One-hot row for the truth | | | |
| Score blame: forecast minus one-hot | | | |

Which chapter handed you this result as a formula? ________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.28</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Hidden units 0 and 1 collected blame of $0.0321$ and $0.1271$ at their gated values. What blame reaches their weighted sums, on the other side of the gate? Why?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.29</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Pineapple's card sits at two positions of the joined row, so each of its slots receives two envelopes. Slot 1 receives $-0.0014$ and $-0.0430$.

Total for slot 1: ________ The character of `backward` that adds them: ________

Pepperoni's card ends at exactly $[0, 0]$. Why?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Questions 6.30 to 6.33 are the whole audit by hand, on Chapter 5's miniature model: vocabulary of 2; one-slot cards $[2]$ and $[-1]$; context length 2; one rectified hidden unit, weights $[0.5, 1]$, bias $0$; output units $[1]$ and $[-1]$, biases $0$. You traced its forward pass in Chapter 5: joined row $[-1, 2]$, hidden $z = 1.5$, gated $1.5$, forecast $[0.9526, 0.0474]$. The history shows token 1 next.

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.30</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The score blames, straight from forecast minus one-hot.

[ ________ , ________ ]

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.31</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The blame on the gated hidden value, and what the gate does with it at $z = 1.5$.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.32</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Both hidden-weight blames and the hidden-bias blame.

Weight on slot 0: ________ Weight on slot 1: ________ Bias: ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.33</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Both card blames for the context $[1, 0]$.

Card 0: ________ Card 1: ________

Now suppose the context had been $[1, 1]$, so card 1 sits at both positions. Run the forward pass again before you answer: what is $z$ now, and what total blame reaches card 1?

</div>

<div class="response-box"></div>
</section>

</div>

### The nudge returns, and the training run (Day 2)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.34</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

One training step audits a single receipt. What number does that receipt hold, and how many flashcards went into it?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.35</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Write what each stage of one training step does.

| Order | Stage | What it does |
| --- | --- | --- |
| 1 | Reset | |
| 2 | Forecast and Grade | |
| 3 | Measure | |
| 4 | Nudge | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.36</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A parameter holds $0.38$ and the audit assigns it blame $-0.0597$. Where does one stride of length $0.5$ move it, in which direction, and why is the sign right?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.37</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

You forget the Reset. Monday's step audits a fresh graph and pineapple's slot 0 reads $-0.0597$; Tuesday's step builds another fresh graph and audits it. What does the mailbox read before Tuesday's nudge, and what slope does that nudge actually stride down?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.38</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Chapter 4's `train` took a seed. This chapter's takes none. What exactly removed the randomness?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.39</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Read the trace: at step 10 the training loss is $0.3301$. Has the network beaten the table? What happens one step later?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.40</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

After 120 steps the training loss is $0.3181$, and the data's own floor is about $0.3174$. Should training keep pushing toward zero? Say what the floor belongs to.

</div>

<div class="response-box"></div>
</section>

</div>

### The oracle and the starting dials (Day 2)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.41</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

In the three-starts experiment, what is the one thing that differs between the runs? Name two things that are kept the same.

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.42</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Ten full-batch steps from the fresh start, then every number rounded to two decimals. What do you get? The largest gap to any frozen number is $0.004952$. Why did it have to come out below $0.005$?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.43</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the table from the lesson's results after 300 steps.

| Starting dials | What the four hidden neurons ended as | The reason, in terms of blame |
| --- | --- | --- |
| Random | | |
| Every card slot and weight $0.5$ | | |
| Every dial $0$ | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.44</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Random starting dials are necessary. Are they enough? Use the eight random draws on the alternating kitchen in your answer.

</div>

<div class="response-box"></div>
</section>

</div>

### The drumbeat (Day 2)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.45</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

To retrain the network on the drumbeat, what was changed inside the engine? What was the only thing that changed?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.46</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The drumbeat is `0, 1, 2, 0, 1, 2, ...` Fill in what follows each three-token context.

| Context | Next token |
| --- | --- |
| `0, 1, 2` | |
| `1, 2, 0` | |
| `2, 0, 1` | |

Why is this history's floor zero, when the pizzeria's is about $0.3174$?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.47</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

After 50 drumbeat steps, the pizzeria's training loss reads $3.7264$. It was $0.3957$ before. No pizzeria flashcard was graded in between. Name what happened, and explain how.

</div>

<div class="response-box"></div>
</section>

</div>

### What is read, what is written (Day 2)

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.48</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Which method is the only one allowed to change a `number`, and on which kind of `Value`? Which two methods write a `gradient`?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.49</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Write **persists** or **discarded** for what happens to each thing when a training step ends.

| Thing | When the step ends |
| --- | --- |
| The 49 parameter `Value`s | |
| The score, exponential, and sum receipts | |
| The loss receipt | |
| The constant leaves: `maxShift` and $\frac{1}{119}$ | |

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
  <p class="callout__text">Part 2 asks the same ideas again on graphs and a small network you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (6.50 to 6.72)</span></div>

<div class="exercise-body-text">

The values of $e^x$ and $\ln x$ at the top of this worksheet still apply.

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.50</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| Chapter 5's network could forecast and grade, but it could not measure a slope or nudge. |   |
| A receipt records how its result will affect the loss. |   |
| `backward` runs the whole calculation a second time, in reverse order. |   |
| A gradient is the new value its parameter should be set to. |   |
| Every receipt in a newly built graph starts with gradient 0. |   |
| This week look-up hands out a copy of each card, so the binder stays protected. |   |
| Subtracting the largest score before `exponential` changes the forecast. |   |
| One training step audits one receipt: the average loss over every flashcard. |   |
| Full-batch training needs a random seed before two runs will match. |   |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.51</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

A model has 300 parameters. How many pipeline runs does the wiggle experiment need to measure every slope for one flashcard? ________ How many forward passes and backward passes does the audit need for the same job? ________________ The wiggle experiment is too slow to train with. What job does it keep?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.52</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in each receipt.

| Receipt | Result | Sensitivity to $u$ | Sensitivity to $v$ |
| --- | ---: | ---: | ---: |
| $u \cdot v$ with $u = 4$, $v = -3$ | | | |
| $u - v$ with $u = 2$, $v = 7$ | | | |
| $u + v$ with $u = -1$, $v = 6$ | | | |

| Receipt | Result | Sensitivity |
| --- | ---: | ---: |
| $\max(0, z)$ at $z = -2$ | | |
| $\max(0, z)$ at $z = 5$ | | |
| $e^{x}$ at $x = -1$ | | |
| $\ln(x)$ at $x = 4$ | | |

Blame of $-2$ arrives at the receipt in the very first row. Blame reaching $u$: ________ Blame reaching $v$: ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.53</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

A new graph: $d = a + b$ and $L = d \cdot a$, with $a = 3$, $b = -1$.

$d$ = ________ $L$ = ________

| Path from $a$ to $L$ | Sensitivities along the path, multiplied | Blame delivered |
| --- | --- | ---: |
| through $d$ | | |
| direct | | |
| **total blame for $a$** | | |

Blame for $b$: ________ The rule used along each path: ________________ The rule used where two paths meet: ________________

Now check the blame for $b$ with a wiggle. Raise $b$ from −1 to −0.99 and keep $a = 3$.

$d$ = ________ $L$ = ________ $L$ moved by ________ for a wiggle of 0.01, so the rate is ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.54</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Another new graph, with a weight, an input, a bias, and a gate:

$$z = w \cdot x - b \qquad h = \max(0, z) \qquad q = h \cdot h \qquad L = q + h$$

with $w = 3$, $x = 2$, $b = 4$. Fill in the trace table.

| Receipt | How it was made | Forward number | Accumulated blame |
| --- | --- | ---: | ---: |
| $L$ | $q + h$ | | |
| $q$ | $h \cdot h$ | | |
| $h$ | $\max(0, z)$ | | |
| $z$ | product $-\, b$ | | |
| product | $w \cdot x$ | | |
| $b$ | leaf | 4 | |
| $w$ | leaf | 3 | |
| $x$ | leaf | 2 | |

How many of the eight rows are leaves? ________ How many receipts did the forward pass write? ________ How many deliveries of blame does $h$ receive, and from which receipts?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.55</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Keep $w = 3$ and $x = 2$ in the graph of 6.54, and change the bias to $b = 9$.

$z$ = ________ $h$ = ________ $L$ = ________ Blame for $w$: ________ Blame for $x$: ________ Blame for $b$: ________

Explain the three blames in one sentence.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.56</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

For the graph of 6.54, write **valid** or **not valid** beside each list as a topological order.

- `[w, x, product, b, z, h, q, L]` ________________
- `[b, x, w, product, z, h, q, L]` ________________
- `[w, x, b, z, product, h, q, L]` ________________
- `[w, x, product, b, z, q, h, L]` ________________

$h$ is an ingredient of two receipts, and of one of them twice. How many times does $h$ appear in a valid list? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.57</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate audits the graph of 6.54 (with $b = 4$), but their loop uses `=` where it should use `+=`. What does the blame for $h$ read? ________ What does the blame for $w$ read? ________ Say what was lost.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.58</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

A correct audit, with `+=`, is run on the graph of 6.54 (with $b = 4$). Then it is run a second time on the same graph, with no zeroing in between. After the second audit:

Blame for $q$: ________ Blame for $h$: ________ Is the blame for $w$ exactly double its first value? ________

State the rule this breaks.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.59</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

A network gives three tokens the scores $[2, 0, 1]$. The truth is token 2, the last one. Run the rewritten loss.

| Step | Token 0 | Token 1 | Token 2 |
| --- | ---: | ---: | ---: |
| The scores | 2 | 0 | 1 |
| Subtract the largest score | | | |
| Raise $e$ to each | | | |

Sum of the last row: ________ Natural logarithm of the sum: ________ Subtract the truth's entry in the middle row: $L$ = ________

The forecast for those scores is $[0.6652, 0.0900, 0.2447]$. After `backward`, the blame on each score is: [ ________ , ________ , ________ ]

Questions 6.60 to 6.65 use one miniature network. Vocabulary of 2. One-slot cards: card 0 is $[4]$ and card 1 is $[-3]$. Context length 2. One rectified hidden unit with weights $[0.5, -0.25]$ and bias $0$. Two output units with weights $[1.5]$ and $[-0.5]$, both with bias $0$. The context is the tokens $[0, 0]$, and the history shows token 1 next.

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.60</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Run the forward pass.

Joined row: [ ________ , ________ ] Hidden sum $z$ = ________ Gated value = ________ Scores: [ ________ , ________ ]

The forecast for those scores is $[0.8808, 0.1192]$.

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">6.61</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Write the two score blames. Then find the blame on the gated hidden value, and say what the gate does with it.

Score blames: [ ________ , ________ ] Blame on the gated hidden value: ________

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.62</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Find the blame for each hidden weight and for the hidden bias.

Weight on slot 0: ________ Weight on slot 1: ________ Bias: ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.63</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Card 0 sits at both context positions. Fill in its two envelopes and its total.

| | Envelope from position 0 | Envelope from position 1 | Total in the mailbox |
| --- | ---: | ---: | ---: |
| Card 0 | | | |

What does card 1's blame read, and why?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.64</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Card 0 holds 4. Use your total from 6.63 and a stride of 0.5.

After one nudge card 0 holds: ________ Did it rise or fall? ________ Why does that direction lower the loss?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Now suppose the Reset is skipped, and the same flashcard is audited on a second fresh graph before any nudge. Card 0's mailbox reads: ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.65</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Change only the hidden weights, to $[-0.5, 0.25]$. Now the hidden sum is $z = -1$ and the forecast is $[0.5, 0.5]$. Which parameters still receive blame that is not zero? Give their blames, and explain why every other parameter reads exactly 0.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.66</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Put the four stages of one training step in order: Nudge, Measure, Reset, Forecast and Grade.

1. ________________ 2. ________________ 3. ________________ 4. ________________

Which stage is the only one that changes a parameter's `number`? ________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.67</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

Three lines from the lesson's training run: step 0 at $0.3957$, step 30 at $0.3210$, step 120 at $0.3181$. Chapter 4's table scored $0.3300$ on the same history, and the data's own floor is about $0.3174$. By step 30, has the network passed the table? ________ A classmate says the network is still undertrained at step 120, because its loss is not 0. Correct them.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.68</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate starts every card slot, every weight, and every bias at the same number, 0.2. After training, how many different hidden neurons does the network hold? Explain using blame.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

A second classmate starts every dial at 0. Which dials are the only ones that ever receive blame? ________________ Does a random start guarantee the lowest loss? ________ What do later chapters do about that?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.69</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Chapter 5's weights were printed after rounding to two decimals. Suppose your ten-step rerun had landed $0.02$ away from one of them. Would that count as reproducing them? Explain, using the largest gap that rounding alone can cause.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.70</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

A history repeats `0, 0, 1, 0, 0, 1, ...` without end.

| Context, three tokens back | Next token |
| --- | --- |
| `0, 0, 1` | |
| `0, 1, 0` | |
| `1, 0, 0` | |

For a machine that reads three tokens back, is this history free of mixtures? ________ What is its floor? ________

For a table that reads only one token back, what can follow `0`? ________________ Is that table's floor zero? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">6.71</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A trained network is retrained on a new history. Afterwards its loss on the old history is far worse than before, although no flashcard from the old history was graded during the retraining. Name what happened, and explain it using the word *shared*.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">6.72</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Write **yes** or **no** in every cell.

| Thing | Does `backward` write it? | Does it survive to the next training step? |
| --- | --- | --- |
| A parameter's `number` | | |
| A parameter's `gradient` | | |
| A score receipt's `number` | | |
| A score receipt's `gradient` | | |

</div>
</section>

</div>

<footer class="worksheet-footer">
  6 Worksheet - Following the Error Backward
</footer>
