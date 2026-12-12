<div align="center">

# Following the Error Backward
*<font color="#8b949e">Backpropagation walks one calculation backward and hands every number its exact share of the blame for the error, all in one pass.</font>*

</div>

---

> The network predicts the wrong token. Forty-nine numbers contributed to that decision: some pushed it toward the error, some pulled against it, and one card was consulted twice in the same forecast. The loss is a single verdict with no way to reach any of them. The machine needs to trace its own error backward through every calculation that produced it.

## <font color="#388bfd">Question to Carry</font>

> **How can the model determine how much each of its numbers contributed to its final error?**

**Worksheet:** this chapter has a printable [worksheet](WORKSHEET.md). Stop at each Worksheet line below and do the questions it names.

## <font color="#388bfd">Where This Chapter Sits in the Loop</font>

Chapter 4's life cycle (**forecast, grade, measure the slope, nudge**) has been half-dead for a week. Chapter 5 rebuilt the forecast as a network and then had to switch the last two beats off, because no tool you owned could trace blame through it. This chapter builds that tool and turns the beats back on:

| Beat of the loop | Chapter 4: the table | Chapter 5: the network | This chapter |
|---|---|---|---|
| 1. Forecast | Read a row, softmax it | The six-step pipeline | Same pipeline, but every step now writes down a record of what it did |
| 2. Grade | $-\ln$ of the truth's probability | Identical | Identical: rebuilt so the grade can be traced backward |
| 3. Measure | `p` minus one-hot, into the bucket | **Switched off** | **Back on:** one trip backward through the calculation blames all 49 numbers |
| 4. Nudge | One stride downhill | **Switched off** | **Back on:** one stride moves all 49 numbers |

Chapter 4 promised this moment by name: computing the gradient walks the forecast's road in reverse, so every training library calls it the **backward pass** and names the method `backward`. This is the chapter that writes it.

The chapter is two class periods. Each day ends with homework:

| Day | In class | Homework |
|---|---|---|
| 1 | A record for every small step of a calculation · how blame passes backward through one step, then along a whole path · two tiny calculations traced by hand · the order the trip backward must follow · `backward`, the method that makes the trip | [Worksheet](WORKSHEET.md) questions 6.1 to 6.22, then [Assignment](ASSIGNMENT.md) Part 1: TODOs 1–7 |
| 2 | Chapter 5's network rebuilt so every step keeps a record · the loss rewritten so blame can pass through it · one trip backward through the whole machine · the nudge returns · the training run · rerunning the training that produced Chapter 5's weights · why the starting dials are random · retraining on a second history | [Worksheet](WORKSHEET.md) questions 6.23 to 6.49, then [Assignment](ASSIGNMENT.md) Part 2: TODOs 8–14, the evidence runs, and the concept questions |

Part 2 of the [worksheet](WORKSHEET.md) (questions 6.50 to 6.72) asks every idea once more on graphs and a small network you have not seen. Do it with the lesson closed.

## <font color="#388bfd">The Starting Line</font>

Same tiny world: the pizzeria's order history, the 122-token training history and 42-token validation history, and the exact network Chapter 5 handed you (49 numbers), still scoring $0.3957$ training and $0.4013$ validation against the table's $0.3300$ and $0.3311$. Three ground rules for the week:

1. **The frozen weights are the starting line, not the exhibit.** Chapter 5's model arrives in the fixtures unchanged, and this week you resume the training that produced it, from exactly where it stopped.
2. **Nothing is random this week.** Chapter 4 drew random batches, so runs needed seeds. This chapter grades *every* flashcard on *every* step (full batch), so there is nothing to draw, and every machine prints the same loss trace to the last digit.
3. **Records are scratch; parameters survive.** Every forecast and every training step builds a fresh pile of records and throws it away, exactly like Chapter 5's scratch rows. The 49 parameters are the only things that persist: the only place blame collects, and the only numbers a nudge may move.

**Worksheet:** to see if you understand the setup, do [questions 6.1 and 6.2](WORKSHEET.md).

## <font color="#388bfd">Vocabulary - Day 1 of 2</font>

Every term below is used on Day 1. Each one is explained again where it first comes up.

| Term | Definition | Picture to hold |
|---|---|---|
| Computation graph | Every operation of one calculation, recorded with what it depended on. | The complete paper trail of one forecast |
| `Value` | One number plus the record of how it was made: this chapter's one new class. | A receipt: the result, the ingredients, the sensitivities |
| Parent | An earlier `Value` used to compute this one. | An ingredient named on the receipt |
| Leaf | A `Value` with no parents: a parameter or a plain input. | A raw ingredient: no receipt behind it |
| Local derivative | How sensitive one result is to one direct ingredient. | The sensitivity, noted on the receipt at purchase time |
| Chain rule | Sensitivities multiply along a path of operations. | Blame scaled at every hop of the trail |
| Gradient accumulation | Blame arriving by different paths adds up. | Two envelopes into the same mailbox |
| Upstream gradient | The blame a receipt has collected from everything computed after it. | The envelope handed back down the trail |
| Topological order | A list where every `Value` appears after all of its ingredients. | Ingredients before dishes |
| Backward pass, or backpropagation | The audit: walk the trail newest-to-oldest, delivering blame. | The auditor working the stack of receipts in reverse |
| Automatic differentiation, or autograd | Exact derivatives computed by recording operations and applying local rules. | Calculus done by bookkeeping |
| Reverse mode | Autograd run from one output back toward many inputs. | One verdict, blame for everyone |

---

## <font color="#388bfd">Day 1 of 2 - The Audit, One Receipt at a Time</font>

## <font color="#388bfd">The Dead End, Measured</font>

You already own one tool that finds slopes without seeing inside the machine: Chapter 4's wiggle experiment. Nudge one parameter up by a hair, re-run the whole pipeline, nudge it down, re-run again: two full evaluations buy the slope of *one* parameter. For this chapter's toy that is $2 \times 49 = 98$ pipeline runs per flashcard. For the final course model's roughly $42{,}000$ parameters it is $2 \times 42{,}000 = 84{,}000$ runs per flashcard *per step*. Chapter 5 already called that reflex a dead end.

Here is the claim this chapter makes good on: **one forward pass plus one backward pass produces the exact slope of the loss with respect to every parameter at once.** Not an estimate: exact, to floating-point precision, for the cost of roughly one extra trip through the calculation. The trick is that the machine keeps records.

## <font color="#388bfd">Every Big Calculation Is Made of Small Ones</font>

Look back at Chapter 5's pipeline with a bookkeeper's eye. Fetch, join, weigh, gate, weigh, grade: strip away the vocabulary and every single step is built from six tiny operations:

$$x + y \qquad x - y \qquad x \cdot y \qquad \max(0, x) \qquad e^{x} \qquad \ln(x)$$

Nothing else. The whole sophisticated machine is thousands of these, chained. So the plan is not to find the slope of *the whole network* in one piece: it is to know, for each tiny operation, how blame passes through it, and then let bookkeeping chain those small answers through any machine whatsoever. Finding a slope is what calculus calls differentiation, so this plan is **automatic differentiation**, or autograd for short: calculus supplies six little facts, and a data structure does the rest.

The data structure is a **receipt**. Every time an operation runs, it creates one record holding three things:

1. **The result:** the number it computed.
2. **The ingredients:** which earlier receipts it was computed from.
3. **One sensitivity per ingredient:** if that ingredient wiggled by a tiny amount, how much would this result wiggle? This is the **local derivative**, and it is written down at the moment of creation, while the operation still knows its own numbers.

Here is one receipt, filled in. The operation is the multiplication $2 \cdot 3$:

| What the receipt holds | For the multiplication $2 \cdot 3$ |
|---|---|
| The result | $6$ |
| The ingredients | the $2$ and the $3$ |
| Sensitivity to the $2$ | $3$: raise the $2$ to $2.01$ and the result rises from $6$ to $6.03$, three times the wiggle |
| Sensitivity to the $3$ | $2$: raise the $3$ to $3.01$ and the result rises from $6$ to $6.02$, twice the wiggle |

Follow the ingredients of any receipt and you reach the receipts it was computed from, then theirs, all the way back to the numbers the calculation started with. That whole web of receipts is the **computation graph** of the calculation. This lesson also calls it the graph, or the paper trail.

The word *local* is doing real work: a receipt knows nothing about the loss, the network, or what happens later. It records only its own one-step arithmetic. Turning those local facts into blame takes a trip backward through the receipts. This chapter calls that trip the **audit**, and its standard names are the backward pass and **backpropagation**. The audit will do the rest.

## <font color="#388bfd">The Six Sensitivities</font>

Each operation's local derivatives, with the reason in plain words:

| Operation | Result | Sensitivity to each ingredient | Why |
|---|---|---|---|
| $x + y$ | the sum | $1$ and $1$ | wiggle either ingredient, the sum follows it exactly |
| $x - y$ | the difference | $1$ and $-1$ | the second ingredient pulls the opposite way |
| $x \cdot y$ | the product | $y$ and $x$: **the other ingredient** | wiggling $x$ gets scaled by $y$ on its way in |
| $\max(0, x)$ | the gated value | $1$ if $x > 0$, else $0$ | an awake gate passes wiggles; a silenced gate outputs 0 no matter what |
| $e^{x}$ | the exponential | the result itself | $e^x$ is its own rate of change: the one calculus fact this chapter asks you to accept |
| $\ln(x)$ | the natural logarithm | $1 / x$ | steep near zero, nearly flat far out (also accepted, and the referee will verify both) |

Two conventions worth pinning down now. The gate at *exactly* zero stays closed: sensitivity $0$, matching Chapter 5's rule that a weighted sum of exactly zero shows zero. And $\ln$ of zero or a negative number is not a number, so the operation refuses such an ingredient loudly.

**Worksheet:** to see if you understand receipts and the six sensitivities, do [questions 6.3 to 6.9](WORKSHEET.md).

## <font color="#388bfd">The Chain Rule: Blame Flows Multiplied</font>

Now chain two receipts. Suppose $a$ feeds $c$, and $c$ feeds the loss $L$. You know two local facts: wiggling $a$ moves $c$ at some rate, and wiggling $c$ moves $L$ at some rate. Then wiggling $a$ moves $L$ at the *product* of the two rates: the first wiggle is scaled once on the way into $c$ and again on the way into $L$. If $c$ moves 3 times as fast as $a$, and $L$ moves 2 times as fast as $c$, then $L$ moves $3 \cdot 2 = 6$ times as fast as $a$. That is the entire **chain rule**: along a path, sensitivities multiply.

One more rule and the whole method is on the table: if $a$ reaches $L$ by *two different paths*, each path delivers its own blame, and the deliveries **add**. Why addition? Wiggle $a$ by a hair and both paths transmit the wiggle simultaneously: their effects on $L$ arrive together, summed. Picture each delivery as an envelope dropped into $a$'s mailbox: two paths, two envelopes, one total. That is **gradient accumulation**, and it is about to matter enormously: remember that in Chapter 5, pineapple's card sat in the joined row *twice*.

## <font color="#388bfd">First Worked Trace</font>

The smallest graph with a fork in it:

$$c = a \cdot b \qquad L = c + a$$

with $a = 2$, $b = 3$. Forward: $c = 6$, $L = 8$. Now the audit, by hand. $a$ reaches $L$ two ways:

```text
path through c:  a's wiggle is scaled by 3 entering c (multiply: the other
                 ingredient), then by 1 entering L (add)      ->  3 * 1 = 3
direct path:     a's wiggle enters L through the add          ->  1
total blame for a:                                                3 + 1 = 4
```

So $\partial L / \partial a = 4$. For $b$ there is one path: scaled by $2$ entering $c$ (the other ingredient), then by $1$ entering $L$, total $2$. Check it the Chapter 4 way, with an actual wiggle. Raise $a$ to $2.01$ and recompute: $c = 6.03$, $L = 8.04$. The loss moved $0.04$ for a wiggle of $0.01$: rate $4$, exactly as the receipts said.

The symbol in that result is Chapter 4's partial derivative. In this chapter it is the blame a number collects:

| Symbol | Read it as | In the first trace | In the starter code |
|---|---|---|---|
| $\partial L / \partial a$ | how fast $L$ changes when $a$ alone is wiggled: the blame for $a$ | $4$ | `a.gradient()` |
| $\partial L / \partial b$ | the same question for $b$: the blame for $b$ | $2$ | `b.gradient()` |

> **Note:** A gradient answers "which direction, and how steeply", not "what should the new value be."

The number $4$ says: raise $a$ and $L$ rises four times as fast. It is a slope, and the stride length is still a separate decision, exactly as in Chapter 4.

**Worksheet:** to see if you understand the chain rule and the first trace, do [questions 6.10 to 6.14](WORKSHEET.md).

## <font color="#388bfd">The Receipt, as an Object</font>

The starter code makes the receipt a class called `Value`: one single number, which is called a scalar, that remembers how it was made:

```java
Value a = new Value(2.0, "a");
Value b = new Value(3.0, "b");
Value L = a.multiply(b).add(a);    // forward: 8.0, and two receipts written
L.backward();                       // the audit
a.gradient();                       // 4.0
```

`a` and `b` are **leaves**: original numbers with no ingredients. Every operation mints one new `Value` recording its **parents** (the code's word for its ingredients) and local derivatives. `add` is provided as the worked example; the other five operations are yours (TODOs 1–5). The design you are building is the standard one: the same shape sits at the heart of [a working GPT built on scalar autograd](https://karpathy.github.io/2026/02/12/microgpt/) and, working on whole grids of numbers in place of single ones, inside every real training library.

## <font color="#388bfd">The Practice Graph</font>

Everything on the first day of this lesson lands on one graph small enough for a pencil, built to rhyme with the real network: a weight, an input, a bias, a gate:

$$z = w \cdot x + b \qquad a = \max(0, z) \qquad L = a \cdot a$$

with $w = 2$, $x = 3$, $b = -5$. Here $w$ is the weight, $x$ the input, $b$ the bias, $z$ their weighted sum, and $a$ the gated value. This $a$ is a new one: it is not the leaf from the first trace. Forward: product $6$, $z = 1$, $a = 1$, $L = 1$. The audit goes receipt by receipt. It starts at $L$ with blame $1$, because $L$ changes exactly as fast as itself: that starting $1$ is called the **seed**. This table's format is the **trace artifact** you will produce for graphs of your own:

| Receipt | How it was made | Forward number | Local derivatives | Accumulated blame |
|---|---|---:|---|---:|
| $L$ | $a \cdot a$ | $1$ | $1$ for $a$, $1$ for $a$: the other ingredient, twice | $1$ (the seed) |
| $a$ | $\max(0, z)$ | $1$ | $1$ for $z$ (awake) | $1 + 1 = 2$: two envelopes from $L$ |
| $z$ | product $+\, b$ | $1$ | $1$, $1$ | $2$ |
| product | $w \cdot x$ | $6$ | $3$ for $w$, $2$ for $x$ | $2$ |
| $b$ | leaf | $-5$ | - | $2$ |
| $w$ | leaf | $2$ | - | $2 \cdot 3 = 6$ |
| $x$ | leaf | $3$ | - | $2 \cdot 2 = 4$ |

Read the $a$ row twice: it is the chapter's punchline in miniature. $a$ is used twice by $L$, so it receives two deliveries, and they add: accumulation, exactly as promised.

Now the variant that rhymes with Chapter 5's silenced units: set $b = -7$. Forward: $z = -1$, the gate closes, $a = 0$, $L = 0$. The audit: blame arrives at the gate and meets sensitivity $0$, so every parcel is returned to sender. $w$, $x$, and $b$ all end with blame exactly $0.0$. **A silenced unit takes no blame**, for the same reason it contributed nothing forward.

**Worksheet:** to see if you understand the `Value` class and the practice graph, do [questions 6.15 to 6.17](WORKSHEET.md).

## <font color="#388bfd">The Audit Order</font>

One rule keeps the audit honest: **a receipt may be graded only after every receipt that used it has reported.** The practice graph shows why: $a$'s blame ($2$) had to be complete before $z$ could be graded, because $z$'s blame is built from $a$'s. Grade $z$ first and you would hand it half an envelope. You met this rule's mirror image in Chapter 5: a neuron may only recompute after every neuron it reads from is up to date. This is the general version, and it has a name, **topological order**: a list in which every `Value` comes after all of its ingredients. Call a receipt made from ingredients a dish. The audit then walks that list in *reverse*, dishes before ingredients.

Building the list takes one short method that calls itself (TODO 6), and nothing from an earlier course. To place a receipt, first place each of its ingredients, then add the receipt itself to the end of the list. Keep a set of the receipts already placed and skip any receipt found in it, so a receipt that feeds two dishes is listed once. The practice graph needs that set at $a$: $L = a \cdot a$ names $a$ as an ingredient twice, and $a$ must be listed once. For the first trace, `[a, b, product, L]` and `[b, a, product, L]` are both valid, where `product` is the receipt that trace called $c$. The *property* is what matters, not how ties are broken.

## <font color="#388bfd">backward, the Whole Method</font>

With ordered receipts, the audit is five lines (TODO 7). The code calls each link from a receipt back to one of its ingredients a door, and blame leaves a receipt through every one of its doors:

```java
// seed: the loss is perfectly sensitive to itself
this.gradient = 1.0;
// walk newest-to-oldest; at each receipt, hand blame through every door
for each receipt, in reverse topological order:
    for each parent of that receipt:
        parent.gradient += localDerivative * receipt.gradient;
```

That `+=` line is the chain rule and gradient accumulation fused: multiply along the path, add across paths. It is also the week's most load-bearing character: write `=` instead and a card used twice loses its first envelope silently.

Two standard names belong to this method. In the `+=` line, `receipt.gradient` is the blame that receipt has already collected from everything computed after it: its **upstream gradient**. And because the walk starts at one output, the loss, and works back toward many inputs, the method is called **reverse-mode** automatic differentiation.

`backward` assumes the graph's gradients start at zero, which new receipts guarantee. Audit the same graph twice and interior receipts still holding blame get compounded. Worksheet question 6.20 has you audit a graph, the diamond, whose first audit gives $\partial L / \partial a = 21$: a second `backward` on it turns that $21$ into $63$, not $42$. Each training step builds a new graph. Only the parameters persist, and the network's Reset clears them between steps.

> **Warning:** Audit each graph exactly once, because a second `backward` on the same graph compounds the blame already there.

[Following the Error Backward](https://harvard-westlake.github.io/Topics/MiniGPT/ScalarAutograd/demos/backward-pass.html) ([source](demos/backward-pass.html))

The page is the practice graph above, live. Change $w$, $x$, $b$, then click through the backward pass one receipt at a time and watch each row of the trace table fill in: accumulation at $a$'s two envelopes, the gate returning blame to sender in the silenced variant, and (with the second audit button) exactly how skipping `zeroGradients` compounds every value above the leaves.

**Worksheet:** to see if you understand the audit order and `backward`, do [questions 6.18 to 6.22](WORKSHEET.md).

**Day 1 of 2 homework:** finish [worksheet](WORKSHEET.md) questions 6.1 to 6.22 on paper, then do [Assignment](ASSIGNMENT.md) Part 1: implement the engine (TODOs 1–7).

---

## <font color="#388bfd">Vocabulary - Day 2 of 2</font>

Every term below is used on Day 2. Each one is explained again where it first comes up.

| Term | Definition | Picture to hold |
|---|---|---|
| Full-batch gradient descent | Every flashcard graded into one averaged update, every step. | The whole deck, every step |
| Stochastic gradient descent | Chapter 4's word, unchanged: random handfuls instead of the whole deck. | A shuffled sample per step |
| Constant leaf | A number wrapped as a leaf whose blame is deliberately ignored. | Bookkeeping stapled to the trail, not an ingredient |
| Gradient check | Chapter 4's referee, unchanged: wiggle versus formula, to six decimals. | The wiggle experiment, hired as referee |
| Starting dials | The numbers the parameters hold before the first step. | Where the walk downhill begins |
| Mixture-free history | A history in which every context has exactly one continuation, so its floor is zero. | The drumbeat, learned exactly |
| Catastrophic forgetting | New training overwriting the shared machinery old skills lived in. | The pizzeria, lost to the drumbeat |

## <font color="#388bfd">Day 2 of 2 - The Machine Rebuilt, Audited, and Finally Trained</font>

## <font color="#388bfd">The Network, Rebuilt from Receipts</font>

The starter's `TrainableFeatureNetwork` is Chapter 5's architecture with one change of material: all 49 numbers are now leaf `Value`s. Same binder, same layers, same gate, but every forecast now leaves a paper trail from the loss back into the binder. The contrast is worth a table:

| | Chapter 5 | This chapter |
|---|---|---|
| The 49 numbers | `double`s, frozen | Leaf `Value`s, moved by every step |
| Fetched cards | **Clones:** so nothing could touch the binder | **The real cards:** blame must reach the binder |
| Logits | Computed, used, forgotten | Computed, and remembered by the trail |
| The loss | A verdict with no way back | The receipt the audit starts from |

The clone reversal deserves a beat. Chapter 5's look-up cloned each fetched card as a *protection*: the forward pass must not alter the model. This week the joined row holds the card `Value`s **themselves**, because if it held copies, `backward` would deliver blame to the copies, and the real cards would never learn. Protection has not been abandoned; it moved. Forward evaluation still writes nothing (the Tester still proves a hundred forecasts move no parameter): receipts are *created*, parameters are only *read*. And when the same token sits at two context positions, the same card `Value` sits at two row positions, one mailbox, two future envelopes.

## <font color="#388bfd">The Loss, Written for the Audit</font>

Chapter 4's grade was $-\ln(p_{\text{target}})$, computed through softmax, and softmax divides, an operation your engine does not have. Algebra dissolves the problem. Start from what the grade *is* and push the logarithm through:

$$L = -\ln\!\left(\frac{e^{z_t - m}}{\sum_j e^{z_j - m}}\right) = \ln\!\Big(\sum_j e^{z_j - m}\Big) - (z_t - m)$$

| Symbol | What it is |
|---|---|
| $z_j$ | token $j$'s unrestricted score: a `Value` with a paper trail |
| $z_t$ | the score belonging to the true next token |
| $m$ | the largest score, subtracted from all of them: Chapter 4's overflow shield, which provably changes no share |
| $\ln \sum e^{(\cdot)}$ | the natural logarithm of the summed exponentials: built from `exponential`, `add`, `naturalLog` |

The division is gone: the grade is the natural log of a sum of exponentials, minus the target's shifted score, every piece an operation you built on the first day of this lesson. One bookkeeping subtlety (TODO 10): $m$ is found with a plain `double` loop and wrapped as a **constant leaf**. It is a shield, not an ingredient: Chapter 4 proved the shift changes nothing, so its blame is simply never read. The referee will confirm the gradients come out exactly right anyway.

Run it on the featured flashcard: context `pineapple pizza pineapple`, truth `pizza`. The receipts reproduce Chapter 5 to the last digit: scores $[1.5504, -1.6160, -1.1503]$, loss $0.1037$. Same numbers, one difference: these remember where they came from.

Here is each piece of the formula on that flashcard, with its name in the starter code. The three tokens are in the order pizza, pineapple, pepperoni:

| Piece of the formula | On the featured flashcard | In the starter code |
|---|---|---|
| $z_j$: the three scores | $1.5504$, $-1.6160$, $-1.1503$ | `scoreValues` |
| $m$: the largest score | $1.5504$ | `maxShift` |
| $z_j - m$: each score after the shift | $0$, $-3.1664$, $-2.7007$ | `shifted` |
| $e^{z_j - m}$: $e$ raised to each shifted score | $1.0000$, $0.0422$, $0.0672$ | one `exponential` receipt each |
| $\sum_j e^{z_j - m}$: those three added up | $1.1093$ before rounding | `sumOfExponentials` |
| $z_t - m$: the truth's shifted score | $0$, because the truth is `pizza` | `shifted[targetToken]` |
| $L$: the loss | $\ln(1.1093) - 0 = 0.1037$ | the `Value` that `lossValueFromScores` returns |

**Worksheet:** to see if you understand the rebuilt network and the rewritten loss, do [questions 6.23 to 6.25](WORKSHEET.md).

## <font color="#388bfd">One Backward Through the Whole Machine</font>

Now audit that flashcard's loss and read the gradients layer by layer: every number below is machine-verified, and the Tester reproduces each one.

**At the scores.** The three score receipts, in the order pizza, pineapple, pepperoni, read:

```text
forecast (from Chapter 5):   [ 0.9015,  0.0380,  0.0605 ]     truth: pizza
one-hot row for the truth:   [ 1,       0,       0      ]
score blame after backward:  [-0.0985,  0.0380,  0.0605 ]
```

Look hard at that last row: it is the forecast **minus one-hot**. Chapter 4's "almost insultingly simple" shortcut (the formula you took on referee'd faith) just *fell out* of six local rules and a reverse walk. It was never a special trick: it is what the chain rule computes for softmax-plus-cross-entropy. Chapter 4's machine needed only this first step of backpropagation, because its logits *were* its parameters. This machine keeps going.

**Through the output layer.** Each gated hidden value collects blame from all three scores, scaled by its output weights. Chapter 5's frozen weights carry unit 3's value into the three scores with weights $0.53$, $-0.84$, and $-0.18$, so for unit 3: $(-0.0985)(0.53) + (0.0380)(-0.84) + (0.0605)(-0.18) = -0.0950$. Each output weight's blame is one product: its score's blame times the other ingredient, the gated value it multiplied. Unit 3's gated value on this flashcard is $1.8724$, so for the weight from unit 3 into pizza's score: $(-0.0985)(1.8724) = -0.1845$. And each output bias's blame *is* its score's blame (the bias enters through an add, sensitivity 1). The blame on all four gated hidden values, unit 0 first:

```text
gated hidden blame:   [ 0.0321,  0.1271, -0.0448, -0.0950 ]
```

**Through the gate.** Units 0 and 1 were silenced on this forecast: their weighted sums $z$ were $-0.1817$ and $-1.1491$, both below $0$. They *received* blame ($0.0321$ and $0.1271$), and the gate returns it to sender:

```text
hidden-sum blame:     [ 0.0,     0.0,    -0.0448, -0.0950 ]
```

**Through the hidden layer, into the joined row.** Each joined slot collects from the awake units only, units 2 and 3, each scaled by the weight that unit puts on the slot. Those weights are $-0.48$ and $0.26$ on slot 0, and $0.39$ and $0.41$ on slot 4. Slot 0: $(-0.0448)(-0.48) + (-0.0950)(0.26) = -0.0032$; slot 4: $(-0.0448)(0.39) + (-0.0950)(0.41) = -0.0564$.

```text
joined-row blame:     [-0.0032, -0.0014,  0.0594, -0.1120, -0.0564, -0.0430 ]
                        └─ pineapple ─┘   └── pizza ───┘   └─ pineapple ─┘
```

**Into the binder: the cliffhanger resolves.** Chapter 5 left you with a puzzle: how is credit split when a card is used twice in the same row? The answer costs nothing: pineapple's card `Value` sits at *both* positions, so `+=` delivers both envelopes to the same mailbox:

```text
pineapple slot 0:   -0.0032  +  -0.0564   =  -0.0597
pineapple slot 1:   -0.0014  +  -0.0430   =  -0.0444
pizza's card:       [ 0.0594, -0.1120 ]
pepperoni's card:   [ 0.0,     0.0    ]      not consulted -> no blame
```

**The referee confirms it.** Chapter 4's wiggle experiment, too slow to train with, is the perfect judge: nudge pineapple's slot 0 by $\pm 10^{-5}$, recompute the loss both ways, form the finite difference, and compare it with what `backward` wrote. That comparison is Chapter 4's **gradient check**:

```text
wiggle says:    -0.059654
backward says:  -0.059654       agreement to six decimal places
```

**Worksheet:** to see if you understand one backward pass through the whole network, do [questions 6.26 to 6.33](WORKSHEET.md).

## <font color="#388bfd">The Nudge Returns</font>

The audit fills every parameter's `gradient`; the nudge is Chapter 4's, verbatim. Take pineapple's slot 0, which holds $0.38$ in the frozen binder, and stride downhill:

```text
pineapple slot 0, blamed -0.0597 by that one flashcard, stride 0.5:
    0.38 - 0.5 * (-0.0597)  =  0.4098        raised, because raising it lowers the loss
```

One flashcard should not steer alone, and Chapter 4's bucket taught you the fix: grade many, average, step once. This week the bucket dissolves into the graph itself (TODO 11): grade **every** flashcard (the 122-token training history holds 119 of them, as Chapter 5 counted), chain the 119 losses with `add`, multiply by $\tfrac{1}{119}$. That is one receipt for the whole history's average loss. Audit that single receipt and every parameter receives its averaged blame in one pass. Then one training step is the full lifecycle in order (TODO 13):

```text
zeroGradients()                                Reset    - wipe all 49 mailboxes
averageLoss = averageLossValue(training)       Forecast
                                               + Grade  - one graph, 119 flashcards
averageLoss.backward()                         Measure  - one audit, all 49 blames
for each parameter:                            Nudge    - one stride downhill
    setNumber(number - learningRate * gradient)
```

Because every step grades the whole deck, this is **full-batch** gradient descent. Chapter 4's *stochastic* version drew random handfuls because its deck-of-decks was conceptually huge; this deck is 119 cards, so you can afford the whole thing, and determinism comes free.

## <font color="#388bfd">The Training Run</font>

Resume from the frozen weights (the exact place the offline run stopped) at Chapter 4's stride, $0.5$. The first three steps: $0.3957 \rightarrow 0.3754 \rightarrow 0.3621 \rightarrow 0.3531$. Then the trace, reported every ten steps (`java Trainer` prints exactly this):

```text
step,training loss,validation loss
0,0.3957,0.4013
10,0.3301,0.3345
20,0.3233,0.3275
30,0.3210,0.3252
40,0.3200,0.3241
50,0.3194,0.3235
60,0.3190,0.3231
70,0.3187,0.3229
80,0.3185,0.3227
90,0.3184,0.3225
100,0.3183,0.3224
110,0.3182,0.3223
120,0.3181,0.3222
```

Savor step 10: $0.3301$, one ten-thousandth *above* the table's $0.3300$. The very next step crosses, at $0.3289$. The gap Chapter 5 could only stare at closes in eleven steps of the loop you built, and the leaderboard resolves:

```text
uniform / nearly empty anything:   1.0986  = ln 3
Chapter 5's frozen network:        0.3957 training,  0.4013 validation
Chapter 4's trained table:         0.3300 training,  0.3311 validation
this network, 120 steps later:     0.3181 training,  0.3222 validation
the data's own floor:              about 0.3174
```

Both of Chapter 5's honest readings paid off. The gap above the table really was unfinished training, and you finished it. And the floor really belongs to the data, not the machine: the network now sits essentially *on* it, tying what a perfect counting table that reads three tokens back could do on this history. The last $0.0007$ is not worth chasing: the mixture after `pizza` is genuinely 40-versus-20, and no machine can outpredict honest uncertainty.

The training also moved the binder, and the punchlines survived: after 120 steps the after-`pizza` forecast (for pizza, pineapple, pepperoni in that order) is $[0.0004, 0.6608, 0.3388]$, hugging the counted $[0, 0.667, 0.333]$ tighter than the frozen model's $[0.0366, 0.6428, 0.3206]$, with `pizza pizza` driven near zero but never *to* zero. The cousins are still cousins: topping cards $0.49$ apart while pizza's card sits $2.28$ and $1.86$ away.

**Worksheet:** to see if you understand the training step and the training run, do [questions 6.34 to 6.40](WORKSHEET.md).

## <font color="#388bfd">Punchline: You Reproduce the Oracle</font>

Chapter 5's weights "arrived pre-trained: gradient descent was run on this same order history ahead of time." That sentence has been load-bearing for a week, and you can now delete the mystery from it. A source whose answers you must accept without seeing how it got them is called an oracle, and until today that offline run was one. The fixtures include the **fresh start**: the exact 49 numbers the offline run began from (printed as literals, because they were drawn in Python, whose random number generator differs from Java's). From there:

```text
fresh start:                  training loss 1.3626
10 full-batch steps at 0.5:   training loss 0.3958
round to two decimals:        Chapter 5's frozen fixture, exactly
largest gap to any frozen number: 0.004952, inside the 0.005 rounding bound
```

There was never an oracle. There was this loop, run ten times, a week before you built it. Note the fresh start's loss: $1.3626$, *worse* than the empty network's $1.0986$ anchor. Random weights at this scale make confidently wrong guesses, and confidence costs more than ignorance. Ten steps fixed that too.

## <font color="#388bfd">Why the Starting Dials Are Random</font>

The run that produced Chapter 5's weights began from 49 random numbers. That was a requirement, not a convenience. Train the same network three times, changing only the numbers the dials hold before the first step. Every run grades every flashcard, at learning rate $0.5$, for 300 steps. The second history is Chapter 5's **alternating kitchen**, where the toppings take turns and the answer sits two tokens back.

| Starting dials | Loss on the order history | Loss on the alternating kitchen | Inside the hidden layer |
|---|---:|---:|---|
| Random (eight different draws) | $0.3176$ to $0.3265$ | five draws: $0.0003$ to $0.0060$. Three draws: about $0.349$ | four different neurons |
| Every card slot and weight $0.5$ | $0.3225$ | $0.3486$ | four neurons that are still one neuron |
| Every dial $0$ | $1.0106$ | $1.0367$ | only 3 of the 49 dials ever received blame |

Read each row through the audit you just built:

- **All zero: the blame has nowhere to go.** Every hidden neuron outputs $0$, so each output weight's blame is a score's blame times $0$. Every output weight is $0$, so no blame passes back to the hidden layer either. Only the three output biases move, and all the machine can learn is how common each token is.
- **All the same: the blame arrives, identically.** The four hidden neurons start as copies. They read the same row, compute the same value, and receive the same blame, so the same nudge keeps them copies. After 300 steps the network still holds one hidden neuron, written four times.
- **Random: every dial gets its own blame.** Different starting numbers write different receipts, so each neuron is nudged its own way and can take on its own job.

**Blame is exact bookkeeping, so dials that start identical stay identical.** Random starting numbers are how the machine tells its own neurons apart.

On the order history one neuron's worth of work is nearly enough, so the copies lose almost nothing there. The alternating kitchen needs more, and there the copies stop at $0.3486$ while the best random draw reaches $0.0003$.

Random is necessary, and it is not sufficient. On the alternating kitchen, three of the eight random draws also stall near $0.349$, close to the $0.344$ that a table reading one token back reaches on the same flashcards. Where training starts changes where it ends, which is why later chapters report every result over several starts instead of one.

[Three Starts](https://harvard-westlake.github.io/Topics/MiniGPT/ScalarAutograd/demos/three-starts.html) ([source](demos/three-starts.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Three Starts</strong></summary>

*Concept: Train the same network from three different sets of starting dials and find out why the starting numbers are random on purpose.*

![Three panels, one for each start. In the random panel four hidden neurons are drawn in four different colors and the loss line falls to the bottom. In the all the same panel the four neurons are the same color, labeled still one neuron, and the loss line stops partway down. In the all zero panel the four neurons are dark, labeled 3 of 49 dials blamed, and the loss line stays flat near the top.](assets/three-starts.svg)

## Task

1. Open [Three Starts](https://harvard-westlake.github.io/Topics/MiniGPT/ScalarAutograd/demos/three-starts.html). Before you press anything, predict which of the three starts ends with the lowest loss and which one never moves.
2. Press **Play**. Record the final loss for each of the three starts.
3. In Step 2, compare the four hidden neurons inside each start. Record how many different neurons each start ended with, and how many of the 49 dials received blame on the last step.
4. Press **New random start** until you find a random start that stalls. Record its final loss next to the loss of a random start that did not stall.
5. Switch the history to **The order history** and press **Play**. Write one sentence on why the all-the-same start loses so little here and so much on the alternating kitchen.

*(Standalone file: [activities/01-three-starts.md](activities/01-three-starts.md))*

</details>

**Worksheet:** to see if you understand the reproduced weights and the starting dials, do [questions 6.41 to 6.44](WORKSHEET.md).

## <font color="#388bfd">Punchline: The Drumbeat</font>

Nothing in the engine knows about pizza. Hand the trained machinery a different world (the drumbeat history `0, 1, 2, 0, 1, 2, ...`) and retrain the frozen network on it:

```text
drumbeat loss before:            2.0522
after 50 steps at stride 0.5:    0.0029      forecast after [0,1,2]: 99.7% token 0
pizzeria training loss, now:     3.7264
```

Two lessons in three lines. First, the drumbeat has **no mixture** (every context has exactly one continuation), so its floor is zero, and gradient descent drives the loss almost all the way there. That is learning a rule, not memorizing a list that would fail on cases it never saw: the drumbeat has only three contexts, all three were in training, and each one always continues the same way. The 0.3174 floor was never the machine's limit; it was the pizzeria's. Second, the pizzeria is *gone*: the same shared machinery that let every flashcard teach every forecast means new training overwrites old skill. The standard name is **catastrophic forgetting**, and it is the dark twin of the sharing Chapter 5 celebrated. You will meet it again at archive scale.

**Worksheet:** to see if you understand the drumbeat and what it cost, do [questions 6.45 to 6.47](WORKSHEET.md).

## <font color="#388bfd">What Is Read, What Is Written</font>

The week's discipline in one table: the receipts' fates, and who may touch what:

| Thing | Created when | Written by | Fate |
|---|---|---|---|
| The 49 parameter `Value`s | Once, at construction | `backward` (`gradient`, `+=`), `zeroGradients` (`gradient`, to 0), the Nudge (`number`) | **Persist:** the only survivors between steps |
| Scratch receipts (scores, exponentials, sums, the loss) | Fresh, every forecast and every step | `backward` writes their `gradient` during the audit | Created, audited at most once, discarded |
| The constant leaves (`maxShift`, $\tfrac{1}{119}$) | Fresh, inside the loss | `backward` writes blame they never spend | Bookkeeping: discarded with the graph |
| Forward `number`s of computed receipts | At creation, exactly once | Nobody: `setNumber` refuses non-leaves | The audit reads the forward pass; it never redoes it |

Who reads and who writes, method by method:

| Method | Stage | State |
|---|---|---|
| `add`, `multiply`, `subtract`, `rectify`, `exponential`, `naturalLog` | Forecast / Grade | **Create** one new receipt each; read ingredient numbers; change nothing that exists |
| `topologicalOrder` | Measure, step 1 | Reads the graph; creates a list; changes nothing |
| `backward` | Measure, step 2 | **Writes `gradient`** on every receipt in the graph: always `+=` |
| `zeroGradient`, called on every parameter by the network's `zeroGradients` | Reset | Writes `gradient` back to $0.0$ |
| `setNumber` | Nudge | The only writer of `number`, and only on a leaf |

**Worksheet:** to see if you understand what persists and who may write what, do [questions 6.48 and 6.49](WORKSHEET.md).

## <font color="#388bfd">What You Are Given</font>

The starter code is in [starter/](starter/): five files. Three contain TODOs; the rest are complete:

| File | Status | Role |
|---|---|---|
| [Value.java](starter/Value.java) | **TODO 1–7** | The receipt: six operations, the audit order, and `backward` (`add` is provided as the worked example) |
| [TrainableFeatureNetwork.java](starter/TrainableFeatureNetwork.java) | **TODO 8–12** | Chapter 5's pipeline rebuilt from receipts, the auditable loss, and the Reset |
| [Trainer.java](starter/Trainer.java) | **TODO 13–14** | One full-batch step, the training loop, and the provided experiment bench |
| [AutogradFixtures.java](starter/AutogradFixtures.java) | Complete | The frozen start, the fresh offline start, both histories, and the drumbeat |
| [Ch6_ScalarAutograd_Tester.java](starter/Ch6_ScalarAutograd_Tester.java) | Complete | Reproduces every worked number on this page, runs the required tests, prints the punchlines |

Implement the TODOs in order, rerunning `Ch6_ScalarAutograd_Tester` after each: unimplemented stages report as `TODO`, not `FAIL`:

1. `multiply`: the crossover rule, where each ingredient's sensitivity is the other ingredient (Day 1 of 2)
2. `subtract`: addition's twin, one sign flipped (Day 1 of 2)
3. `rectify`: the gate's blame policy, all of it or none of it (Day 1 of 2)
4. `exponential`: the receipt whose result is its own sensitivity (Day 1 of 2)
5. `naturalLog`: sensitivity $1/x$, and a loud refusal below zero (Day 1 of 2)
6. `topologicalOrder`: every ingredient before its dish, each receipt listed once (Day 1 of 2)
7. `backward`: seed 1, walk in reverse, `+=` through every door (Day 1 of 2)
8. `weighAndAddValues`: Chapter 5's layer loop, third notation (Day 2 of 2)
9. `unrestrictedScoreValues`: fetch (no clones!), join, mix, gate, score (Day 2 of 2)
10. `lossValueFromScores`: the grade as $\ln \sum e - $ target, ready for audit (Day 2 of 2)
11. `averageLossValue`: one graph for the whole history; the bucket, dissolved (Day 2 of 2)
12. `zeroGradients`: the Reset, which wipes all 49 mailboxes (Day 2 of 2)
13. `gradientDescentStep`: the full lifecycle of Reset, Grade, Measure, Nudge (Day 2 of 2)
14. the loop in `train`: learning is nothing else (Day 2 of 2)

## <font color="#388bfd">Evidence Checkpoint</font>

Six observations your finished code must produce:

1. **Every hand trace reproduces.** First trace $4 / 2 / 1$ (the blames for $a$, $b$, and $c$); practice graph $6 / 4 / 2$ (for $w$, $x$, and $b$) with the silenced variant all zeros; the diamond of worksheet question 6.20, $21 / 16$ (for $a$ and $b$).
2. **The referee is satisfied twice.** The Tester's composite graph chains all six operations over three leaves, and its three audits match the wiggle to $10^{-6}$. Three network parameters also match on the featured flashcard: worst gap printed near $10^{-11}$.
3. **The shortcut is rediscovered.** Score blames $[-0.0985, 0.0380, 0.0605]$, equal to forecast minus one-hot to $10^{-9}$.
4. **Blame reaches the binder correctly.** Pineapple $[-0.0597, -0.0444]$: two envelopes, added; pepperoni exactly $[0, 0]$; one full-batch step moves $0.3957 \rightarrow 0.3754$.
5. **The gap closes.** The 120-step trace lands at $0.3181 / 0.3222$: past the table's $0.3300 / 0.3311$ on both histories, at the $0.3174$ floor.
6. **The oracle and the drumbeat.** Ten steps from the fresh start ($1.3626$) land at $0.3958$, within $0.005$ of every frozen number; fifty drumbeat steps reach $0.0029$ while the pizzeria decays to $3.7264$.

## <font color="#388bfd">Required Tests</font>

`Ch6_ScalarAutograd_Tester` covers all of these. Confirm every one reports `PASS`:

- Each operation mints a new receipt with the right number, touches no ingredient, and assigns no blame at creation; `naturalLog` refuses zero and negatives; the gate is closed at exactly zero.
- A computed receipt refuses `setNumber`: only leaves may be nudged.
- `topologicalOrder` lists every receipt exactly once, ingredients always first, the audited receipt last, on the first trace and on the diamond.
- `backward` reproduces the first trace ($4/2/1$, seed exactly $1$), the reused leaf ($a \cdot a$ with $a = 3$, where two envelopes of $3$ add to $6$), the practice graph ($6/4/2$), the silenced variant (all exactly $0.0$), and the diamond ($21/16$), and moves no forward number.
- A second audit of the same graph corrupts ($21 \rightarrow 63$); a second *fresh* graph without Reset accumulates ($-0.0597 \rightarrow -0.1193$); Reset restores.
- The wiggle referee agrees with the audit to $10^{-6}$ on the composite graph and on three network parameters.
- The rebuilt pipeline reproduces Chapter 5's every number: scores, forecast, both losses, the $0.3957 / 0.4013$ report card, and a hundred forecasts move no parameter.
- Score blames equal forecast minus one-hot; the binder receives $[-0.0597, -0.0444]$ / $[0.0594, -0.1120]$ / exactly zero.
- One step reports the loss it stood on ($0.3957$) and lands at $0.3754 / 0.3806$; thirty steps land at $0.3210 / 0.3252$, past the table.
- Ten steps from the fresh start land within rounding of every frozen number; the drumbeat is learned below $0.005$ while the pizzeria is forgotten; short contexts, bad tokens, and flashcard-less histories are refused.

## <font color="#388bfd">Worksheet Answers - Part 1</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**The setup**

1. **6.1:** Chapter 5's frozen weights; every flashcard in the training history; only the 49 parameters.
2. **6.2:** Chapter 5: forecast on, grade on, measure off, nudge off. This chapter: all four on.

**The dead end, receipts, and the six sensitivities**

1. **6.3:** no. A receipt knows nothing about the loss or about what happens to its result later. It holds its result, its ingredients, and one sensitivity for each ingredient.
2. **6.4:** $2 \times 49 = 98$ runs, and $2 \times 42{,}000 = 84{,}000$ runs. The promise: one forward pass plus one backward pass gives the exact slope for every parameter at once.
3. **6.5:** $x + y$: $1$ and $1$. $x - y$: $1$ and $-1$. $x \cdot y$: $y$ and $x$, the other ingredient each time. The gate: $1$ above 0, and $0$ at 0 or below. $e^{x}$: the result itself. $\ln(x)$: $1 / x$.
4. **6.6:** result $-10$; sensitivity $5$ for $u$ and $-2$ for $v$: each ingredient's sensitivity is the *other* ingredient.
5. **6.7:** $1$ at $z = 3$; $0$ at $z = -3$; $0$ at exactly $z = 0$: this course's gate is closed at zero.
6. **6.8:** result $-3$; sensitivities $1$ for $u$, $-1$ for $v$. Blame $-2$ delivers $-2 \cdot 1 = -2$ to $u$ and $-2 \cdot (-1) = +2$ to $v$.
7. **6.9:** $e^0 = 1$ with sensitivity $1$ (the result itself); $\ln 2 = 0.6931$ with sensitivity $1/2 = 0.5$.

**The chain rule and the first trace**

1. **6.10:** $c = 6$ and $L = 8$. No, 4 is not a new value for $a$. It is a slope: raise $a$ a little and $L$ rises four times as fast.
2. **6.11:** multiply; add; the chain rule; gradient accumulation.
3. **6.12:** through $c$: $3$ entering $c$, then $1$ entering $L$, so $3 \cdot 1 = 3$ is delivered. Direct: $1$ entering $L$, so $1$ is delivered. Total $3 + 1 = 4$. For $b$: $2 \times 1 = 2$.
4. **6.13:** $c = 6.03$ and $L = 8.04$. $L$ moved by $0.04$, so the rate is $4$.
5. **6.14:** $c = 8$, $L = 12$. The blame for $a$ is $2 + 1 = 3$: the path through $c$ delivers $2$ and the direct path delivers $1$. The blame for $b$ is $4$.

**The receipt as an object, and the practice graph**

1. **6.15:** `a` and `b` are the leaves. The line writes two new receipts, one for `multiply` and one for `add`. No: an operation reads its ingredients and changes nothing that already exists.
2. **6.16:** forward numbers: $L = 1$, $a = 1$, $z = 1$, product $6$. Blame: $2$ for $a$, $2$ for $z$, $2$ for the product, $2$ for $b$, $2 \cdot 3 = 6$ for $w$, and $2 \cdot 2 = 4$ for $x$. $L = a \cdot a$ uses $a$ twice, so $a$ receives two envelopes of $1$ each, and they add to $2$.
3. **6.17:** product $2$, $z = -3$, gate closed: $a = 0$, $L = 0$. The audit reaches the gate, meets sensitivity $0$, and delivers exactly $0.0$ to $w$, $x$, and $b$: a silenced unit takes no blame.

**The audit order and `backward`**

1. **6.18:** every receipt that used it must have reported, so its own blame is complete. Every receipt in a newly built graph holds gradient 0.
2. **6.19:** valid; valid; not valid, because $c$ is listed before its ingredient $b$; not valid, because $L$ is listed before its ingredients. The audit walks a valid list in reverse, from the last receipt back to the first.
3. **6.20:** forward: $s = 5$, $p = 6$, $L = 30$. The blame for $s$ is $6$ and the blame for $p$ is $5$. Then $a$ collects $6 \cdot 1 + 5 \cdot 3 = 6 + 15 = 21$, and $b$ collects $6 \cdot 1 + 5 \cdot 2 = 6 + 10 = 16$.
4. **6.21:** $63$. The `+` in `+=`: interior receipts still held their first-audit blame ($6$ and $5$), so the second audit compounded them instead of starting clean. One audit per graph.
5. **6.22:** `localDerivative * receipt.gradient` is the chain rule: multiply along the path. The `+=` is gradient accumulation: add across paths. With `=`, the second envelope from $L$ would replace the first, and the blame for $a$ would read $1$ instead of $2$.

**The network rebuilt, and the loss written for the audit**

1. **6.23:** the real card `Value`. With copies, `backward` would deliver blame to the copies and the real cards would never learn. Yes: a forecast creates receipts and only reads the parameters.
2. **6.24:** the largest score is $1.5504$. After subtracting it: $0$, $-3.1664$, $-2.7007$. After raising $e$ to each: $1.0000$, $0.0422$, $0.0672$. The natural logarithm of $1.1093$ is $0.1037$, and the truth's entry in the middle row is $0$, so $L = 0.1037 - 0 = 0.1037$.
3. **6.25:** it is Chapter 4's overflow shield: it keeps the exponentials from growing too large to store, and it changes no share. No, its blame is never read.

**One backward through the whole machine**

1. **6.26:** no. It reads the numbers and sensitivities that the receipts wrote during the forward pass.
2. **6.27:** one-hot row: $1, 0, 0$. Score blame: $-0.0985, 0.0380, 0.0605$. Chapter 4.
3. **6.28:** $0$ and $0$. Both units were silenced on this forecast, so the gate's sensitivity is $0$ and the blame is returned to sender.
4. **6.29:** $-0.0014 + (-0.0430) = -0.0444$, added by the `+` in `+=`. Pepperoni's card was not consulted on this flashcard, so no blame reaches it.
5. **6.30:** forecast minus one-hot with truth token 1: $[0.9526, -0.9526]$.
6. **6.31:** $0.9526 \cdot 1 + (-0.9526) \cdot (-1) = 1.9051$; the gate is awake at $z = 1.5$, so all $1.9051$ passes through. The answers to 6.31 to 6.33 were computed before rounding, so your last digit may differ by one.
7. **6.32:** joined row was $[-1, 2]$: slot 0 blame $1.9051 \cdot (-1) = -1.9051$; slot 1 blame $1.9051 \cdot 2 = 3.8103$; bias blame $1.9051$.
8. **6.33:** card 1 (position 0): $1.9051 \cdot 0.5 = 0.9526$. Card 0 (position 1): $1.9051 \cdot 1 = 1.9051$. With the context $[1, 1]$ the joined row is $[-1, -1]$, so $z = 0.5 \cdot (-1) + 1 \cdot (-1) = -1.5$, the gate closes, and card 1's total is exactly $0$. Card 1 does receive two envelopes, one per position, and they add, but a closed gate sends $0$ down both. If you wrote $0.9526 + 1.9051 = 2.8577$, you used the right rule (two envelopes, one mailbox) on envelopes that belong to the context $[1, 0]$.

**The nudge returns, and the training run**

1. **6.34:** the average loss over the whole training history. All 119 flashcards went into it.
2. **6.35:** Reset: set all 49 gradients back to 0. Forecast and Grade: build one graph that ends in the average loss of all 119 flashcards. Measure: one `backward` on that receipt gives all 49 blames. Nudge: move every parameter one stride downhill, to `number - learningRate * gradient`.
3. **6.36:** $0.38 - 0.5 \cdot (-0.0597) = 0.4098$: raised. Negative blame means the loss *falls* as the parameter rises, and the nudge subtracts the gradient, so it strides toward lower loss.
4. **6.37:** Monday's blame is still in the mailbox, so Tuesday's is added to it. When Tuesday's audit also delivers $-0.0597$, the mailbox reads $-0.1193$, which is the unrounded $-0.059654$ twice. Tuesday's nudge strides down a two-day phantom slope that belongs to no single step.
5. **6.38:** full batch. Chapter 4 drew random flashcards, so the draw order needed a seed; this chapter grades all 119 flashcards every step: there is nothing left to draw.
6. **6.39:** not yet: $0.3301$ is one ten-thousandth above $0.3300$. Step 11 crosses, at $0.3289$.
7. **6.40:** no. The floor belongs to the data, not the machine: the mixture after `pizza` is honestly 40-versus-20, and no machine can outpredict that. The last $0.0007$ is not worth chasing.

**The oracle and the starting dials**

1. **6.41:** only the numbers the dials hold before the first step. Kept the same, any two of: the network, the flashcards (every run grades all of them), the learning rate of $0.5$, and the 300 steps.
2. **6.42:** Chapter 5's frozen weights, exactly. Rounding to two decimals moves a number by at most $0.005$, so a run that truly produced those weights has to sit within $0.005$ of every one of them.
3. **6.43:** random: four different neurons, because different starting numbers write different receipts, so each neuron gets its own blame. Every card slot and weight $0.5$: four neurons that are still one neuron, because copies receive the same blame and the same nudge keeps them copies. Every dial $0$: neurons that never moved, because blame headed for them was multiplied by $0$, and only the 3 output biases ever received any.
4. **6.44:** no. On the alternating kitchen, three of the eight random draws stalled near $0.349$, while the other five reached $0.0003$ to $0.0060$. Where training starts changes where it ends.

**The drumbeat**

1. **6.45:** nothing was changed inside the engine. Only the history changed: the drumbeat in place of the pizzeria's orders.
2. **6.46:** `0, 1, 2` is followed by 0, `1, 2, 0` by 1, and `2, 0, 1` by 2. Every drumbeat context has exactly one continuation, so there is no mixture. The pizzeria has honest mixtures, such as the 40-versus-20 split after `pizza`.
3. **6.47:** catastrophic forgetting. Forecasts for both histories run through the same shared cards and weights. The drumbeat steps moved those numbers to suit the drumbeat, which overwrote what the pizzeria skill was stored in.

**What is read, what is written**

1. **6.48:** `setNumber`, and only on a leaf. `backward`, always with `+=`, and `zeroGradient`, which sets it back to 0 and is called on every parameter by the network's `zeroGradients`.
2. **6.49:** persists; discarded; discarded; discarded. The 49 parameters are the only survivors.

## <font color="#388bfd">Misconception Checkpoint</font>

> **Misconception:** backpropagation is not a second, smarter intelligence inspecting the network. It is two small rules (multiply along a path, add across paths) applied by bookkeeping to receipts the forward pass already wrote.

> **Misconception:** a gradient is not the new value for a parameter. It is a slope: which direction the loss responds, and how steeply. The stride length is a separate decision: Chapter 4's learning-rate lesson survives intact.

More traps worth defusing now:

| If you catch yourself thinking… | Remember |
|---|---|
| "`backward` re-runs the pipeline in reverse." | It never recomputes anything. It reads receipts written during the forward pass; every forward `number` is untouched: the Tester checks. |
| "Blame $0$ means the parameter is useless." | It means the loss is locally flat with respect to it *for this graph*. Pepperoni's card drew zero because this flashcard never consulted it; the next flashcard may blame it plenty. |
| "`=` instead of `+=` is close enough." | A card used twice loses an envelope: one delivery erases the other, silently. The practice graph's $a$ row and pineapple's $-0.0597$ both exist to catch exactly this. |
| "Audit twice for double confirmation." | Same graph, second audit: interior blame compounds, and the diamond's $21$ becomes $63$. One audit per graph; fresh graph per step. |
| "The `maxShift` needs blame too." | It is a shield, not an ingredient. Chapter 4 proved the shift changes no share; wrapping it as a constant leaf whose blame is never read leaves every real gradient exact: the referee confirms. |
| "Look-up should clone, like Chapter 5." | Then blame would land on the copies and the binder would never learn. The discipline moved: snapshots for printing, real `Value`s for computing. |
| "Training should feel random, like Chapter 4." | Full batch grades the same 119 flashcards every step. No seed, no draws: the trace reproduces digit for digit on any machine. |
| "$0.3181$ means undertrained: keep pushing toward zero." | The floor $0.3174$ belongs to the data: the mixture after `pizza` is honestly 40-versus-20. Only a mixture-free history (the drumbeat) can be driven toward zero. |
| "The drumbeat run improved the machine." | It overwrote it: the pizzeria's loss went $0.3957 \rightarrow 3.7264$. Shared machinery means new training moves *everything*: sharing's dark twin, catastrophic forgetting. |

## <font color="#388bfd">Optional Extensions</font>

1. **Hyperbolic tangent:** add `tanh` with local derivative $1 - \tanh^2(x)$, and referee it with the wiggle.
2. **Sigmoid:** add $\sigma(x) = 1/(1 + e^{-x})$ with local derivative $\sigma(1 - \sigma)$; note that, like `exponential`, its result feeds its own sensitivity.
3. **Divide and power:** add the two operations this chapter dodged, then rewrite the loss the Chapter 4 way ($-\ln$ of an explicit softmax share) and show both forms produce identical gradients.
4. **Graph exporter:** walk `topologicalOrder` and print the featured flashcard's graph in Graphviz DOT format: every receipt, every door, every sensitivity.
5. **Receipt counter:** instrument `Value` creation and count receipts per full-batch step. Estimate the count for the final course model's roughly 42,000 parameters, and feel exactly why Chapter 8 exists.
6. **The learning-rate bench, network edition:** rerun Chapter 4's experiment (strides $0.01$, $0.5$, $20$) on this network and describe what each trace does.
7. **Find the stumble:** train well past 120 steps, reporting every 10. The stride tuned for the start eventually becomes slightly too long near the floor; find a stumble in your trace and explain it with Chapter 4's learning-rate vocabulary.

---

The model now learns, genuinely, end to end, from its own mistakes. `Value` earned that: every hand trace agreed with the wiggle referee, the shortcut from Chapter 4 fell out of six local rules for free, and the training run walked straight past the table onto the data's own floor. Nothing in the engine knows what it is auditing, so the next chapter points it at something new: Chapter 3's spotlight, with its matching rule made of dials. The same six receipts will teach it where to look.

After that comes the bill. Every add, every multiply, every gate mints a Java object, and a single full-batch step over 119 flashcards writes tens of thousands of receipts that Java's garbage collector, the part of Java that frees objects nothing uses any more, must then sweep up before the next step can begin. On the pizzeria this is invisible. On an archive of millions of token positions and the final course model's roughly 42,000 parameters, the machine would spend nearly all of its time on its own paperwork. This engine is a glass box: every step it takes can be read off a receipt. It does not get thrown away: it becomes the correctness reference. Chapter 8 performs this exact same mathematics on flat primitive arrays, with explicit backward formulas standing in for the receipts, and proves the fast engine right by checking it, number for number, against this one.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Audit a small graph by hand: multiply sensitivities along each path and add the blame where paths meet.
- [ ] Run one full training step (reset, forecast, grade, audit, nudge) and read the loss trace against the table and the floor.
- [ ] Explain why dials that start identical stay identical, and why the starting dials are random.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Invent your own 49 starting numbers, train for 120 steps, and compare where your run ends with the run from the lesson's own starting numbers.

---

[Assignment](ASSIGNMENT.md)

← [From Exact Symbols to Features](../ObjectNetwork/) | Next: [Learning What to Look For](../SingleHeadAttention/)
