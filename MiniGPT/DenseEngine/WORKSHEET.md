<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 8</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">8-dense-engine</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 8 - From Glass Box to Engine

<header class="worksheet-header">
  <div class="worksheet-header__field"><span class="worksheet-header__label">Name</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Date</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Block</span><span class="worksheet-header__line"></span></div>
</header>

## Part 1: As You Read

<div class="callout">
  <span class="callout__label">Task</span>
  <p class="callout__text">Part 1 follows the lesson. Stop at each <strong>Worksheet</strong> line in the lesson and answer those questions with the page open. Answers to Part 1 are at the bottom of the <a href="README.md">lesson</a>.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (8.1 to 8.20)</span></div>

<div class="exercise-body-text">

Numbers you will need, so no calculator is required. They come from the lesson's table of square layers:

| Layer width | 8 | 32 | 128 |
| --- | ---: | ---: | ---: |
| Weights: width × width | 64 | 1,024 | 16,384 |
| Receipts for one forward pass | 231 | 3,231 | 49,791 |
| Receipts ÷ weights | 3.6 | 3.2 | 3.0 |

The lesson's layer, used all through Part 1. Three inputs feed two neurons. Each neuron weighs and adds, passes the gate, and has its output squared. The two squares are added into the loss.

| | Weight on input 0 (holds 1) | Weight on input 1 (holds 2) | Weight on input 2 (holds 3) | Bias |
| --- | ---: | ---: | ---: | ---: |
| Neuron 0 | 0.5 | −1 | 0.5 | 0.5 |
| Neuron 1 | 1 | 0.5 | −1 | −0.5 |

</div>
</div>

### Count the Receipts

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- Before the layer computes anything, its inputs, weights, and biases: **already have receipts** / **have no receipts yet**.
- The number of receipts a layer makes is decided by: **what its numbers are** / **how many inputs and neurons it has**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.2</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Count the receipts Chapter 6's engine makes for the lesson's layer.

| What makes a receipt | How many |
| --- | ---: |
| The inputs | |
| The weights | |
| The biases | |
| Neuron 0: its multiplies, its adds, its gate, its square | |
| Neuron 1: the same four kinds | |
| The add that joins the two squares into the loss | |
| **Total** | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.3</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Now count a square layer of width 8: eight inputs feeding eight neurons.

| What makes a receipt | How many |
| --- | ---: |
| The inputs, the weights, and the biases: ________ + ________ + ________ | |
| One neuron: ________ multiplies, ________ adds, 1 gate, 1 square | |
| All eight neurons | |
| The adds that join the eight squares into the loss | |
| **Total** | |

How many of those numbers are dials, which means weights and biases? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.4</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Use the table of numbers at the top of this sheet. From width 32 to width 128 the width is multiplied by ________. The receipts go from 3,231 to 49,791, which is about 15.4 times as many. The lesson rounds that to ________ times. Which part of the layer grows that fast: the inputs, the weights, or the biases? Why?

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

The bottom row of that table settles near 3. Name the three receipts that one weight causes.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.5</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

A receipt is an object. List the four things Java has to do for every receipt, then say how much arithmetic is inside one.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

Asking Java for the memory is called an ________________.

</div>
</section>

</div>

### Same Numbers, Different Bookkeeping: the forward loop

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.6</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The layer is rewritten as a loop over arrays. Does the loop use any input, weight, or bias that the receipts did not have? What is the one thing that changed?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.7</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Store the lesson's grid of weights as one array, row after row. Fill in the six slots.

| Slot | 0 | 1 | 2 | 3 | 4 | 5 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Weight stored there | | | | | | |

Which slot holds the weight neuron 1 uses for input 0? ________ Finish the rule: slot = neuron × ________ + source.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.8</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Run the forward loop by hand. `sum` starts at the bias, and each source adds its weight times its input.

| | `sum` starts at the bias | After source 0 | After source 1 | After source 2 | `output` = max(0, sum) | Output squared |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Neuron 0 | 0.5 | | | | | |
| Neuron 1 | −0.5 | | | | | |

Loss = ________ + ________ = ________

How many objects did the loop make along the way? ________ How many receipts did Chapter 6's engine make for the same pass? ________

</div>
</section>

</div>

### Same Numbers, Different Bookkeeping: the backward loop

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.9</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Does the backward loop change any input, weight, or bias? Where does it write its results, and what shape is each of those arrays?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.10</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Blame reaches each neuron's sum through its output. The square sends each output a blame of 2 × output. Then the gate decides: an awake gate passes the blame on unchanged, and a silenced gate passes on 0.

| | `output` | Blame arriving at the output: 2 × output | Gate: awake or silenced? | `sumBlame` |
| --- | ---: | ---: | --- | ---: |
| Neuron 0 | 0.5 | | | |
| Neuron 1 | 0 | | | |

Suppose a blame of 5 had arrived at neuron 1's output instead. What would neuron 1's `sumBlame` be? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.11</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Fill in the grid of weight blame with the rule `weightBlame[neuron][source] += input[source] * sumBlame[neuron]`.

| `weightBlame` | For input 0 (holds 1) | For input 1 (holds 2) | For input 2 (holds 3) |
| --- | ---: | ---: | ---: |
| Neuron 0 | | | |
| Neuron 1 | | | |

Chapter 6 said a multiply receipt sends each ingredient "the other ingredient times the blame arriving". For the 3 in your grid, which number is the other ingredient? ________ Which number is the blame arriving? ________

Why is neuron 1's row all zeros?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.12</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Each input feeds both neurons, so it collects one envelope from each. Fill in the input blame with the rule `inputBlame[source] += weight[neuron][source] * sumBlame[neuron]`.

| | Input 0 | Input 1 | Input 2 |
| --- | ---: | ---: | ---: |
| Envelope from neuron 0 | | | |
| Envelope from neuron 1 | | | |
| `inputBlame`: the two added | | | |

Each bias collects its neuron's `sumBlame` unchanged. Blame on the two biases: ________ and ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.13</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate writes `=` where the rule in 8.12 says `+=`. The loop visits neuron 0 first, then neuron 1. What does `inputBlame` hold when the loop ends? Which envelopes were lost?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.14</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The rules in 8.10 and 8.11 read two arrays that the forward loop was handed or filled in. Name the two, and say what the layer's saved copy of them is called.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

A layer saves its inputs with the line `double[] saved = input;`. Later the caller writes `input[0] = 9`. What does `saved[0]` read now? ________ What is that called? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.15</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Other courses write this layer $y = Wx$. Say what each letter stands for in the lesson's layer.

| Symbol | What it is in the lesson's layer |
| --- | --- |
| $W$ | |
| $x$ | |
| $y$ | |

</div>
</section>

</div>

### Two Engines, Two Jobs

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.16</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

One tiny model is built on both engines for a check. Circle one in each pair.

- The two copies start from: **the same dials** / **different dials**.
- The one number allowed to differ between the engines is: **the loss** / **the time**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.17</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the two jobs.

| Engine | Its job from now on | Why it is the right tool |
| --- | --- | --- |
| Scalar (receipts) | | |
| Dense (loops) | | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">8.18</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Write the three steps of the check, in order.

| Step | What you do |
| --- | --- |
| 1 | |
| 2 | |
| 3 | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">8.19</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

You compare the two engines and find the largest difference in any blame. Write what each result tells you.

| Largest difference | What it tells you |
| --- | --- |
| exactly 0 | |
| about $10^{-12}$ | |
| about $10^{-3}$ | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.20</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

Chapter 7's head is trained again on the dense engine, from the same starting dials. A classmate expects a lower loss at step 20 "because the dense engine is better". Correct them, and say why the two runs must agree step for step.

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
  <p class="callout__text">Part 2 asks the same ideas again on a layer you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (8.21 to 8.32)</span></div>

<div class="exercise-body-text">

Every question in this part uses this new layer. Two inputs feed three neurons. Each neuron weighs and adds, passes the gate, and has its output squared. The three squares are added into the loss.

| | Weight on input 0 (holds 2) | Weight on input 1 (holds −1) | Bias |
| --- | ---: | ---: | ---: |
| Neuron 0 | 1 | 0.5 | 0.5 |
| Neuron 1 | −1 | 2 | 1 |
| Neuron 2 | 0.5 | −2 | −2 |

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.21</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| A neuron whose gate is silenced makes fewer receipts than a neuron whose gate is awake. |   |
| The loop version of a layer uses the same inputs, weights, and biases as the receipt version. |   |
| The backward loop writes new numbers into the weights. |   |
| From the same starting dials, the dense engine is expected to reach a lower loss than the scalar engine. |   |
| Once the dense engine passes its check, the scalar engine has no job left. |   |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.22</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Count the receipts Chapter 6's engine makes for this layer.

| What makes a receipt | How many |
| --- | ---: |
| The inputs, the weights, and the biases | |
| One neuron: its multiplies, its adds, its gate, its square | |
| All three neurons | |
| The adds that join the three squares into the loss | |
| **Total** | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.23</span><span class="exercise__hint">choose / explain</span></div>

<div class="exercise-body-text">

A square layer of width 4 has ________ weights and ________ biases, which is ________ dials. One forward pass through it makes ________ receipts.

A square layer of width 16 makes 847 receipts. Without counting, circle the closest count for width 64. Then explain your choice, naming the part of the layer that grows fastest.

- about 3,400
- about 13,000
- about 54,000

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">8.24</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Store this layer's grid of weights as one array, row after row.

| Slot | 0 | 1 | 2 | 3 | 4 | 5 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Weight stored there | | | | | | |

Which slot holds the weight neuron 2 uses for input 0? ________ Write the rule that finds the slot for any neuron and any source.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.25</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Run the forward loop.

| | `sum` starts at | After source 0 | After source 1 | `output` | Output squared |
| --- | ---: | ---: | ---: | ---: | ---: |
| Neuron 0 | | | | | |
| Neuron 1 | | | | | |
| Neuron 2 | | | | | |

Loss = ________ How many objects did the loop make? ________

Chapter 6's engine made one object for every receipt you counted in 8.22. What does Java have to do for each of those objects, and what is asking for the memory called?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.26</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The square sends each output a blame of 2 × output. Fill in the blame on each sum, then the grid of weight blame.

| | `output` | Blame arriving at the output | Gate: awake or silenced? | `sumBlame` |
| --- | ---: | ---: | --- | ---: |
| Neuron 0 | | | | |
| Neuron 1 | | | | |
| Neuron 2 | | | | |

| `weightBlame` | For input 0 (holds 2) | For input 1 (holds −1) |
| --- | ---: | ---: |
| Neuron 0 | | |
| Neuron 1 | | |
| Neuron 2 | | |

One cell of your grid holds 8. Which two numbers were multiplied to make it, and which of the two is "the other ingredient" of Chapter 6's multiply receipt?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">8.27</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the blame on the two inputs, then the blame on the three biases.

| | Input 0 | Input 1 |
| --- | ---: | ---: |
| Envelope from neuron 0 | | |
| Envelope from neuron 1 | | |
| Envelope from neuron 2 | | |
| `inputBlame` | | |

Blame on the biases: ________ , ________ , ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">8.28</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate's backward loop writes the input blame with `=` in place of `+=`. It visits neurons 0, 1, 2 in that order. What does their `inputBlame` hold at the end? Explain what went wrong, in the words of Chapter 6.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.29</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

To answer 8.26, the backward loop needed two arrays from the forward pass. Name them, say what each was needed for, and give the name of the layer's saved copy.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

A layer saves its inputs with the line `double[] kept = input;`. Later the caller writes `input[1] = 7`. What does `kept[1]` read now, and what is that called?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.30</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Another course writes the weigh-and-add step as $y = Wx$. For this layer, what are $W$ and $x$? What three numbers does $Wx$ hold, with no bias and no gate?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.31</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

You build this layer on both engines to check your backward loop. Write the three steps of the check.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

Three students report the largest difference they found in any blame. Judge each one.

| Largest difference | Fine, or a bug? | What explains it |
| --- | --- | --- |
| exactly 0 | | |
| $3 \times 10^{-13}$ | | |
| 0.002 | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">8.32</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

From now on, which engine is the referee and which is the trainer? Give the reason for each. Then say what about the training lets the dense run of Chapter 7's head match the scalar run's loss at every step, and name the only number allowed to change.

</div>

<div class="response-box"></div>
</section>

</div>

<footer class="worksheet-footer">
  8 Worksheet - From Glass Box to Engine
</footer>
