<div align="center">

# A Table That Learns
*<font color="#8b949e">A trainable table starts with meaningless numbers and improves itself by measuring which way each number should move and nudging it that way.</font>*

</div>

---

> The Markov model counts transitions. The attention program follows hand-written rules. Neither one changes its internal behavior by examining how wrong a prediction was. The next machine begins with random scores, measures its own surprise, and nudges those scores in a direction that makes the observed answer less surprising.

## <font color="#388bfd">Question to Carry</font>

> **How can a collection of numerical scores improve itself from examples?**

**Worksheet:** this chapter has a printable [worksheet](WORKSHEET.md). Stop at each Worksheet line below and do the questions it names.

## <font color="#388bfd">Why This Chapter Is the Hinge</font>

Look at where the numbers inside your first two machines came from:

| Machine | Where its numbers came from | What it cannot do |
|---|---|---|
| Chapter 2: the counter | Counting a training corpus | Improve beyond its counts |
| Chapter 3: the spotlight | Rules you wrote by hand | Change a rule it was given |
| Chapter 4: this table | A random start, then **corrections it measures for itself** | Nothing on this list: this is the new ability |

The loop you build this week makes a guess, scores how wrong the guess was, measures which way each number should move, and moves it a little. It is the loop that trains every model for the rest of the course, including the transformer in Chapter 10. Later chapters make the machine being trained more elaborate; **the loop itself never changes again.** This is the only week it arrives one piece at a time, on a model small enough that you can watch every one of its numbers move.

The chapter is two class periods. Each day ends with homework:

| Day | In class | Homework |
|---|---|---|
| 1 | One guess. Read one row of the table as a forecast, score how wrong the forecast was, measure which way each number should move, and move every number one small step. | [Worksheet](WORKSHEET.md) questions 4.1 to 4.27, then [Assignment](ASSIGNMENT.md) Part 1 (TODOs 1 to 4) |
| 2 | Many guesses. Turn the whole order history into practice examples, repeat that one small step hundreds of times, watch the score for wrongness fall, see what the size of the step does, and read the table the machine ends up with. | [Worksheet](WORKSHEET.md) questions 4.28 to 4.57, then [Assignment](ASSIGNMENT.md) Part 2 (TODOs 5 to 9, the experiments, and the concept questions) |

Part 2 of the [worksheet](WORKSHEET.md) (questions 4.58 to 4.78) asks every idea once more on an order history you have not seen. Do it with the lesson closed.

## <font color="#388bfd">The Order History - Read This First</font>

Everything in this chapter happens on one tiny, fixed world: the pizzeria's order history (the running record of what customers ordered, in order) already tokenized with a three-word vocabulary.

```text
token 0 = pizza      token 1 = pineapple      token 2 = pepperoni

the history reads:  pineapple pizza pineapple pizza pepperoni pizza ...
as tokens:          1, 0, 1, 0, 2, 0, ...
```

Three ground rules, like the ones Chapter 3 set for its order desk:

1. **The corpus is back.** Chapter 3 deliberately had no training data: a person supplied the slips and wrote the rules. This week training data returns: a **training history** (122 tokens) and a **validation history** (42 tokens), provided in the starter fixtures. Chapter 2's boundary rule is still law: validation data is scored, never trained on.
2. **Nothing is written by hand this week.** The table starts as small random numbers (junk) and from that moment on, only the training loop touches it. Your job is to build the loop, not the numbers.
3. **This is training, not generation.** The sampler stays off. Training reads a transition that *already happened* in the history, measures how surprised the model was, and nudges. Nothing is being predicted into existence. (After training, the finished table could be handed straight to Chapter 2's sampler, but that is a different activity, on a different day.)

Why a three-word toy? Because $3 \times 3 = 9$: the entire model is nine numbers, and every claim this page makes can be checked by eye. The archive corpus returns when the machinery is trusted.

**Worksheet:** to see if you understand the setup, do [questions 4.1 to 4.3](WORKSHEET.md).

## <font color="#388bfd">Vocabulary - Day 1 of 2</font>

Every term below is used on the first day. Each one is explained again where it first comes up.

| Term | Definition | Picture to hold |
|---|---|---|
| Parameter | A numerical value changed during training. | A number with a screwdriver resting next to it |
| Weight | A parameter that scales or combines information. | A dial the machine turns on itself |
| Logit | An unrestricted score assigned to a possible output, before softmax. | Chapter 3's raw scores, wearing their standard name |
| Prediction distribution | The probabilities assigned to all possible next tokens. | One row of the table, softmaxed into a pie chart |
| Target | The correct next token in a training example. | The back of the flashcard |
| One-hot vector | A vector with a single `1` and otherwise `0`, identifying one category. | An answer sheet with one box filled in |
| Loss | A number measuring how poor one prediction was. | The golf score for one guess |
| Cross-entropy loss | Negative logarithm of the probability assigned to the correct category. | Chapter 2's surprise penalty, charged to a single guess |
| Negative log-likelihood (NLL) | The sum of $-\ln(p_{\text{target}})$ penalties over every prediction in a text. | Cross-entropy losses, totaled over a whole history |
| Objective function | The quantity training attempts to minimize. | The number the whole machine exists to shrink |
| Derivative | A local rate of change of one quantity with respect to another. | Wiggle this number, watch that one respond |
| Partial derivative | A rate of change with respect to one input while the others are held fixed. | One knob turned, every other knob taped down |
| Gradient | The collection of partial derivatives for all parameters. | The full list of slopes, one per knob |
| Finite difference | Estimating a derivative by making a small change and measuring the result. | The wiggle experiment, performed literally |
| Numerical stability | Avoiding invalid or inaccurate floating-point results. | No `Infinity`, no `NaN`, no overflow |

---

## <font color="#388bfd">Day 1 of 2 - One Guess: Graded, Then Nudged</font>

## <font color="#388bfd">The Same Table, a Different Filling</font>

Run Chapter 2's counting over the training history and you get a familiar table, and this chapter's fixtures do exactly that, for comparison later:

```text
Chapter 2's table (counts)              Chapter 4's table (scores, at birth)

             pizza   pine   pepp                     pizza    pine     pepp
pizza           0     40     20         pizza        0.017   -0.023    0.008
pineapple      41      0      0         pineapple   -0.011    0.031   -0.006
pepperoni      20      0      0         pepperoni    0.004   -0.019    0.012
```

Same shape: one row per current token, one column per possible next token. But the filling is different in two ways. First, the numbers at birth are **small random values** (the ones above are illustrative): the table knows nothing. Second, and more important: they are not counts and they are not probabilities. They are scores that may be any number at all, positive or negative. Each of the nine is a **parameter**: a number the training loop is allowed to change. When a parameter's job is to scale or combine information, it is also called a **weight**; for this model the two words point at the same nine numbers.

Why not just store probabilities and nudge those? Because a probability wears handcuffs: it must stay between 0 and 1, and its row must sum to exactly 1. Training is about to shove these numbers up and down hundreds of times, and re-fastening handcuffs after every shove is misery. So the table stores unrestricted scores, and converts a row to probabilities *on demand*.

You have already met unrestricted scores whose destiny is to become well-behaved weights: Chapter 3's attention scores, and the softmax that converted them. **Logit** is the standard name for such a score, and from here on the nine numbers in the table are called logits. The softmax here is the exact same three-step machine you built last week: subtract the largest score, raise $e$ to each result (to *exponentiate*), and divide by the total (to *normalize*). Subtracting the largest score first changes no share: it only keeps `Math.exp` from overflowing on large scores. Guarding arithmetic like that is called **numerical stability**, which is why the starter method is named `stableSoftmax`.

> **Note:** Softmax is the single most reused tool in this course.

**Worksheet:** to see if you understand what the table holds, do [questions 4.4 and 4.5](WORKSHEET.md).

## <font color="#388bfd">One Row Is a Forecast</font>

Standing at the token `pizza`, the model reads exactly *one* row of the table (the row labeled `pizza`, the row that token owns) and softmaxes it. Do that to pizza's newborn row from the table above:

```text
row for pizza (logits):   [ 0.017,  -0.023,   0.008 ]
subtract max (0.017):     [ 0.000,  -0.040,  -0.009 ]
exponentiate:             [ 1.0000,  0.9608,  0.9910 ]
divide by sum 2.9518:     [ 0.3388,  0.3255,  0.3357 ]
```

Read as a forecast: after `pizza`, the model says 34% `pizza`, 33% `pineapple`, 34% `pepperoni`, a shrug. This is the **prediction distribution**, and exactly like Chapter 2's smoothed rows, it is positive everywhere and sums to one. A nearly empty table like this one can only shrug: logits that are random but nearly zero softmax to nearly $\frac{1}{3}$ each, whichever row you read. Hold that thought: it becomes a free correctness test on the second day of this lesson.

A shrug is honest, but it gives a grader almost nothing to push against. To watch grading and nudging do something visible, the rest of the day follows one deliberately opinionated row. Suppose the row for `pizza` instead held `[1.2, 0.1, -0.4]`:

```text
row for pizza (logits):   [ 1.2,     0.1,    -0.4  ]
subtract max (1.2):       [ 0.0,    -1.1,    -1.6  ]
exponentiate:             [ 1.0000,  0.3329,  0.2019]
divide by sum 1.5348:     [ 0.6516,  0.2169,  0.1315]
```

Now the forecast has an opinion: 65% `pizza`, 22% `pineapple`, 13% `pepperoni`. That forecast is nonsense (the history never once shows `pizza pizza`) but the table has no way to know that yet. This **worked row** is the row every calculation below follows, and your Tester reproduces each of its numbers.

**Worksheet:** to see if you understand how one row becomes a forecast, do [questions 4.6 to 4.8](WORKSHEET.md).

## <font color="#388bfd">Grading One Guess: the Loss</font>

The order history knows what actually came next. At this point in the history, the next token is `pineapple`: index 1. The true next token is called the **target**, and it is often written as a **one-hot vector**: an answer sheet with one box filled in:

```text
forecast p:        [ 0.6516,  0.2169,  0.1315 ]
target (one-hot):  [ 0,       1,       0      ]
```

The grade looks at exactly one number: the probability the model gave the truth. The model said 0.2169, and the penalty is Chapter 2's: the negative natural log of that one probability:

$$L = -\ln(p_{\text{target}}) = -\ln(0.2169) = 1.5284$$

That number is the **loss**: the grade for a single guess, near zero when the model was confident in the truth, huge when it called the truth nearly impossible. The objective of training is to minimize the loss, to steer the logits toward forecasts that make the observed answer less surprising. Because the loss is the quantity the whole process works to minimize, it is also called the **objective function**.

Each symbol in that line, spelled out:

| Symbol | Read it as | In the worked row | In the starter code |
| --- | --- | --- | --- |
| $p$ | the forecast: one probability for each possible next token | `[0.6516, 0.2169, 0.1315]` | what `probabilities(currentToken)` returns |
| $p_{\text{target}}$ | the one probability the forecast gave to the token that really came next | 0.2169, the entry for `pineapple` | `probabilities(currentToken)[targetToken]` |
| $\ln$ | the natural logarithm | $\ln(0.2169) = -1.5284$ | `Math.log` |
| $L$ | the loss for this one guess | 1.5284 | what `loss(currentToken, targetToken)` returns |

This particular recipe for the loss has a formal name, the one Chapter 2 promised you would meet again: **cross-entropy loss**. *Entropy* is the mathematician's word for surprise, and the *cross* records that two distributions are being compared: the model's forecast against the one-hot answer sheet. It is one single term of the **negative log-likelihood (NLL)** you built in Chapter 2: the sum of $-\ln(p_{\text{target}})$ penalties over every prediction in a whole text. Chapter 2 charged that total to finished models as a report card; this chapter charges one term of it mid-training, because the loss is about to become a *steering signal*, not just a grade.

The dial, for intuition:

| $p_{\text{target}}$ | Loss $-\ln p$ | Reading |
|---:|---:|---|
| 1.00 | 0.000 | Perfect confidence in the truth |
| 0.90 | 0.105 | Nearly sure, nearly free |
| 0.50 | 0.693 | A coin flip's worth of doubt |
| 0.33 | 1.099 | The uniform model's score when the vocabulary size $V$ is 3: that is $\ln 3$ |
| 0.10 | 2.303 | Badly surprised |
| 0.01 | 4.605 | Arrogantly wrong |

One quiet gift of the architecture: Chapter 2 needed **smoothing** to dodge $-\ln(0) = \infty$. This table cannot produce that disaster at all, because softmax never outputs an exact zero: the same fact you saw in Chapter 3, where a visible slip that scored 0 still got a weight of 0.0091. The loss is always finite.

**Worksheet:** to see if you understand the loss, do [questions 4.9 to 4.14](WORKSHEET.md).

## <font color="#388bfd">The Wiggle Experiment</font>

The loss is 1.5284, and the worked row's three logits `[1.2, 0.1, -0.4]` are the numbers responsible. Which direction should each move to shrink it? Do not philosophize: **measure**.

First, give the three logits names: write them $z_0, z_1, z_2$, one per column of the row:

```text
z0 = 1.2   pizza's logit       logits[0][0] in the starter code
z1 = 0.1   pineapple's logit   logits[0][1]
z2 = -0.4  pepperoni's logit   logits[0][2]
```

The first `0` in each starter-code name says "the row for `pizza`"; the second number picks the column.

The target was `pineapple`, so $z_1$ is the logit of the truth, and the experiment asks one question about it: *if $z_1$ were a touch bigger or a touch smaller, would the loss shrink?* You cannot answer that by staring. The number passes through softmax before it reaches the loss, and softmax stirs all three logits together. The only way to know is to try it, under two rules that keep the measurement honest:

- **Move one number at a time; freeze the rest.** $z_0$ and $z_2$ stay exactly where they are. If all three logits moved at once and the loss changed, you could not tell which mover deserved the credit or the blame. Freezing the others isolates $z_1$'s private effect on the loss, and each logit will get its own turn.
- **Nudge tiny, in both directions.** Raise $z_1$ by $0.01$ and recompute the entire pipeline: softmax, then loss. Put it back, lower it by $0.01$, and recompute again. Comparing the two runs gives both the direction and the rate of the response, and keeping the nudge tiny keeps the answer about *this* spot: the response can be different somewhere else.

```text
z1 = 0.11  ->  softmax  ->  loss = 1.52056     (raising z1 helped)
z1 = 0.09  ->  softmax  ->  loss = 1.53622     (lowering z1 hurt)

slope at z1  =  (1.52056 - 1.53622) / 0.02  =  -0.783
```

The loss falls about $0.783$ per unit of raise, *at this location*. Now give $z_0$ (the `pizza` logit) its turn, with $z_1$ and $z_2$ frozen this time. Its slope comes out to $+0.6516$: raising it makes things worse. The last logit, $z_2$ for `pepperoni`, gets the same treatment, and its slope comes out to $+0.132$. Every number now has a measured direction.

Names, now that you have done the thing:

- A **derivative** is that local rate of change: wiggle one number, watch another respond.
- A **partial derivative** is a derivative taken while every *other* knob is taped down, exactly as you just did. Written $\frac{\partial L}{\partial z_1}$, read "the partial of $L$ with respect to $z_1$".
- The **gradient** is the whole list of slopes, one per parameter: here, $[+0.6516, -0.783, +0.132]$.
- Measuring a slope by literally nudging and recomputing is a **finite difference**.

Notice what the slope did **not** tell you. It never said "the answer is pineapple." It said: *if this one number moves a little, here is how the loss responds.* That is all a gradient ever says.

And notice the cost. Three knobs took six full recomputations. A GPT-class model has hundreds of billions of knobs; two full evaluations per knob per example is impossible. The slopes have to come from a formula.

**Worksheet:** to see if you understand the wiggle experiment, do [questions 4.15 to 4.18](WORKSHEET.md).

## <font color="#388bfd">The Shortcut: Prediction Minus Answer Sheet</font>

For this exact pipeline (one row of logits, softmax, cross-entropy) the slope of the loss with respect to each logit in the used row can be written as one exact formula, with no nudging at all, and it is almost insultingly simple:

$$\frac{\partial L}{\partial z_i} = p_i - \mathbf{1}[i = y]$$

Here $y$ is the target's index, and $\mathbf{1}[i=y]$ is $1$ when $i$ is the target and $0$ otherwise, which is precisely the one-hot answer sheet. Each symbol in that line, spelled out:

| Symbol | Read it as | In the worked row | In the starter code |
| --- | --- | --- | --- |
| $i$ | which column of the row is being asked about | 0 for `pizza`, 1 for `pineapple`, 2 for `pepperoni` | `nextToken` |
| $z_i$ | the logit in column $i$ | 1.2, 0.1, −0.4 | `logits[currentToken][nextToken]` |
| $p_i$ | the probability the forecast gave to column $i$ | 0.6516, 0.2169, 0.1315 | `probabilities(currentToken)[nextToken]` |
| $y$ | the column of the token that really came next | 1, for `pineapple` | `targetToken` |
| $\mathbf{1}[i = y]$ | 1 in the target's column and 0 in every other column | 0, 1, 0 | `(nextToken == targetToken ? 1.0 : 0.0)` |
| $\frac{\partial L}{\partial z_i}$ | the slope of the loss when only $z_i$ is nudged | what the wiggle measured: $+0.6516$, $-0.783$, $+0.132$ | what `accumulateGradients` computes for column `nextToken` |

In words: **the gradient is the prediction distribution minus the one-hot target.** Apply it to the worked row, target index 1:

```text
prediction p:      [ 0.6516,   0.2169,   0.1315 ]
one-hot target:    [ 0,        1,        0      ]
gradient p - 1:    [ 0.6516,  -0.7831,   0.1315 ]
```

Compare with the wiggle experiment: $-0.783$ and $+0.6516$, reproduced exactly, with no wiggling. Read the formula out loud:

> **The correct logit is pushed upward unless its probability is already one. Incorrect logits are pushed downward in proportion to their current probability.**

Three things worth saying about it:

- **The signs are the story.** Write $p_y$ for the probability given to the target (0.2169 in the worked row, the number the loss called $p_{\text{target}}$). The target's entry is $p_y - 1$, which is negative until $p_y = 1$, and you are about to *subtract* the gradient, so a negative slope means that logit gets raised. Wrong answers carry $p_i > 0$, so they always get pushed down: hardest when the model was most confident in them.
- **The entries sum to zero.** The $p_i$ sum to 1, and you subtract a single 1. Belief is conserved: whatever the wrong answers lose, the right answer gains.
- **Only the used row gets slopes.** The other rows never touched this prediction, so this example says nothing about them. Hold that thought too.

Where does the formula come from? Calculus: a rule for following one nudge through several stages in a row, here the softmax and then the logarithm. Deriving it is an optional extension, not a requirement; *using* it requires no calculus at all. But you should not take a formula on faith: on the second day of this lesson you will make the wiggle experiment the **referee**, and require the two to agree to six decimal places. That referee has a name (the gradient check) and it is a required test.

**Worksheet:** to see if you understand the shortcut, do [questions 4.19 to 4.24](WORKSHEET.md).

## <font color="#388bfd">One Step Downhill</font>

A slope plus a direction is an instruction. Move every logit a small step *against* its slope:

```java
newLogit = oldLogit - learningRate * slope;
```

This is **gradient descent**, and the multiplier is the **learning rate**: the stride length. Take one step on the worked row with learning rate $0.5$:

```text
old row:        [ 1.2,      0.1,      -0.4    ]
gradient:       [ 0.6516,  -0.7831,    0.1315 ]
step (lr 0.5):  [ 1.2 - 0.3258,  0.1 + 0.3916,  -0.4 - 0.0658 ]
new row:        [ 0.8742,   0.4916,   -0.4658 ]

new forecast:   [ 0.5144,   0.3509,    0.1347 ]
new loss:       -ln(0.3509) = 1.0474
```

The loss fell: $1.5284 \rightarrow 1.0474$. Look closely at what one step did and did not do. The truth's probability rose from $0.2169$ to $0.3509$, but `pizza` still leads the forecast. **A step is a nudge, not a correction.** The model was not told the answer and did not jump to it; it moved every number a little in the direction that made the observed answer less surprising. Training is thousands of such nudges.

The learning rate is a number *you* choose. Chapter 2 gave you the word for that: a **hyperparameter**, tuned on validation data, never on test data. The second day of this lesson shows exactly what happens when you choose it badly.

**Worksheet:** to see if you understand one step downhill, do [questions 4.25 to 4.27](WORKSHEET.md).

**Day 1 of 2 homework:** finish [worksheet](WORKSHEET.md) questions 4.1 to 4.27 and bring them to class, then do [Assignment](ASSIGNMENT.md) Part 1: implement the stable softmax, the forecast, the loss, and the gradient (TODOs 1 to 4).

---

## <font color="#388bfd">Vocabulary - Day 2 of 2</font>

Every term below is used on the second day. The first two were named at the end of the first day, and each of the others is explained where it first comes up.

| Term | Definition | Picture to hold |
|---|---|---|
| Gradient descent | Updating parameters in the direction that reduces loss. | Walking downhill in fog, one small step at a time |
| Learning rate | The multiplier controlling update size. | Stride length |
| Training step | One parameter-update operation. | One turn of the crank |
| Batch | The set of examples contributing to one update. | A handful of flashcards graded together |
| Gradient accumulation | Adding each example's gradient into a running total before updating. | Slopes poured into one bucket, then averaged |
| Backward pass | Computing the gradient by walking from the loss back to the parameters. | The forward pipeline, traveled in reverse to assign blame |
| Epoch | One conceptual pass through all training examples. | Once through the whole deck |
| Stochastic Gradient Descent (SGD) | Gradient descent using a random example or small batch per update. | Descent steered by random handfuls |
| Gradient check | Comparing an implemented gradient against a finite-difference estimate. | The wiggle experiment, hired as referee |

## <font color="#388bfd">Day 2 of 2 - A Hundred Guesses: The Training Loop</font>

## <font color="#388bfd">Every Adjacent Pair Is a Flashcard</font>

The first day of this lesson processed one example. The training history contains 122 tokens, and **every adjacent pair is one training example**: the current token is the front of a flashcard, the target is the back. That is 121 flashcards, and the validation history holds 41 more that the table is never allowed to learn from.

The deck is not balanced, and that matters later:

| Flashcard front | How many cards | The backs |
|---|---:|---|
| `pizza` | 60 | `pineapple` 40 times, `pepperoni` 20 times |
| `pineapple` | 41 | `pizza` every time |
| `pepperoni` | 20 | `pizza` every time |

Notice `pizza`'s cards *disagree with each other*: forty say one thing, twenty say another. No table can be right every time; the best any model can do on this deck is match the mixture. Remember that when you watch the loss refuse to reach zero.

**Worksheet:** to see if you understand the flashcards, do [questions 4.28 to 4.30](WORKSHEET.md).

## <font color="#388bfd">The Loop: Reset, Accumulate, Average, Step</font>

The loop needs one thing the first day did not: somewhere to keep slopes while it works through more than one flashcard. Beside the table of logits sits a second table of the same shape, with one slot for the slope of each logit. This page calls it the **gradient bucket**, and the starter code calls it `gradients`. Pour in the one flashcard the first day worked (front `pizza`, back `pineapple`, written `pizza -> pineapple`) with the worked row in place, and the bucket holds:

| The gradient bucket | `pizza` | `pineapple` | `pepperoni` |
|---|---:|---:|---:|
| row for `pizza` | 0.6516 | −0.7831 | 0.1315 |
| row for `pineapple` | 0 | 0 | 0 |
| row for `pepperoni` | 0 | 0 | 0 |

Only the row that made the forecast holds anything. Each new flashcard adds its three slopes to the row of its own front, on top of whatever is already there.

One **training step** has a four-beat rhythm (reset, accumulate, average, step), built entirely from your TODOs, and in this chapter the trainer is yours to write as well: one pass through the rhythm is the method `stochasticGradientDescentStep` (TODO 8; its long name is explained just below), and the `repeat 300 times` around it is the loop you write inside `train` (TODO 9):

```text
repeat 300 times:
    zeroGradients()                              reset      - wipe the gradient bucket
    24 times:                                    batch      - 24 flashcards graded together
        draw a random flashcard                               (a current token and its target)
        accumulateGradients(current, target)     accumulate - add this card's gradient,
                                                              p minus one-hot, to the bucket
    step(learningRate)                           average    - divide the bucket by 24, then
                                                 step       - stride downhill against the slope
```

One function in there deserves a gloss: `accumulateGradients` computes the first day's shortcut gradient (`p` minus one-hot) for a single flashcard and adds it to the bucket. The name says exactly what the method does, but the operation also has a standard name worth learning now. Computing the loss runs the pipeline *forward*: row → softmax → probability of the target → loss. Computing the gradient walks the same road in reverse (from the loss back to the logits that caused it) so every training library calls this the **backward pass** and names the method `backward`; Chapter 6 will use that name. Forward makes the prediction; backward finds out what to blame.

The 24 flashcards graded together are a **batch**, and pouring their gradients into one running total is **gradient accumulation**. Because the flashcards are drawn *at random*, this is **Stochastic Gradient Descent**, SGD for short: stochastic is a formal word for random. With 121 flashcards and 24 per step, about five steps consume one deck's worth, one **epoch**, though with random draws the term is a unit of accounting rather than a strict pass.

Two design choices in the loop deserve a *why*:

- **Why divide by the number of examples before stepping?** The batch votes. Twenty-four gradients summed would be one gradient roughly 24 times louder, and then changing the batch size would secretly change the stride length. Averaging keeps the learning rate meaning what it says, whatever the batch size. (Your `step` does this division; the Tester checks it.)
- **Why reset to zero after every update?** A gradient is a snapshot: it describes the table *as it was* when `accumulateGradients` ran. The moment `step` moves the logits, every accumulated slope is stale. Forgetting `zeroGradients` is the classic training bug: old slopes contaminate every future step, and the loss chart goes haywire while each individual method still looks correct.

**Worksheet:** to see if you understand the training loop, do [questions 4.31 to 4.39](WORKSHEET.md).

## <font color="#388bfd">Watching It Learn</font>

The `Trainer` prints a loss trace as it works: two loss columns every 30 steps, in CSV form (Comma-Separated Values: a plain-text table with commas between the columns; paste it into any spreadsheet, no plotting library required).

The two columns are the same measurement pointed at two different decks: a Chapter 2 distinction worth restating before the numbers. Your `averageLoss` (TODO 7) grades every adjacent pair in a history and averages the charges. Aimed at the training history (the 121 flashcards the loop practices on) it produces the **training loss**. Aimed at the validation history (the 41 flashcards the table is never allowed to learn from) it produces the **validation loss**. Training loss answers *how well does the table fit the cards it practices on?* Validation loss answers the question that actually matters: *does that learning hold on orders it has never seen?* Practice test, then real exam, and Chapter 2's boundary rule is what keeps the exam honest: validation data is scored, never trained on.

Everything is seeded, so this is not *an example* of the output: it is *the* output. Your run must reproduce it digit for digit:

```text
step,training loss,validation loss
0,1.0987,1.0990
30,0.4645,0.4668
60,0.3911,0.3932
90,0.3662,0.3681
120,0.3536,0.3556
150,0.3448,0.3454
180,0.3404,0.3422
210,0.3381,0.3373
240,0.3339,0.3354
270,0.3316,0.3317
300,0.3300,0.3311
```

Three observations, each load-bearing:

1. **Step 0 is $\ln 3$.** Before any training, the loss is $1.0987 \approx \ln 3 = 1.0986$. A nearly empty table's near-zero random logits softmax to nearly uniform rows: **a nearly empty table is the uniform model in disguise**, and Chapter 2 told you exactly what the uniform model scores: $\ln V$, perplexity $V$. This is a free correctness test. If your step-0 line prints anything else, the bug is in your code, not in the randomness.
2. **The loss falls fast, then flattens near 0.33, not near 0.** The floor is real: `pizza`'s flashcards genuinely disagree (40 vs 20). The best any table can do after `pizza` is forecast two thirds `pineapple` and one third `pepperoni`, and that forecast still pays $-\ln\frac{2}{3} = 0.4055$ on 40 cards and $-\ln\frac{1}{3} = 1.0986$ on 20. The other 61 cards can pay almost nothing, so the best possible average loss over all 121 cards is about $0.3156$. The remaining loss is the deck's own uncertainty, and no model, however trained, can go below it. Zero loss is not the goal: the floor is. (The same is true of every real language model: English itself has a floor.)
3. **The validation column hugs the training column.** Both histories come from the same tiny process, so a table that learns one fits the other. Keep this pair of columns in mind: in Chapter 11, watching them *separate* becomes the most important diagnostic in the course, the sign that a model has begun memorizing its training data instead of learning the process behind it.

**Worksheet:** to see if you understand the loss trace and its floor, do [questions 4.40 to 4.44](WORKSHEET.md).

## <font color="#388bfd">Learning-Rate Sensitivity</font>

Every run above used learning rate $0.5$. How much did that choice matter? This section's point: **with the model, the data, and the code all held fixed, the learning rate alone decides whether training crawls, converges (settles on an answer), or thrashes.** The provided bench in `Trainer` demonstrates it by rerunning the same 300 steps at three settings: same table, same flashcards, same seeds; only the stride changes:

| Learning rate | Final training loss | What the trace looks like |
|---:|---:|---|
| 0.01 | 0.7855 | Too cold: a smooth crawl, after 300 steps, still miles above the floor |
| 0.5 | 0.3300 | Settles onto the floor |
| 20 | 0.4992 | Too hot: chaos (0.67 → 0.81 → 1.18 → 0.37 → … → 1.82 → 0.50) that never settles |

Too cold costs nothing but your afternoon: every step is correct, just tiny. Too hot is the failure worth understanding: the loss *bounces*, sometimes landing worse than the untrained table. Here is the failure in miniature, computable by hand. An empty row `[0, 0, 0]`, one flashcard `pizza -> pineapple`, learning rate 20:

```text
gradient:            [ 1/3,  -2/3,   1/3 ]
one giant step:      [ -6.67,  13.33,  -6.67 ]
new forecast:        [ ~0.000000002,  ~0.999999996,  ~0.000000002 ]
```

One example, and the table is now more certain that `pineapple` follows `pizza` than you are that the sun will rise. The very next flashcard that says `pizza -> pepperoni` (a third of them do) is charged $-\ln(0.000000002) \approx 20.0$. An untrained table would have paid $1.0986$. The giant stride replaced honest ignorance with confident error, and the next conflicting example punishes it savagely; repeat forever and the row lurches from one overconfidence to the other. That is the bouncing in the table above.

**Worksheet:** to see if you understand what the size of the learning rate does, do [questions 4.45 to 4.47](WORKSHEET.md).

## <font color="#388bfd">Smooth Enough to Steer By</font>

Chapter 2 asked why a model is graded by loss and not by the share of guesses it gets right. Training gives a second answer, and it is the stronger one.

Go back to the worked row `[1.2, 0.1, -0.4]`, with `pineapple` as the true next token. Raise the `pineapple` score a little at a time and grade the row both ways:

| `pineapple` score | Chance given to `pineapple` | Loss | The row's top pick | Right or wrong |
|---:|---:|---:|---|---|
| 0.1 | 0.2169 | 1.5284 | `pizza` | wrong |
| 0.2 | 0.2344 | 1.4509 | `pizza` | wrong |
| 0.6 | 0.3135 | 1.1600 | `pizza` | wrong |
| 1.1 | 0.4295 | 0.8451 | `pizza` | wrong |
| 1.3 | 0.4790 | 0.7360 | `pineapple` | right |

The loss improved on every row. Right-or-wrong sat still for four rows and then flipped. A grade that sits still gives the wiggle experiment nothing to measure: its slope is zero almost everywhere, so it can never say which way to turn a dial.

**The machine can only be steered by a grade that moves when a dial moves.** That is the real reason for softmax and for the loss, here and in every later chapter.

**Worksheet:** to see if you understand why the loss can steer and right-or-wrong cannot, do [questions 4.48 and 4.49](WORKSHEET.md).

[The Downhill Table](https://harvard-westlake.github.io/Topics/MiniGPT/TrainableBigram/demos/downhill-table.html) ([source](demos/downhill-table.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Three Learning Rates</strong></summary>

*Concept: Train the same nearly empty table three times and watch what the size of each step does to the loss.*

![Three small charts of loss over the first 100 steps, each with the same dashed floor line at 0.3156. In the first, labeled 0.01 too small, the curve creeps down and ends far above the floor. In the second, labeled 0.5 about right, the curve drops quickly and levels off just above the floor. In the third, labeled 20 too large, the curve jumps up and down on every step and never settles.](assets/three-learning-rates.svg)

## Task

1. Open [The Downhill Table](https://harvard-westlake.github.io/Topics/MiniGPT/TrainableBigram/demos/downhill-table.html). Before you press anything, compare the two tables and write down what every row of the learned table says.
2. Leave the learning rate at 0.5 and press **Play**. Record the final loss and compare it with the floor of 0.3156.
3. Press **Reset**, choose 0.01, and run it again. Then do the same with 20. Record the final loss each time and describe each curve in a few words.
4. In Step 2, slide pineapple's score up slowly from 0.1. Record the score at which right-or-wrong flips, and what the loss was doing the whole time.
5. Write one sentence explaining why the training loop can follow the loss but could not follow the count of right answers.

*(Standalone file: [activities/01-three-learning-rates.md](activities/01-three-learning-rates.md))*

</details>

## <font color="#388bfd">The Referee: the Gradient Check</font>

Here is an unsettling fact about training bugs. An `accumulateGradients` with a wrong sign, a swapped index, or a forgotten term often *still sort of trains*: the loss drifts down, slowly and mysteriously badly, and nothing crashes. Silent wrongness is the default failure mode of gradient code everywhere.

The referee is the wiggle experiment from the first day of this lesson, applied automatically. For every logit in the worked row, the Tester nudges by $h = 0.0001$ in both directions, recomputes the loss, forms the finite-difference slope, and compares it against what your `accumulateGradients` computed:

$$\text{numerical slope} = \frac{L(z_i + h) - L(z_i - h)}{2h}$$

This is the first day's measurement written with letters. Each piece, spelled out:

| Symbol | Read it as | In the first day's wiggle of $z_1$ | In the Tester |
| --- | --- | --- | --- |
| $z_i$ | the one logit being nudged, in column $i$ of the row | $z_1 = 0.1$, the logit of `pineapple` | column `nextToken` of the worked row |
| $h$ | the size of the nudge | 0.01 | `h`, set to 0.0001 |
| $L(z_i + h)$ | the loss recomputed after that one logit is raised by $h$ | 1.52056 | `lossUp` |
| $L(z_i - h)$ | the loss recomputed after that one logit is lowered by $h$ | 1.53622 | `lossDown` |
| numerical slope | the measured slope | $(1.52056 - 1.53622) / 0.02 = -0.783$ | `numerical` |

The Tester's printout calls the shortcut's slope *analytical*, because it comes from a formula, and the wiggle's slope *numerical*, because it comes from measuring.

Formula and experiment must agree to within $10^{-6}$; a correct implementation lands near $10^{-10}$. This **gradient check** is a required test, and the habit generalizes: every serious training system ever built includes one.

A passing gradient check certifies exactly one thing: that your slope formula matches reality. It says nothing about whether the model is good, the learning rate sane, or the data sensible.

> **Warning:** A passing gradient check is a referee, not a coach.

**Worksheet:** to see if you understand the gradient check, do [questions 4.50 and 4.51](WORKSHEET.md).

## <font color="#388bfd">The Table It Learns</font>

After 300 steps, the Tester prints the learned table beside Chapter 2's counting, and this is the punchline of the week:

```text
row           learned from gradients        counted from the history
pizza         [0.009, 0.676, 0.315]         [0.000, 0.667, 0.333]
pineapple     [0.986, 0.007, 0.007]         [1.000, 0.000, 0.000]
pepperoni     [0.970, 0.015, 0.015]         [1.000, 0.000, 0.000]
```

**Gradient descent rediscovered counting.** Nobody counted: the table never saw two flashcards at once, never kept a tally, and was steered by nothing but *nudge away from surprise*, 300 times. Yet it converged to the same forecasts Chapter 2 computed with division. For this simple model, the count frequencies genuinely are the loss-minimizing answer, and the gradient walked straight to them.

Two details in the comparison reward a close look:

- **No exact zeros, no exact ones.** The counted table says `pizza -> pizza` is *impossible*: probability $0.000$, the very overconfidence Chapter 2 needed smoothing to repair. The learned table says $0.009$: rare, not impossible. Softmax cannot output an exact zero (Chapter 3's fact, now doing Chapter 2's job), so a trained table arrives *pre-hedged*. To push a probability all the way to 0 or 1, a logit would have to reach infinity.
- **If counting gives the same answer, why bother with gradients?** Because counting worked only because this model *is* a lookup table: every parameter maps to one countable event. The machine in Chapter 5 computes its forecasts through shared internal machinery, and no count on Earth fills in those numbers. Gradient descent does not care what the machine looks like inside, so long as slopes exist. **This is the last model in the course simple enough to check against a count, which is exactly why it is the right place to build trust in the method.**

**Worksheet:** to see if you understand the learned table, do [questions 4.52 to 4.54](WORKSHEET.md).

## <font color="#388bfd">Every Row Learns Alone</font>

One more experiment is hiding in that comparison table. Both topping rows learned the same true rule: `pizza` always follows. But look at the confidence, written in Chapter 2's notation, where `P(pizza | pineapple)` is the probability that `pizza` comes next when the current token is `pineapple`:

```text
P(pizza | pineapple) = 0.986     learned from 41 flashcards
P(pizza | pepperoni) = 0.970     learned from 20 flashcards
```

Same rule, same training run, different certainty, because `pepperoni`'s row received half as many nudges. **Nothing either row learned helped the other, ever.** A row is updated only when its token is the *front* of the flashcard; appearing on the back teaches a row nothing (worksheet question 4.56 makes you prove this to yourself).

Now scale the flaw. A real vocabulary has 50,000 tokens, so this table would need $50{,}000^2 = 2.5$ **billion** parameters, and a rare word's row, seen a handful of times, would stay nearly random forever, no matter how many times its close cousins were trained. The table has no concept of *cousins*. That missing concept is where the course goes next.

**Worksheet:** to see if you understand why every row learns alone, do [questions 4.55 to 4.57](WORKSHEET.md).

**Day 2 of 2 homework:** finish [worksheet](WORKSHEET.md) questions 4.28 to 4.57, then do [Assignment](ASSIGNMENT.md) Part 2: implement the update, the reset, the evaluation, and the training loop (TODOs 5 to 9), run the training and learning-rate experiments, and answer the concept questions.

---

## <font color="#388bfd">What You Are Given</font>

The starter code is in [starter/](starter/): four files. Two contain TODOs; the rest are complete:

| File | Status | Role |
|---|---|---|
| [TrainableBigramModel.java](starter/TrainableBigramModel.java) | **TODO 1–7** | The table: its forecasts, its loss, its gradient, its update |
| [TrainingData.java](starter/TrainingData.java) | Complete | The training and validation histories, plus Chapter 2's counting for the comparison |
| [Trainer.java](starter/Trainer.java) | **TODO 8–9** | The training itself: one SGD step and the loop that repeats it (the reporting and the experiment bench are provided; run `java Trainer` once the Tester passes) |
| [Ch4_TrainableBigram_Tester.java](starter/Ch4_TrainableBigram_Tester.java) | Complete | Reproduces every worked trace on this page and runs the required tests |

The model's TODOs follow one flashcard through its life, in the order the chapter taught it (**Forecast** the next token, **Grade** the guess, **Measure** the slope, **Nudge** the table) plus the machinery around them. Each stage is strict about what it may touch: Forecast, Grade, and the Report card only *read* the table; Measure writes only the gradient bucket; Nudge is the only method that moves a logit. The Tester checks those boundaries as seriously as the arithmetic.

Implement the TODOs in order, rerunning `Ch4_TrainableBigram_Tester` after each: unimplemented stages report as `TODO`, not `FAIL`:

1. `stableSoftmax`: shared machinery, Chapter 3's three steps, rebuilt here (Day 1 of 2)
2. `probabilities` (Forecast): one row, read as a prediction (Day 1 of 2)
3. `loss` (Grade): cross-entropy for one flashcard (Day 1 of 2)
4. `accumulateGradients` (Measure): pour `p` minus one-hot into the used row (Day 1 of 2)
5. `step` (Nudge): average the accumulated gradients, stride downhill (Day 2 of 2)
6. `zeroGradients` (Reset): wipe the bucket between updates (Day 2 of 2)
7. `averageLoss` (Report): grade a whole history without training on it (Day 2 of 2)
8. `stochasticGradientDescentStep`, in `Trainer`: Reset, Measure a random batch, one averaged Nudge (Day 2 of 2)
9. the loop in `train`: repeat the step, reporting the CSV trace on schedule (Day 2 of 2)

## <font color="#388bfd">Evidence Checkpoint</font>

Five observations your finished code must produce:

1. **The worked row reproduces.** Softmax `[0.6516, 0.2169, 0.1315]`, loss `1.5284`, gradient `[0.6516, -0.7831, 0.1315]`, and one step at learning rate 0.5 landing on loss `1.0474`.
2. **The anchor holds.** A nearly empty table (seed 7) scores average training loss `1.0987` ($\ln 3$ to three decimals) before any training.
3. **The trace reproduces.** Your CSV matches the lesson's digit for digit, both columns falling from `1.0987 / 1.0990` to `0.3300 / 0.3311`.
4. **The tables converge.** Learned probabilities land within a few hundredths of the counted frequencies, with no exact zeros anywhere.
5. **The referee is satisfied.** The gradient check's worst analytical-versus-wiggle gap prints below $10^{-6}$.

## <font color="#388bfd">Required Tests</font>

`Ch4_TrainableBigram_Tester` covers all of these. Confirm every one reports `PASS`:

- Softmax sums to one, survives huge logits without overflow, and is unchanged by adding a constant to every logit.
- Cross-entropy is near zero for a near-certain correct prediction, and large when the truth was called nearly impossible.
- Analytical and finite-difference gradients agree at every logit.
- Gradient entries sum to zero, and only the current token's row receives them.
- `accumulateGradients` changes no logits; `step` moves no row that accumulated nothing.
- Accumulated gradients are averaged, not summed, and `step` with nothing accumulated is refused.
- One gradient step lowers the loss on a one-example dataset.
- `averageLoss` moves no logits and touches no gradients: grading is not training.
- One seeded SGD step makes exactly one draw per flashcard and lands the average training loss on `1.0279`.
- Training reduces both training and validation loss, and the learned table matches the counted one.
- A fixed seed reproduces the initial table and the entire training run exactly.

## <font color="#388bfd">Worksheet Answers - Part 1</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**The setup**

1. **4.1:** small random numbers; the training loop only; trains on orders that already happened; scored, never trained on.
2. **4.2:** Chapter 2: counting a training corpus. Chapter 3: rules you wrote by hand. Chapter 4: a random start, then corrections the table measures for itself.
3. **4.3:** `1, 0, 1, 0, 2, 0`. The vocabulary has 3 tokens, so the table has 3 rows and 3 columns: 9 numbers in all.

**The same table, a different filling**

1. **4.4:** neither. One of the three numbers is negative, which a count or a probability can never be, and the three add up to 0.002, not to 1. The standard name is a logit.
2. **4.5:** a probability must stay between 0 and 1, and its row must add up to exactly 1. Every nudge would break one of those rules, so the row would need repairing after each one. The blank is parameter.

**One row is a forecast**

1. **4.6:** one row, the row for `pizza`. No: making a forecast only reads the table.
2. **4.7:** subtract 1.2 to get `0.0, −1.1, −1.6`; raise $e$ to each to get `1.0000, 0.3329, 0.2019`; divide by 1.5348 to get `0.6516, 0.2169, 0.1315`. The blank is distribution.
3. **4.8:** about $\frac{1}{3}$ for each token. Every row holds three scores that are almost equal, and almost equal scores get almost equal shares, so every row makes the same shrug.

**Grading one guess: the loss**

1. **4.9:** the order history. One: the probability the forecast gave to the token that really came next.
2. **4.10:** the target is `0, 1, 0`. Loss $= -\ln(0.2169) = 1.5284$. The blanks are cross-entropy and negative log-likelihood (NLL).
3. **4.11:** the uniform forecast $[\frac{1}{3}, \frac{1}{3}, \frac{1}{3}]$; loss $\ln 3 = 1.0986$ no matter which target the history shows.
4. **4.12:** a logit can be any real number, so yes. A probability cannot: it stays between 0 and 1. A loss is $-\ln p$ with $p \le 1$, so it can never be negative: it runs from 0 upward.
5. **4.13:** $-\ln(0.0900) = 2.4076$, about 2.41.
6. **4.14:** $-\ln(0.5) = 0.6931$ and $-\ln(0.25) = 1.3863$. Halving the truth's probability *adds* the same amount, about 0.693, to the loss: the natural logarithm turns ratios into sums.

**The wiggle experiment**

1. **4.15:** $z_0$ and $z_2$ stay exactly where they are. If all three moved at once and the loss changed, you could not tell which one caused the change.
2. **4.16:** $(1.52056 - 1.53622) \div 0.02 = -0.01566 \div 0.02 = -0.783$. Raised. Six reruns: two for each logit.
3. **4.17:** derivative: how fast one quantity changes when another is nudged. Partial derivative: a slope for one number, measured while every other number is frozen. Gradient: the whole list of slopes, one for each parameter. Finite difference: measuring a slope by nudging a number and recomputing.
4. **4.18:** no. It says only this: if the `pizza` logit is raised a little, the loss rises, at a rate of about 0.6516 for each unit of raise. So that logit should come down. A slope never names the right token.

**The shortcut: prediction minus answer sheet**

1. **4.19:** three, the logits in the row for `pizza`. It says nothing about the other two rows: they were never read to make this forecast, so their six slopes are 0.
2. **4.20:** $[0.6516, -0.7831, 0.1315]$: the forecast with 1 subtracted at the target.
3. **4.21:** it is the only entry where the answer sheet holds a 1, and $p - 1 < 0$. Subtracting a negative slope *raises* that logit.
4. **4.22:** zero, always: the probabilities add up to 1 and exactly one 1 is subtracted.
5. **4.23:** $0.98 - 1 = -0.02$. The update will barely move that logit: a prediction that is nearly right makes almost no pressure.
6. **4.24:** $(1.52970 - 1.52707) \div 0.02 = 0.1315$: the third entry, which confirms that a wrong answer's slope equals its probability.

**One step downhill**

1. **4.25:** you. A hyperparameter.
2. **4.26:** learning rate × gradient: `0.3258, −0.3916, 0.0658`. New logits: `0.8742, 0.4916, −0.4658`. New loss $= -\ln(0.3509) = 1.0474$, down from 1.5284, so yes.
3. **4.27:** `pizza`, with 0.5144. A nudge: the truth's probability rose from 0.2169 to 0.3509, but the row did not jump to the answer.

**Every adjacent pair is a flashcard**

1. **4.28:** from the order history itself: every two tokens that sit side by side make one flashcard. The front is the current token, and the back is the token that came next, the target.
2. **4.29:** `1 -> 0`, `0 -> 1`, `1 -> 0`, `0 -> 2`, `2 -> 0`. 121 flashcards and 41 flashcards: always one fewer than the number of tokens.
3. **4.30:** $[0, \frac{2}{3}, \frac{1}{3}]$. No: 40 of its cards say `pineapple` and 20 say `pepperoni`, so no single forecast is right on all 60.

**The training loop**

1. **4.31:** step. The training history.
2. **4.32:** 24 gradients added together are about 24 times as large as one. Dividing by 24 brings the total back to the size of one gradient, so the learning rate means the same thing for any batch size. With 48 cards and no dividing, the step would be about twice as large.
3. **4.33:** a gradient describes the table as it was when the slopes were measured. Once the step moves the logits, a leftover slope describes a table that no longer exists, and it would be added into every later step.
4. **4.34:** batch; accumulation; Stochastic; backward.
5. **4.35:** forecast $[\frac{1}{3}, \frac{1}{3}, \frac{1}{3}]$; loss $\ln 3 = 1.0986$.
6. **4.36:** $[\frac{1}{3}, \frac{1}{3}, -\frac{2}{3}]$.
7. **4.37:** $[-0.1, -0.1, 0.2]$.
8. **4.38:** new forecast $[0.2985, 0.2985, 0.4030]$; new loss $-\ln(0.4030) = 0.9089 < 1.0986$: the step helped.
9. **4.39:** about 5 steps ($121 \div 24$). The loop draws cards at random, so some cards repeat and others are skipped in any given "pass".

**Watching it learn**

1. **4.40:** the training loss; the validation loss; no, grading only reads the table. The two columns staying close says that what the table learned from its practice cards also holds on orders it never practiced on.
2. **4.41:** 1.0986, the entry under $\frac{1}{3}$: both numbers round to 1.099. A nearly empty table holds logits close to 0, so every row forecasts about $\frac{1}{3}$ for each token, and every flashcard pays about $-\ln\frac{1}{3} = \ln 3$.
3. **4.42:** each `pizza -> pineapple` card pays 0.4055, a total of 16.22. Each `pizza -> pepperoni` card pays 1.0986, a total of 21.972. All cards: 38.192. Average $= 38.192 \div 121 = 0.3156$. The trace's 0.3300 is above the floor.
4. **4.43:** at the mixture $[0, \frac{2}{3}, \frac{1}{3}]$ (approached, never exactly reached). The loss floor is the deck's own disagreement: no single forecast can satisfy cards that conflict.
5. **4.44:** the number is impossible: the deck's disagreement sets a floor near $0.3156$. A loss of $0.0001$ means the *measurement* is broken (grading the wrong thing, scoring the current token instead of the next, or training on the data being scored), not that the model is brilliant.

**Learning-rate sensitivity**

1. **4.45:** any three of: the table and its starting numbers, the flashcards, the seeds, the code, the 300 steps. Only the learning rate changes.
2. **4.46:** 0.01: 0.7855, crawls. 0.5: 0.3300, settles on the floor. 20: 0.4992, bounces.
3. **4.47:** new logits `−6.67, 13.33, −6.67`. The next card is charged about 20.0. An untouched empty row would have been charged 1.0986.

**Smooth enough to steer by**

1. **4.48:** yes: it falls on every row, from 1.5284 to 0.8451. No: the row's top pick is wrong all four times. At a score of 1.3.
2. **4.49:** the wiggle measures how a grade responds to a tiny nudge. The loss moves every time a score moves, so it has a slope to follow. Right-or-wrong sits still almost everywhere, so its slope is zero and it cannot say which way to turn.

**The referee: the gradient check**

1. **4.50:** the shortcut (the forecast minus the one-hot target, which `accumulateGradients` computes) and the wiggle experiment (a finite difference that nudges each logit by 0.0001 both ways). The wiggle experiment is the referee. The two must agree to within $10^{-6}$, about six decimal places.
2. **4.51:** it proves that your slope formula matches what the loss really does. It does not prove that the model is good, that the learning rate is sensible, or that the data is sensible (any one of these).

**The table it learns**

1. **4.52:** no. The only signal was the loss: each step nudged the logits in the direction that made the observed next token less surprising.
2. **4.53:** softmax can never output an exact 0: a logit would have to reach infinity to get there. That stands in for smoothing.
3. **4.54:** counting worked only because this model is a lookup table, where every parameter matches one event that can be counted. The machine in Chapter 5 computes its forecasts through shared internal parts that no count can fill in. Gradient descent works on any machine that has slopes.

**Every row learns alone**

1. **4.55:** the front only.
2. **4.56:** rows `pizza` and `pineapple`: they appeared as flashcard *fronts*. `pepperoni` appeared only as a back (a target), and targets receive no row update: the gradient lands in the row that made the prediction.
3. **4.57:** `pineapple` was the front of 41 flashcards and `pepperoni` of only 20, so the `pepperoni` row got about half as many nudges. $50{,}000^2 = 2.5$ billion parameters. The row of a rare token would stay nearly random, close to where it started.

## <font color="#388bfd">Misconception Checkpoint</font>

> **Misconception:** The gradient does not tell the program the correct answer. It tells the program how a small parameter change would affect the measured loss. The target enters through the loss; the gradient is its messenger, not an answer key.

More traps worth defusing now:

| If you catch yourself thinking… | Remember |
|---|---|
| "Logits are just probabilities before rounding." | Logits are unrestricted scores: any real number. Only softmax turns a row into a distribution. |
| "Training rewrites the whole table each step." | Only rows that appeared as a flashcard *front* in the batch move. Everything else is untouched. |
| "A bigger batch means bigger steps." | `step` divides by the example count. Averaging keeps the stride independent of batch size. |
| "The goal is loss zero." | The deck's own disagreement sets a floor (0.3156 here). Below-floor numbers mean broken measurement, not brilliance. |
| "The learned table should exactly equal the count table." | It converges *toward* raw frequencies but softmax can never emit an exact 0 or 1: the table arrives pre-hedged. |
| "The gradient check passed, so the model is good." | It certifies the slope formula only, not the learning rate, the data, or the model. |
| "This chapter is generating pizza orders." | The sampler is off. Training reads transitions that already happened and adjusts numbers. |
| "Epoch and step are the same thing." | A step is one update; an epoch is one deck's worth of examples: here about five steps. |
| "Evaluating the model runs the whole lifecycle: forecast, grade, measure, nudge." | `averageLoss` only grades. Measuring slopes or nudging logits while evaluating would train on the validation history, exactly what Chapter 2's boundary rule forbids. |

## <font color="#388bfd">Optional Extensions</font>

1. **Momentum:** an update that retains a fraction of the previous update's direction; watch it smooth the too-hot trace.
2. **Learning-rate decay:** start bold, finish careful; can you beat 0.3300 in 300 steps?
3. **Factorized table:** the table has $V \times V$ logits, where $V$ is the vocabulary size ($3 \times 3$ here). Replace it with two skinny tables that are multiplied together to rebuild it, written $W \approx E\,O$ (read $W$ as the full table and $E$ and $O$ as the two skinny ones), and count the parameters; you have just invented the reason for Chapter 5.
4. **Regularization:** add a penalty that discourages extreme logits, and watch what it does to the near-zero entries.
5. **Convergence race:** how many training steps until every learned probability is within 0.01 of the counted one?
6. **A training debugger:** halt the instant any logit, gradient, or loss becomes `NaN` or infinite, and report where.
7. **Derive the shortcut:** if you know calculus, follow one nudge through the softmax and then through $-\ln$ (the rule for doing that is the chain rule, which Chapter 6 builds), and prove $p_i - \mathbf{1}[i=y]$.
8. **Close the loop:** hand your trained table to Chapter 2's sampler and generate a fresh order history with a fixed seed.

---

The table can learn, but every current token owns an isolated row. `pineapple` and `pepperoni` both demand `pizza` next, yet each row had to discover that separately, and the one with fewer flashcards will always know it less well. In the archive's full vocabulary the same isolation strikes `mushroom` and `olive`: twins that appear in near-identical sentences ("extra mushroom, light sauce" / "extra olive, light sauce") and can share nothing. The machine needs shared internal features.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Turn one row of scores into a forecast and compute its loss for a given true next token.
- [ ] Find which way each score should move, with the wiggle and with the shortcut, and take one step.
- [ ] Explain what the training loop repeats, why its loss stops at a floor above zero, and what a learning rate that is too large does.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Rerun training with a batch of 1 and a batch of all 121 flashcards, and compare how smooth the two loss traces are.

---

[Assignment](ASSIGNMENT.md)

← [The Hand-Built Spotlight](../FixedAttention/) | Next: [From Exact Symbols to Features](../ObjectNetwork/)
