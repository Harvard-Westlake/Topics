# Assignment - The Hand-Built Spotlight

**Lesson:** [The Hand-Built Spotlight](README.md)  
**Duration:** 2 class periods  
**Due:** Before the start of the next lesson's class

---

## Objectives

Build a program that can answer the same question differently when the earlier orders change. Then make it give the **same forecast for two different reasons**. Use the numbers inside the program to explain how you did it.

By the end you should be able to trace one reader's path from tags to weights to a collected message, identify what the mask prevents and show where prediction begins.

## Setup

Open the [starter folder](starter/) in your Java project. Keep the five files together. Edit only [FixedAttention.java](starter/FixedAttention.java). The [fixtures](starter/AttentionFixtures.java) supply the examples. [ScoreRule](starter/ScoreRule.java) is a Java interface with one method for scoring a pair. The [tester](starter/Ch3_FixedAttention_Tester.java) runs your code. [Tester](starter/Tester.java) is a short name for the same runner.

In your terminal, from the folder containing the five Java files, compile and run once.

```bash
javac *.java
java Ch3_FixedAttention_Tester
```

An untouched copy should compile and report `Checks | PASS 0 | FAIL 0 | TODO 18`. A TODO means the check reached unfinished work. Multiple checks can depend on one method. A FAIL means a check found a problem. Start with the first one and recompile after each change.

Keep the validation calls at the beginning of each method. Replace each marked `throw` with your implementation. Return new arrays and leave the inputs unchanged. Use the lengths of the arrays. A test may have a different number of slips, tag slots or message slots.

## Part 1 · Get information from one slip to another

Read [Day 1](Day1.md) and complete [worksheet](assets/chapter-3-worksheet.pdf) questions 3.1 to 3.9. Predict the result of the swap before trying it.

| TODO | Method | What it must do |
| ---: | --- | --- |
| 1 | `uniformCausalWeights` | Allocate a square grid. In row `i` share one unit equally across columns 0 through `i`. Leave every later column at exactly zero. Use floating-point division. |
| 2 | `stableSoftmax` | Find the largest visible score. Subtract it from each score before `Math.exp`. Divide each result by the sum of the exponentials. Try `[1000, 1000]`. |
| 3 | `applyWeights` | For each reader and each message slot, add the contributions from all sources. Each contribution is the source's weight times that slot of its message. |

**Debug one number first.** For the original desk, what does source 2 contribute to the pineapple slot of row 2? Trace only that multiplication, then add the contributions of the other two sources. If your mix sums to 1, check how you handled the blank message.

In your terminal, run the first eight checks.

```bash
javac *.java
java Tester day1
```

The tester uses the provided `forecast` method to show what happens after the mix. We will examine that method on Day 2.

## Part 2 · Make a reader selective

Read [Day 2](Day2.md) and complete questions 3.10 to 3.16.

| TODO | Method | What it must do |
| ---: | --- | --- |
| 4 | `dotProduct` | Multiply matching slots and sum the products. Return the raw number. Keep scaling in TODO 6. |
| 5 | `ruleBasedCausalWeights` | For each row, collect the visible scores with `rule.score(queryCard, keyCard, queryPosition, keyPosition)`. Pass just those scores to `stableSoftmax`. Copy the returned weights into the visible columns. |
| 6 | `dotProductCausalWeights` | Give each visible pair its dot product divided by the square root of the tag width. Reuse the same mask and softmax. You may reuse TODO 5 by supplying a different rule. |

**Why pass in a rule?** The caller gets to choose how a pair earns points. Your loop decides which pairs are allowed. Look at `MATCH_RULE` in the fixtures. The code after `->` is the result the rule returns when your loop calls `score`. The tester supplies a different rule too. Keep your loop independent of the scoring rule.

In your terminal, run the ten Day 2 checks, then run both days together.

```bash
javac *.java
java Tester day2
java Ch3_FixedAttention_Tester
```

## The experiment · One forecast, two explanations

Use the **scaled dot product** for all three runs. In [The Order Desk](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/order-desk.html) ([local file](demos/order-desk.html)), choose **Reset**, **Row 2** and **Dot product**. You can also work entirely from the tester.

1. Keep the original orders and ask A. Identify which output line has one number per **source** and which has one per **possible next topping**.
2. Predict which numbers will change if you swap only the toppings. Run the swap. Find the same result in test **6d**.
3. Restore the original toppings. Ask B. Find this result in **6e**. Check the earlier rows, too.
4. Close the lesson and complete [worksheet Part 2](assets/chapter-3-worksheet.pdf), questions 3.17 to 3.24. Hand in that part separately.

## Submission

Submit **text and one screenshot on Canvas**. Keep your completed `FixedAttention.java` available for a code check.

**Text.** Fill in this record from your program. Round only the displayed numbers to four decimal places. Keep the positions in order 0, 1, 2 and the toppings in order pineapple, pepperoni.

```text
Run                         Source weights      Mix       Forecast
Original orders, Ask A      [  ,  ,  ]         [  ,  ]   [  ,  ]
Swapped toppings, Ask A     [  ,  ,  ]         [  ,  ]   [  ,  ]
Original orders, Ask B      [  ,  ,  ]         [  ,  ]   [  ,  ]
```

Beneath the record, answer these in your own words. One or two sentences each is enough.

1. Suppose I show you only the last two forecasts. Which earlier line of output would you ask to see to tell the runs apart? Use one number as evidence.
2. Under **Matching tags (+4)**, why does source 2 get about 49.55% of the attention yet contribute zero pineapple? What happens to the other weights if we remove that source?
3. A classmate passes a full row of scores into softmax with zeros in every future column. Show the bug using two equal visible scores and one hidden position. What should the three weights be?
4. Identify the first line of the trace that predicts a topping, and explain what the program needs to know before it can calculate loss.

**Screenshot.** Show the final portion of the combined run, including the two changed runs, the four-feature comparison and the final check count. A single readable crop is enough.

## Grading

| Evidence | Points |
| --- | ---: |
| Six methods work for new inputs and preserve the original arrays | 30 |
| Causal mask, numerical stability and explanation of the zero-score bug | 15 |
| Three recorded traces and explanations of the two interventions, self-match and grading | 25 |
| Independent worksheet, questions 3.17 to 3.24 | 20 |
| Clear Java, readable evidence and a complete combined run | 10 |
| **Total** | **100** |

## Success Criteria

- [ ] My combined run ends with `Checks | PASS 18 | FAIL 0 | TODO 0`.
- [ ] Changing the final question leaves every earlier reader's result unchanged.
- [ ] I can use the trace to explain how the same forecast can arise in two different ways.
- [ ] I can point to a visible zero score, a masked source and a blank value and explain all three.
- [ ] I submitted the Canvas text and screenshot and handed in worksheet Part 2.

**Optional extension.** Create a separate scratch program. Supply a `ScoreRule` that prefers more recent sources. Test it on both orders. Describe a case where preferring the most recent slip makes the prediction worse.
