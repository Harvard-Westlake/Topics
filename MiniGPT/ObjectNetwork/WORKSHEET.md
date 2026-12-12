<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 5</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">5-object-network</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 5 - From Exact Symbols to Features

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
<div class="exercise-starter-code__head"><span>Reference (5.1 to 5.54)</span></div>

<div class="exercise-body-text">

Values you will need, so no calculator is required. Hand arithmetic on rounded numbers can differ from the lesson in the last digit. That is rounding, not a mistake.

| $x$ | 0 | −1 | −2 | −3 | −4 | −2.7007 | −3.1663 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| $e^x$ | 1.0000 | 0.3679 | 0.1353 | 0.0498 | 0.0183 | 0.0672 | 0.0422 |

| $p$ | 0.0351 | 0.0474 | 0.0900 | 0.2447 | 0.2595 | 0.3333 | 0.6652 | 0.7054 | 0.9015 | 0.9526 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| $-\ln p$ | 3.3496 | 3.0491 | 2.4079 | 1.4077 | 1.3490 | 1.0986 | 0.4077 | 0.3490 | 0.1037 | 0.0486 |

One square root: $\sqrt{0.205} = 0.4528$.

**The practice network**, used on Day 1. Two inputs, `inputLeft` and `inputRight`, have their values set from outside.

| Hidden unit | Kind | Bias | Weight from `inputLeft` | Weight from `inputRight` |
| --- | --- | ---: | ---: | ---: |
| `hiddenTop` | ReLU | 1 | 1 | −2 |
| `hiddenBottom` | ReLU | −1 | 3 | 1 |

| Output unit | Kind | Bias | Weight from `hiddenTop` | Weight from `hiddenBottom` |
| --- | --- | ---: | ---: | ---: |
| `outputFirst` | linear | 0 | 2 | −1 |
| `outputSecond` | linear | 2 | 1 | 1 |

**The provided model**, used on Day 2. Its tokens are 0 = `pizza`, 1 = `pineapple`, 2 = `pepperoni`, and a forecast reads the three most recent tokens. Its 49 numbers:

| `statCards` | slot 0 | slot 1 |
| --- | ---: | ---: |
| card 0: `pizza` | −1.12 | 0.47 |
| card 1: `pineapple` | 0.38 | −0.01 |
| card 2: `pepperoni` | −0.07 | −0.06 |

| `hiddenWeights` | slot 0 | slot 1 | slot 2 | slot 3 | slot 4 | slot 5 | `hiddenBiases` |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| hidden unit 0 | 0.67 | 0.25 | 0.62 | 0.15 | 0.24 | 0.11 | 0.10 |
| hidden unit 1 | −1.11 | 0.65 | 0.42 | 0.17 | −1.13 | −0.91 | 0.09 |
| hidden unit 2 | −0.48 | −0.33 | 0.01 | 0.06 | 0.39 | −0.44 | 0.31 |
| hidden unit 3 | 0.26 | 0.17 | −0.63 | 1.15 | 0.41 | 0.66 | 0.38 |

| `outputWeights` | from hidden 0 | from hidden 1 | from hidden 2 | from hidden 3 | `outputBiases` |
| --- | ---: | ---: | ---: | ---: | ---: |
| scores `pizza` | −0.37 | −0.71 | −0.04 | 0.53 | 0.57 |
| scores `pineapple` | 0.38 | 0.58 | −0.31 | −0.84 | 0.05 |
| scores `pepperoni` | −0.31 | 0.58 | −0.61 | −0.18 | −0.63 |

</div>
</div>

### The setup: the loop and the order history

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- The network's 49 numbers were: **trained by you this week** / **trained ahead of time, then frozen**.
- A forecast now reads: **one token** / **the three most recent tokens**.
- Running a forecast: **changes the model a little** / **leaves the model exactly as it was**.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.2</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Chapter 4's loop has four beats. Beside each one, write what happens to it this week: *rebuilt*, *reused unchanged*, or *switched off*.

| Beat of the loop | This week |
| --- | --- |
| 1. Forecast | |
| 2. Grade | |
| 3. Measure the slope | |
| 4. Nudge | |

Chapter 4 measured the slope with a shortcut: `p` minus one-hot. Why can that shortcut not measure the slope for this machine?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.3</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The training history has 122 tokens. Flashcards it gave Chapter 4's table: ________ Flashcards it gives this network: ________ Why does the same history hold fewer flashcards now?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

</div>

### One unit: weigh and add

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.4</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

A unit works with three kinds of numbers: the values arriving on its wires, the weights on those wires, and its bias. Which of the three arrive from outside each time the unit runs? Which belong to the machine and stay fixed all week?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.5</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The lesson's example unit has two wires and a bias of −1. Fill in the table.

| | Value arriving | Weight on the wire | Product |
| --- | ---: | ---: | ---: |
| first wire | 1 | 3 | |
| second wire | 2 | 1 | |
| the unit's own bias | | | |
| **weighted sum** $z$ | | | |

In the formula $z = b + \sum_i w_i x_i$, which number in this table is $b$? ________ Which two numbers are the $w_i$? ________________

</div>
</section>

</div>

### The linear trap and the gate

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.6</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

In the linear trap, what stands between the first unit's weighted sum and the second unit's weighted sum? ________________ After the substitution, how many weighted sums is the two-unit stack really? ________ Name the one thing a machine like that can never do.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.7</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Apply the gate $a = \max(0, z)$ to each weighted sum.

| $z$ | −2 | 4 | −0.5 | 0 | 3 |
| --- | ---: | ---: | ---: | ---: | ---: |
| $a$ | | | | | |

A unit whose weighted sum came out negative is called ________________. Units in the middle of the machine wear the gate. Which units stay linear, and why must their numbers be free to go negative?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.8</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A unit has bias $2$ and two wires: weight $0.5$ from a source holding $4$, and weight $-1$ from a source holding $3$. Compute its weighted sum, and its output if it is a rectified unit.

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.9</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Same unit, but the second source now holds $6$. Weighted sum, gated output, and what does this unit now contribute to every unit downstream of it?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.10</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Without a bias, what would every unit in a network output when all of its inputs are zero, and what does the bias let a rectified unit do about *when* it wakes up?

</div>

<div class="response-box"></div>
</section>

</div>

### The practice network, by hand and as objects

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.11</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

In the practice network, which two units have their values set from outside? ________________________ Which two hold scratch work that nothing outside the machine ever reads? ________________________ Which two give the machine's answer? ________________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.12</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Trace the practice network with inputs 1 and 2.

| Unit | Bias | Product on its first wire | Product on its second wire | Weighted sum $z$ | Value it passes on |
| --- | ---: | ---: | ---: | ---: | ---: |
| `hiddenTop` (ReLU) | 1 | | | | |
| `hiddenBottom` (ReLU) | −1 | | | | |
| `outputFirst` (linear) | 0 | | | | |
| `outputSecond` (linear) | 2 | | | | |

One hidden unit was silenced. What did its wires carry into the two outputs? ________ In what order must the three rows of units be computed?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.13</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Re-trace the practice network with inputs $[2, 1]$: hidden sums, gated values, both outputs.

| | `hiddenTop` | `hiddenBottom` | `outputFirst` | `outputSecond` |
| --- | ---: | ---: | ---: | ---: |
| Weighted sum | | | | |
| Value it passes on | | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.14</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

In the practice trace, which method call is the moment `hiddenTop`'s stored value actually changes: `weighAndAddInputs` or `recomputeValue`? What does the other one touch?

</div>

<div class="response-box"></div>
</section>

</div>

### A layer is one loop

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.15</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Look at `hiddenTop` and `hiddenBottom`. What do the two units share, and what does each one own?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.16</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write the practice network's hidden layer as a weight table.

| `layerWeights` | slot 0: from `inputLeft` | slot 1: from `inputRight` | `layerBiases` |
| --- | ---: | ---: | ---: |
| row 0: `hiddenTop` | | | |
| row 1: `hiddenBottom` | | | |

`weighAndAdd` on the input row `[1, 2]` returns [ ________ , ________ ]. `rectify` turns that into [ ________ , ________ ].

The inner loop multiplies matching slots and totals them. Chapter 3 called that calculation the ________________.

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.17</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

How many multiplications does `weighAndAdd` perform for a layer of 4 units reading 6 slots? Where does each product's weight live in the weight table?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.18</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A row of `Neuron` objects and one `weighAndAdd` call produce identical numbers. What is actually different between the two forms, and what is identical?

</div>

<div class="response-box"></div>
</section>

</div>

### The collapse proof

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.19</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

For the collapse proof, what one thing is removed from the practice network? ________________ Is any weight or bias changed? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.20</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

With the gate removed, the hidden sums are $z_{\text{top}} = 1 + x_0 - 2x_1$ and $z_{\text{bottom}} = -1 + 3x_0 + x_1$. Finish the collapse of `outputFirst`, which is $0 + 2 \cdot z_{\text{top}} - 1 \cdot z_{\text{bottom}}$.

`outputFirst` = ________ + ( ________ ) · x0 + ( ________ ) · x1

Check it with inputs 1 and 2. The collapsed formula gives ________ . The real network, with its gate, gave ________ . Which unit's gate made the difference, and what did the gate do to that unit's weighted sum?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.21</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Collapse `outputSecond` of the gateless practice network into a single weighted sum of $x_0$ and $x_1$, showing the algebra. What does the result prove about depth without gates?

</div>

<div class="response-box"></div>
</section>

</div>

### Steps 1 and 2: look up and join

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.22</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Chapter 3's four-feature cards had slots a person named and numbers a person typed in. Who filled in the numbers on these cards? ________________________ Does slot 0 have a name? ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.23</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Count the model's numbers.

| Array | Rows × slots | How many numbers |
| --- | --- | ---: |
| `statCards` | 3 × 2 | |
| `hiddenWeights` | 4 × 6 | |
| `hiddenBiases` | 4 | |
| `outputWeights` | 3 × 4 | |
| `outputBiases` | 3 | |
| **total** | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.24</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The context is `pineapple pizza pineapple`, tokens `[1, 0, 1]`. Write the card each token fetches from the binder.

| Context position | Token | Card fetched |
| --- | ---: | --- |
| three back (oldest) | 1 | |
| two back | 0 | |
| one back (most recent) | 1 | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.25</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Why is look-up not multiplication? Say what multiplying by the token number would force onto pepperoni's card (token 2) and onto pizza's card (token 0).

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.26</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Join your three cards from 5.24 into one row.

| slot 0 | slot 1 | slot 2 | slot 3 | slot 4 | slot 5 |
| ---: | ---: | ---: | ---: | ---: | ---: |
| | | | | | |

Slot 4 of the joined row holds slot ________ of the token ________ back. If the three cards were shuffled before joining, what would go wrong in the hidden layer?

</div>

<div class="response-box"></div>
</section>

</div>

### Steps 3 and 4: weigh and add, then the gate

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.27</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Step 3 runs a method you wrote on Day 1. Which one? ________________ Does Step 3 change any number in `hiddenWeights` or `hiddenBiases`? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.28</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Hidden unit 3 weighs the joined row. Fill in the six products, then finish the sum.

| Slot | 0 | 1 | 2 | 3 | 4 | 5 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Joined row | 0.38 | −0.01 | −1.12 | 0.47 | 0.38 | −0.01 |
| Unit 3's weights | 0.26 | 0.17 | −0.63 | 1.15 | 0.41 | 0.66 |
| Product | | | | | | |

Sum of the six products: ________ Add unit 3's bias, 0.38: $z$ = ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.29</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Apply the gate to the hidden sums of two contexts.

| Context | Hidden sums | After the gate | Units awake |
| --- | --- | --- | --- |
| `[1, 0, 1]` | −0.1817, −1.1491, 0.3005, 1.8724 | | |
| `[0, 1, 0]` | −0.5159, 2.6345, 0.0521, −0.2312 | | |

Both rows came out of the same 49 numbers. What is different about the arithmetic the two contexts go through, and why can a single weighted sum not do that?

</div>

<div class="response-box"></div>
</section>

</div>

### Steps 5, 6 and 7: scores, forecast, grade

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.30</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The grade needs one thing the forecast never used. What is it, and where does it come from? After the grade is computed this week, what happens to the 49 numbers?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.31</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Pizza's output unit has bias 0.57. It reads the gated hidden row.

| Hidden unit | 0 | 1 | 2 | 3 |
| --- | ---: | ---: | ---: | ---: |
| Gated value | 0 | 0 | 0.3005 | 1.8724 |
| Pizza's weight | −0.37 | −0.71 | −0.04 | 0.53 |
| Product | | | | |

Score for `pizza` = 0.57 + the four products = ________

Chapter 4 had a name for unrestricted scores like this one: ________________. In Chapter 4 they were fetched from a stored row. Where do they come from here?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.32</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Run softmax on the three scores. Round the last row to three decimals. (Your second subtraction may come out as −3.1664. The lesson's −3.1663 used unrounded scores. Use the table's value for −3.1663.)

| Step | `pizza` | `pineapple` | `pepperoni` |
| --- | ---: | ---: | ---: |
| The scores | 1.5504 | −1.6160 | −1.1503 |
| Subtract the largest score | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.33</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The history shows `pizza` after `pineapple pizza pineapple`. Loss = $-\ln$( ________ ) = ________ . The lesson's second graded line charges 1.1377 to a forecast that gave the true token a probability of 0.3206. Which of the two forecasts was charged more, and why is that fair?

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

Questions 5.34 to 5.37 are the whole pipeline by hand, on a miniature model. Vocabulary of 2; the binder holds one-slot cards: card 0 = $[2]$, card 1 = $[-1]$. Context length 2. One hidden unit: weights $[0.5, 1]$, bias $0$, rectified. Two output units: weights $[1]$ and $[-1]$, biases $[0, 0]$.

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.34</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Look up and join for context $[1, 0]$.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.35</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Hidden weighted sum, and the gated value.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.36</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The unrestricted scores, and the forecast (softmax of two entries: subtract the max, exponentiate, normalize).

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.37</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The history shows token 1 next. What loss is charged? And what would the charge have been had the history shown token 0?

</div>

<div class="response-box"></div>
</section>

</div>

### What is read, what is written

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.38</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

For one forecast, write the fate of each array: *read only*, or *created, used, thrown away*.

| Array | Its fate during one forecast |
| --- | --- |
| `statCards` | |
| `hiddenWeights` and `hiddenBiases` | |
| `outputWeights` and `outputBiases` | |
| the fetched cards | |
| the joined row | |
| the hidden sums and the gated row | |
| the scores and the forecast | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.39</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Chapter 4's training step accumulated into a bucket, overwrote the logits, and reset the bucket. How many of those three happen in this chapter? ________ Name the only two methods in this chapter's code that overwrite anything, and say what they overwrite.

</div>

<div class="response-box"></div>
</section>

</div>

### Punchline one and shared dials

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.40</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Did anyone tell the network that the two toppings behave alike? ________ Then what moved the two topping cards close together?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.41</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Compute the pineapple–pepperoni card distance from the binder yourself and confirm $0.4528$.

| Slot | `pineapple` | `pepperoni` | Difference | Difference squared |
| --- | ---: | ---: | ---: | ---: |
| 0 | 0.38 | −0.07 | | |
| 1 | −0.01 | −0.06 | | |

Total of the two squares: ________ Square root of the total: ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.42</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

During offline training, a flashcard with context $[1, 0, 1]$ arrived. Which of the five arrays received adjustments from it, and which of those does a *pepperoni-ending* forecast later flow through? What is the Chapter 4 contrast?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.43</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The Shared Cards animation nudges a table and a network once, on the same flashcard. Does its network start from this chapter's frozen weights? ________ Fill in what the lesson's table reports.

| | Chapter 4's table | This network |
| --- | --- | --- |
| Numbers that moved | ________ of 9 | ________ of 49 |
| Contexts whose forecast changed | ________ of 6 | ________ of 6 |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.44</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Of the network's changed forecasts, four got better and two got worse. Explain how one flashcard can make a forecast worse for a context it never mentioned. Could that happen in Chapter 4's table?

</div>

<div class="response-box"></div>
</section>

</div>

### Punchline two: the mixture

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.45</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Does this network store a row for `pizza`, or a count of anything? ________ Then what does its after-pizza forecast come out of?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.46</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Chapter 4's counts say `pizza` never follows `pizza`: 0.000. The network says 0.0366. Why can the network never say exactly 0?

</div>

<div class="response-box"></div>
</section>

</div>

### Punchline three: the parameter argument

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.47</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Which numbers count as parameters: only the five frozen arrays, or also the scratch rows a forecast creates (the joined row, the hidden sums, the scores)? Give the test that decides.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.48</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the formula for this chapter's network: $V = 3$, $D = 2$, $C = 3$, $H = 4$.

| Part of the machine | Formula | With the numbers | Count |
| --- | --- | --- | ---: |
| the binder | $V \cdot D$ | | |
| the hidden layer | $C \cdot D \cdot H + H$ | | |
| the output layer | $H \cdot V + V$ | | |
| **total** $P$ | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.49</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Count the parameters for $V = 1000$, $D = 16$, $C = 3$, $H = 64$, and compare against a $1000 \times 1000$ table.

</div>

<div class="response-box"></div>
</section>

</div>

### The gap this chapter cannot close

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.50</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The network on the leaderboard is frozen. Which two beats of Chapter 4's loop would it take to close its gap? ________________________ and ________________ Does this chapter have either one? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.51</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Fill in the leaderboard's training losses.

| Machine | Training loss |
| --- | ---: |
| uniform guessing, $\ln 3$ | |
| this network, frozen | |
| Chapter 4's trained table | |
| the data's own floor | about |

How far above the table does the frozen network sit? ________ What two things about its offline training left it there?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.52</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

On the order history, reading three tokens instead of one bought nothing. Why? In the alternating kitchen it pays. Why?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.53</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The wiggle experiment needs 2 evaluations for each parameter. Evaluations for one flashcard on this 49-number network: ________ On the final course model, with about 42,000 parameters: ________ What has to replace the wiggle?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.54</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate looks at the leaderboard and concludes "networks are worse than tables." Give the two-part correction.

</div>

<div class="response-box"></div>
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
  <p class="callout__text">Part 2 asks the same ideas again on two small machines you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (5.55 to 5.78)</span></div>

<div class="exercise-body-text">

This part uses two small machines you have not seen. Every number in them was picked by hand to keep the arithmetic short: nothing here was trained. Treat every number as frozen, exactly like the lesson's.

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.55</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| A frozen network changes a little every time it makes a forecast. |   |
| This week, once the loss is computed, it is used to nudge the weights. |   |
| A history of 20 tokens holds 17 flashcards for a network that reads three tokens. |   |
| The slots of a learned stat card have names, like Chapter 3's `sweet` and `savory`. |   |
| The loss is charged by the same rule as in Chapter 4: $-\ln$ of the probability given to the true next token. |   |
| In the lesson, a person placed the two topping cards close together on purpose. |   |

</div>
</section>

</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (5.56 to 5.62)</span></div>

<div class="exercise-body-text">

**Machine A** has two inputs, `inputLeft` and `inputRight`, two hidden units that wear the gate, and one linear output. Questions 5.56 to 5.62 use it.

| Hidden unit | Kind | Bias | Weight from `inputLeft` | Weight from `inputRight` |
| --- | --- | ---: | ---: | ---: |
| `hiddenTop` | ReLU | −1 | 2 | 1 |
| `hiddenBottom` | ReLU | 2 | −1 | −1 |

| Output unit | Kind | Bias | Weight from `hiddenTop` | Weight from `hiddenBottom` |
| --- | --- | ---: | ---: | ---: |
| `output` | linear | 1 | 2 | −3 |

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.56</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Trace Machine A with inputs 3 and 1.

| Unit | Bias | Product on its first wire | Product on its second wire | Weighted sum $z$ | Value it passes on |
| --- | ---: | ---: | ---: | ---: | ---: |
| `hiddenTop` (ReLU) | −1 | | | | |
| `hiddenBottom` (ReLU) | 2 | | | | |
| `output` (linear) | 1 | | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.57</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

One hidden unit was silenced in 5.56. Which one? ________________ What did it add to `output`? ________ Now change the inputs to −1 and 1 and trace again.

| | `hiddenTop` | `hiddenBottom` | `output` |
| --- | ---: | ---: | ---: |
| Weighted sum | | | |
| Value it passes on | | | |

Which hidden unit is awake now? ________________ What do the two traces show together that a machine with no gates could not do?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.58</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

In 5.57, `output` passed on a negative number. What would it have passed on if it wore the gate too? ________ Why do the output units of this course's networks stay linear?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">5.59</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Both inputs of Machine A are set to 0. Weighted sum of `hiddenTop`: ________ Weighted sum of `hiddenBottom`: ________ One unit is awake with no input at all. Which of its numbers decides that?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.60</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write Machine A's hidden layer as the two arrays `weighAndAdd` needs.

| `layerWeights` | slot 0 | slot 1 | `layerBiases` |
| --- | ---: | ---: | ---: |
| row 0 | | | |
| row 1 | | | |

How many multiplications does `weighAndAdd` do for this layer? ________ For a layer of 5 units reading 8 slots? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.61</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

One classmate builds Machine A out of `Neuron` and `Connection` objects. Another uses `weighAndAdd` and `rectify` on arrays. For inputs 3 and 1, whose `output` is larger? Explain. Then name the `Neuron` method that overwrites a stored value, the one that only reads, and the order the neurons must be recomputed in.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.62</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Remove the gates from Machine A. Collapse `output` into a single weighted sum of $x_0$ and $x_1$, showing the algebra.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

`output` = ________ + ( ________ ) · x0 + ( ________ ) · x1

Check it with inputs −1 and 1. The collapsed formula gives ________ . Machine A with its gates gave ________ in 5.57. Explain the difference. What does the algebra say about a stack of ten layers with no gates?

</div>

<div class="response-box"></div>
</section>

</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (5.63 to 5.78)</span></div>

<div class="exercise-body-text">

**Machine B** is a tiny forecaster for a taco truck's order history. Its tokens are 0 = `taco`, 1 = `salsa`, 2 = `guac`. A forecast reads the two most recent tokens, oldest first. Questions 5.63 to 5.78 use it.

| `statCards` | slot 0 | slot 1 |
| --- | ---: | ---: |
| card 0: `taco` | 3 | −2 |
| card 1: `salsa` | −1 | 1 |
| card 2: `guac` | −1 | 2 |

| `hiddenWeights` | slot 0 | slot 1 | slot 2 | slot 3 | `hiddenBiases` |
| --- | ---: | ---: | ---: | ---: | ---: |
| hidden unit 0 | −2 | 1 | 1 | 1 | −2 |
| hidden unit 1 | 2 | 1 | −1 | −1 | −1 |

| `outputWeights` | from hidden unit 0 | from hidden unit 1 | `outputBiases` |
| --- | ---: | ---: | ---: |
| scores `taco` | −1 | 2 | 1 |
| scores `salsa` | 1 | −1 | −1 |
| scores `guac` | 1 | 1 | 0 |

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.63</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The context is `salsa taco`, tokens `[1, 0]`. Write the two fetched cards, then the joined row.

Card for token 1: [ ________ , ________ ] Card for token 0: [ ________ , ________ ]

| slot 0 | slot 1 | slot 2 | slot 3 |
| ---: | ---: | ---: | ---: |
| | | | |

Which slot of the joined row holds slot 0 of the most recent token? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.64</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate skips the binder and computes each card as the token number times `salsa`'s card. What card would that force onto `guac`? [ ________ , ________ ] Onto `taco`? [ ________ , ________ ] What does the token number really do in look-up?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.65</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Run the hidden layer on your joined row from 5.63.

| | slot 0 | slot 1 | slot 2 | slot 3 |
| --- | ---: | ---: | ---: | ---: |
| Joined row | | | | |
| Unit 0: weight times joined value | | | | |
| Unit 1: weight times joined value | | | | |

Unit 0: sum of products ________ plus its bias gives $z$ = ________ and after the gate ________

Unit 1: sum of products ________ plus its bias gives $z$ = ________ and after the gate ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.66</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Compute the three scores from the gated row, then run softmax on them.

| Output unit | Bias | Weight times gated value, hidden unit 0 | Weight times gated value, hidden unit 1 | Score |
| --- | ---: | ---: | ---: | ---: |
| scores `taco` | 1 | | | |
| scores `salsa` | −1 | | | |
| scores `guac` | 0 | | | |

| Step | `taco` | `salsa` | `guac` |
| --- | ---: | ---: | ---: |
| The scores | | | |
| Subtract the largest score | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

The standard name for the scores in the first row: ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.67</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

The history shows `guac` after `salsa taco`. What loss is charged? ________ What would the charge have been had the history shown `taco`? ________ After the loss is computed, which of Machine B's numbers change?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.68</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Now the context is `taco salsa`, tokens `[0, 1]`: the same two cards in the other order.

Joined row: [ ________ , ________ , ________ , ________ ] Hidden sums: [ ________ , ________ ] After the gate: [ ________ , ________ ]

Which hidden unit is awake now? ________ Both contexts fetched the same two cards. Why did the hidden layer treat them differently?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.69</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Compute two card distances from the binder.

| Pair | Difference in slot 0 | Difference in slot 1 | Total of the two squares | Distance |
| --- | ---: | ---: | ---: | ---: |
| `salsa` and `guac` | | | | |
| `taco` and `salsa` | | | | |

Which two tokens does this binder place closest together? ________________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.70</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Swap `salsa` for `guac`: the context is now `guac taco`, tokens `[2, 0]`. Its hidden sums: [ ________ , ________ ] Compare them with the hidden sums for `salsa taco` in 5.65. Why do two tokens with nearby cards get nearly the same treatment from everything after look-up?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">5.71</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Count Machine B's parameters, using $V = 3$, $D = 2$, $C = 2$, $H = 2$.

binder ________ + hidden layer ________ + output layer ________ = ________

Now use the same formula for $V = 500$, $D = 10$, $C = 2$, $H = 20$: ________ A table with one row for each current token needs how many scores when $V = 500$? ________ About how many times smaller is the network? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.72</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

A forecast for `salsa taco` reads some of Machine B's 25 numbers and never touches the rest. How many does it read? ________ Which numbers does it never touch? ________________________ How many of the numbers it reads does a forecast for `guac taco` also read? ________

A Chapter 4 table for this vocabulary would hold 9 scores, one row for each current token. A flashcard whose current token is `salsa` reads how many of them? ________ How many of those does a forecast after `guac` read? ________

Say in one or two sentences what that difference lets a network do that a table cannot.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.73</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Training a network on one flashcard moves numbers that every forecast shares. Give one way that can help a context the flashcard never mentioned, and one way it can hurt.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.74</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

During one forecast on Machine B, which arrays are only read? Which rows are created, used, and thrown away? Which of all of those are parameters? After 100 forecasts, what is different about the binder?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.75</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Machine B's forecast in 5.66 gave `taco` a small probability. Is there any row of scores for which softmax gives a token exactly 0? ________ Why does that matter when the loss is charged?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.76</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

The lesson's leaderboard reads: uniform guessing 1.0986, the frozen network 0.3957, Chapter 4's trained table 0.3300, the data's own floor about 0.317. A classmate says: "Give the network a longer context and it will drop below 0.317 on this history." Correct them. Then say why the frozen network sits above the table, and name the two beats of the loop it would take to close that gap.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.77</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A taco truck's history alternates its sides: `salsa taco guac taco salsa taco guac taco`, and so on. Standing at `taco`, what does a table that reads one token back see come next? Can a network that reads two tokens back do better? Explain using the contexts `salsa taco` and `guac taco`.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">5.78</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Machine B has 25 parameters. The wiggle experiment needs 2 evaluations for each parameter. Evaluations for one flashcard: ________ Why does the course not train networks this way, and what has to replace the wiggle?

</div>

<div class="response-box"></div>
</section>

</div>

<footer class="worksheet-footer">
  5 Worksheet - From Exact Symbols to Features
</footer>
