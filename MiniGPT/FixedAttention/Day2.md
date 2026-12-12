<div align="center">

# The Hand-Built Spotlight - Day 2 of 2

*<font color="#8b949e">A score decides how much to read from a position. A separate calculation guesses what comes next.</font>*

</div>

---

Two cooks hand you their last slip. Each says **What topping goes on Order A?** One cook needs pineapple. The other needs pepperoni.

Can you write a method that always gets this right if its only argument is the last slip?

Yesterday you built a way to bring information from an earlier slip into the calculation at the last one. Today we will let arithmetic decide how much comes from each slip. Then we will use the result to make a prediction and see what happens when the cook changes the order.

## <font color="#388bfd">1. Can arithmetic find a match?</font>

Give each order label two boxes, one for A and one for B. We will call this pair a **tag**. Our Java code keeps tags and topping messages in separate arrays.

| Position | Slip | Tag used for matching `[A, B]` | Message offered `[pineapple, pepperoni]` |
| ---: | --- | --- | --- |
| 0 | A gets pineapple | `[1, 0]` | `[1, 0]` |
| 1 | B gets pepperoni | `[0, 1]` | `[0, 1]` |
| 2 | Ask A | `[1, 0]` | `[0, 0]` |

The two arrays look suspiciously alike on slips 0 and 1. Suppose A orders pepperoni. Its tag stays `[1, 0]` and its message becomes `[0, 1]`. The two 1s answer different questions.

Here we use a position's tag as its **query** when it reads and as its **key** when someone reads from it. The topping message is its **value**. We chose this simple arrangement. A transformer can make three different vectors from the same input at a position.

### <font color="#79c0ff">Stage 3. Multiply corresponding numbers, then add</font>

Take the query at position 2, `[1, 0]`. Compare it with one key at a time. The sum of the products is the **dot product**.

| Source | Query | Key | Work | Raw score |
| --- | --- | --- | --- | ---: |
| 0 | `[1, 0]` | `[1, 0]` | 1 × 1 + 0 × 0 | 1 |
| 1 | `[1, 0]` | `[0, 1]` | 1 × 0 + 0 × 1 | 0 |
| 2 | `[1, 0]` | `[1, 0]` | 1 × 1 + 0 × 0 | 1 |

We got the same two winners as yesterday. With only two kinds of labels, an `equals` check would have done just as well. Here is where the arithmetic earns its keep.

**Can a match be partial?** Give each object four features in the order `[topping, sweet, savory, laundry]`. Keep the query fixed at pineapple, `[1, 1, 0, 0]`. Try three possible keys.

| Key | Features | Products | Sum |
| --- | --- | --- | ---: |
| Pineapple | `[1, 1, 0, 0]` | `[1, 1, 0, 0]` | 2 |
| Pepperoni | `[1, 0, 1, 0]` | `[1, 0, 0, 0]` | 1 |
| Gym sock | `[0, 0, 0, 1]` | `[0, 0, 0, 0]` | 0 |

![The same pineapple query is multiplied slot by slot with three keys. Two shared features score 2, one scores 1, and none score 0.](assets/dot-product-slots.svg)

Nobody wrote `if (key.equals("pepperoni")) return 1;`. **The ranking emerged from the numbers.** We still made an important decision. We chose which features to put in the numbers. Erase the topping slot and pepperoni ties the gym sock. Which feature made the difference?

For these zeros and ones, the dot product counts shared 1s. In general it can be negative or large, and a vector with larger entries can outscore the reader's own key. Even `[1, 0]` scores higher against `[2, 0]` than against itself.

### <font color="#79c0ff">Back to the order desk</font>

One last adjustment. Adding many products can make scores spread far apart. Softmax can then give nearly all the weight to one source. Scaled dot-product attention divides each dot product by the square root of the number of matching slots. We have **two slots** and **three slips**. Divide by `Math.sqrt(2)`.

| Rule for the same reader, Ask A | Visible scores sent to softmax | Weights on slips 0, 1, 2 | Collected topping message |
| --- | --- | --- | --- |
| Equal scores | `[0, 0, 0]` | `[.3333, .3333, .3333]` | `[.3333, .3333]` |
| Matching tags (+4) | `[4, 0, 4]` | `[.4955, .0091, .4955]` | `[.4955, .0091]` |
| Scaled dot product | `[.7071, 0, .7071]` | `[.4011, .1978, .4011]` | `[.4011, .1978]` |

The last two rules agree about which slips match. They disagree about **how strongly** to favor them. The gap between the best and worst score shrank from 4 to about 0.71. More pepperoni gets through. The mask and the recipe for combining messages stayed the same.

**Worksheet:** Work through [questions 3.10 to 3.12](assets/chapter-3-worksheet.pdf).

## <font color="#388bfd">2. What the mix is for</font>

Freeze the program at the end of yesterday's match rule. The answer slip is still face down. Look at the three lists below. Read the labels on their entries before reading any numbers.

![Attention divides weight across three visible slips. Their messages combine into two topping scores. A second softmax divides probability between two possible next toppings. The observed topping is used only for grading.](assets/two-softmaxes.svg)

### <font color="#79c0ff">Softmax twice, for two different questions</font>

1. **Where did I read from?** Softmax of `[4, 0, 4]` gives `[0.4955, 0.0091, 0.4955]`. There are **three** numbers because we read from three positions. The last number belongs to the question itself.
2. **What did I collect?** Weight the three messages and add. The result is `[0.4955, 0.0091]`. There are **two** numbers because every message has two slots. Their sum is about 0.50. Some of the weight went to a blank message.
3. **What could come next?** Our tiny vocabulary has just **two possible answers**, pineapple and pepperoni. We deliberately gave the message a slot for each one. Treat the slots as scores and run softmax again. The forecast is `[0.6193, 0.3807]`.

Where did 61.93% come from? Subtract the larger topping score from both scores. You get about `[0, -0.4864]`. Exponentiate to get about `[1, 0.615]`. Pineapple gets `1 / (1 + 0.615)`, about 62%. The first softmax gave **slip 0** 49.55% of the reading weight. The second gave **pineapple** 61.93% of the forecast probability.

In the starter you can point to the exact moment the job changes.

```java
double[][] mixes = FixedAttention.applyWeights(weights, messages);
double[] nextTopping = FixedAttention.forecast(mixes[2]);
```

`forecast` is provided. A real language model may have hundreds of numbers in each message and thousands of tokens in its vocabulary. More processing and a learned output layer turn the information at a position into one score per possible next token. The two lists happen to have the same length on our desk.

### <font color="#79c0ff">When do we turn over the answer?</font>

Open [The Order Desk](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/order-desk.html) ([source](demos/order-desk.html)). Press **Reset**, then expand **Forecast the next topping**. Before clicking **Grade the forecast**, point to every number the program has already computed.

Now turn over the answer. It is pineapple. Chapter 2's loss asks how much probability went to the observed answer. Here `-Math.log(0.6193)` is about **0.4792** using the unrounded probability. The grader needed the answer. The reader could do all its work without it.

| Rule | Probability assigned to pineapple | Loss when the answer is pineapple |
| --- | ---: | ---: |
| Equal scores | 50.00% | 0.6931 |
| Matching tags (+4) | 61.93% | 0.4792 |
| Scaled dot product | 55.07% | 0.5966 |

Why did our handwritten rule win? We designed these slips to reward an exact match, and +4 favors such matches more strongly. One example tells us which forecast did better on this order. It cannot tell us which rule would work best on a new set of orders.

### <font color="#79c0ff">Two ways to change the answer</font>

Select **Dot product**. Start from the original orders for each experiment. Predict what will happen to the **three weights** before touching a button.

| Change one thing | Weights on the three positions | Mix | Forecast for pineapple, pepperoni |
| --- | --- | --- | --- |
| Original Ask A | `[.4011, .1978, .4011]` | `[.4011, .1978]` | `[.5507, .4493]` |
| Swap toppings, still ask A | `[.4011, .1978, .4011]` | `[.1978, .4011]` | `[.4493, .5507]` |
| Original toppings, ask B | `[.1978, .4011, .4011]` | `[.1978, .4011]` | `[.4493, .5507]` |

The last two rows make the **same forecast**. Explain how they got there. In one, the reader found the same slip and read a different topping. In the other, the reader looked for a different order. On the last slip, changing A to B changes both its query and its own key. They still match each other. If you saw only the forecast, could you distinguish the two explanations?

Now go back to the two cooks. They gave us identical last slips. We can finally give them different answers because earlier information has a path into the calculation at the last slip.

### <font color="#79c0ff">What about an actual sequence of tokens?</font>

Suppose we wrote the orders in a tiny language, with each space separating tokens.

> `A pineapple B pepperoni ? A`

At the final `A` we can make a forecast for the **next** token. At `B` we could have made a forecast for `pepperoni` using just `A pineapple B`. Each position reads up to and including itself. Its prediction is for **one position farther to the right**.

Our three prepared slips skip a hard problem. In the raw sequence `A` and `pineapple` occupy different positions. A person grouped them into one record for today's exercise. We still need a model that can learn to connect those separate tokens. Remember the two occurrences of **bank**? In a transformer their starting word information can be the same. Reading different surrounding words can give them different representations by the time a prediction is made.

| When the model predicts | Who has the next token? | What happens after a forecast? |
| --- | --- | --- |
| Training | The grader has the original text. The mask keeps later tokens out of each reader's calculation. | Use loss to adjust learned numbers. |
| Validation | The grader has a separate text. The same mask applies. | Measure loss while keeping learned numbers fixed. |
| Generation | The continuation has yet to be written. | Choose a token from the forecast, append it and repeat. |

Today we ran a **forward pass** and graded one prediction. We changed the inputs and compared human-written rules. No parameter learned from the grade.

**Worksheet:** Trace the prediction in [questions 3.13 to 3.16](assets/chapter-3-worksheet.pdf).

## <font color="#388bfd">3. Can the largest share still lose?</font>

Here is a second use for the four-feature cards. Put the gym sock aside. Give the program **pineapple, pepperoni, pineapple**. In this example the same four features do all three jobs of query, key and value. We want to see how the last pineapple's description changes when it reads its neighbors.

The raw dot products are `[2, 1, 2]`. There are four features, so divide by 2. Softmax of `[1, 0.5, 1]` gives the weights in the first row below. Then replace the *first* pineapple with pepperoni.

| Cards ending in pineapple | Weights on positions 0, 1, 2 | Sweet in the mix | Savory in the mix |
| --- | --- | ---: | ---: |
| Pineapple, pepperoni, pineapple | `[.3837, .2327, .3837]` | 0.7673 | 0.2327 |
| Pepperoni, pepperoni, pineapple | `[.2741, .2741, .4519]` | 0.4519 | 0.5481 |

The last pineapple gets the largest individual share in the second row. Two earlier pepperoni messages together make the mix more savory than sweet. **A single large weight can miss what several sources contribute together.** Sweetness is a feature of the result. To forecast the next token we would still need to score the possible answers.

<details>
<summary><strong>Try a vocabulary with a token that never appeared on the desk</strong></summary>

Use the first row's complete mix `[1, 0.7673, 0.2327, 0]`. This time, for each possible next object, take the dot product of its four features with the mix. This is a new, handwritten output rule. Run softmax across the three resulting scores.

| Possible next object | Score | Forecast |
| --- | ---: | ---: |
| Pineapple | 1.7673 | 56.93% |
| Pepperoni | 1.2327 | 33.35% |
| Gym sock | 0 | 9.72% |

There was no sock on the desk. The model can still predict one because the sock is in the output vocabulary. On this desk both softmax calls happen to return three numbers. Ask what the **third entry** stands for in each. The first time it is the pineapple at position 2. The second time it is a possible future gym sock.

</details>

<details>
<summary><strong>Compare all three matrices for the four-feature example</strong></summary>

![For pineapple, pepperoni, pineapple, the masked cells stay zero. The last row goes from equal thirds to roughly 0.495, 0.009, 0.495 for a face match and 0.384, 0.233, 0.384 for scaled dot products.](assets/three-fillings.svg)

Which cells are identical in all three grids? Why does the first row have to agree? Check the last row against the four-feature calculation above.

</details>

### <font color="#79c0ff">Activity 2</font>
<details>
<summary><strong>Dial or Switch</strong></summary>

*Concept: Move one feature a tiny amount and see whether the answer jumps or shifts gradually.*

![The left rule selects one earlier topping. The right rule spreads weight across pineapple, pepperoni and the asking card in shares of about 0.384, 0.233 and 0.384.](assets/hard-and-soft-lookup.svg)

## Task

1. Open [The Soft Lookup](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/soft-lookup.html). Press **The lesson's row**. This time each card uses the same four numbers for matching and sending.
2. Move the asking card from 0.49 to 0.51 sweetness. Which earlier topping wins on each side? Compare the size of that jump with the change in pineapple's soft weight.
3. Set sweetness to 0.50. Both earlier cards tie. Press **Swap positions 0 and 1**. The hard choice takes the first tied card. Explain why moving both complete cards leaves the soft mix unchanged.
4. Set **Sharpness** to 0. Which of the three rules from class does this reproduce?

*(Standalone file: [activities/02-dial-or-switch.md](activities/02-dial-or-switch.md))*

</details>

**Why keep a little of the weaker match?** Think of what happens when a student changes one score by 0.01. A rule that takes only the winner usually gives the same answer, until the winner suddenly flips. Softmax can turn a small change in a score into a small change in the mix. That can change the forecast, which can change the loss. Later, that connection will let us use a prediction error to improve where the model looks.

### <font color="#79c0ff">Other ways to explore</font>

- In [The Spotlight Bench](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/spotlight-bench.html) ([source](demos/spotlight-bench.html)), compare equal scores, a handwritten rule and a dot product on the four-feature cards.
- In [The Classmate Matrix](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/classmate-matrix.html) ([source](demos/classmate-matrix.html)), use fictional classmates and switch on **Causal mask**. Compare allowing a reader to see itself with deliberately hiding it. Which setting matches our causal mask?
- [The Soft Lookup source](demos/soft-lookup.html) lets you inspect the tie-breaking rule from Activity 2.

**Which numbers should the model learn?** In [Chapter 4](../TrainableBigram/) we return to a simpler reader to see how a wrong forecast can change a number inside a model. In [Chapter 7](../SingleHeadAttention/) that idea reaches the numbers used to make queries, keys and values. The model will be graded on its predictions. We will never have to hand it a table saying which words deserve attention.

**Day 2 homework** · Finish the six Java methods, run the two experiments and complete worksheet Part 2 with the lesson closed.

## <font color="#388bfd">Worksheet Answers - Part 1, Questions 3.10 to 3.16</font>

<details>
<summary><strong>Check after you have made your predictions</strong></summary>

**Can arithmetic find a match?**

1. **3.10** Change the message to `[0, 1]`. Keep A's tag `[1, 0]`. The tag controls the comparison. The message provides topping information.
2. **3.11** Raw scores `[1, 0, 1]` become `[0.7071, 0, 0.7071]`. Divide by the square root of two matching slots. There are three sources, which determines the number of scores.
3. **3.12** The products sum to 2, 1 and 0. Pineapple and pepperoni share the topping feature. We chose the features. One multiplication and addition procedure produced the ranking.

**What the mix is for**

1. **3.13** The answer first enters when the grader selects the probability assigned to the observed topping to compute loss. A forecast can be made before the answer exists.
2. **3.14** The three weights name sources. The two mix entries measure collected topping information. The final pair gives probabilities for possible next toppings. The weights and forecast each sum to 1 before rounding. The mix need not.
3. **3.15** Swapping changes values while leaving tags and weights fixed. Asking B from the original desk changes the final row's comparisons. Both favor pepperoni. Positions 0 and 1 cannot see the changed question.
4. **3.16** Training uses the answer to adjust parameters. Validation uses it to grade without updating. Generation selects and appends a token. Our fixed exercise uses a supplied answer for grading without a parameter update.

</details>

---

← [Day 1](Day1.md) | Back to [chapter overview](README.md)
