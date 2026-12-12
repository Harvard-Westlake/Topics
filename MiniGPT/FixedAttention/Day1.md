<div align="center">

# The Hand-Built Spotlight - Day 1 of 2

*<font color="#8b949e">A position can choose how much to read from each slip and collect the information those slips carry.</font>*

</div>

---

Open the [three slips](README.md) again. Cover the order labels but leave the toppings visible. You see pineapple and pepperoni. Can you fill Order A?

Now uncover the labels and cover the toppings. You can find A immediately. Can you tell the cook what goes on it?

You just separated **how we find information** from **what we find**. We need both. Today we will stop the program right after it has collected the information.

## <font color="#388bfd">1. What can one slip give another?</font>

Imagine taking an open-notes quiz. You can read the question on your paper. You can also consult a page of notes. The question tells you which page to look for. The notes supply something you could not get from the question alone.

For a computer, we need a way to combine pieces of information. What would half of the word `pineapple` mean? Instead, give each slip two boxes. Put a 1 in the box for the topping it mentions and a 0 in the other. A slip with no topping written on it gets two zeros.

| Position | Slip | Pineapple | Pepperoni | Message |
| ---: | --- | ---: | ---: | --- |
| 0 | A gets pineapple | 1 | 0 | `[1, 0]` |
| 1 | B gets pepperoni | 0 | 1 | `[0, 1]` |
| 2 | Ask A | 0 | 0 | `[0, 0]` |

A short ordered list of numbers is a **vector**. Java can store one in a `double[]`. The vector a position offers to send is its **value**. Here the value is a two-number topping message. A real model can use many more numbers, often with no simple names.

Notice what we just gave position 2. It has an order label, A, and a blank topping message. It can ask a precise question without already knowing the answer.

### <font color="#79c0ff">What can position 0 see?</font>

Suppose the cook wrote all three slips yesterday. You have the whole stack. We want the calculation at each position to work exactly as it would have when the cook had written only that far.

- At position 0, uncover slip 0 alone.
- At position 1, uncover slips 0 and 1.
- At position 2, uncover all three.

Keeping later positions covered is the **causal mask**. It prevents information from the future from traveling into an earlier result. The newest visible slip stays in view. It has already been read.

### <font color="#79c0ff">Stage 1. Give every visible slip an equal share</font>

A share of **what**? Give the reader one unit of attention to divide among visible positions. The fraction assigned to each source is its **attention weight**. Multiply that source's entire message by its weight. Then add the contributions, one box at a time.

| Reader | From slip 0 | From slip 1 | From slip 2 | Collected message |
| --- | ---: | ---: | ---: | --- |
| Position 0 | 1 | Covered | Covered | `[1, 0]` |
| Position 1 | 1/2 | 1/2 | Covered | `[1/2, 1/2]` |
| Position 2 | 1/3 | 1/3 | 1/3 | `[1/3, 1/3]` |

The middle three columns form the **attention matrix**. It is a `double[][]`. Each row belongs to a reader. Each column belongs to a source. The program stores exactly `0.0` in every covered cell. In Java, `weights[1][0]` means “how much reader 1 takes from source 0.”

At position 0, the slip carrying pineapple gets 100% of the attention because it is the only visible source. Look at what the cook actually wrote next. **Pepperoni.** Can you see why 100% attention to pineapple tells us so little about the next topping?

At position 2, the first third brings pineapple information, the second third brings pepperoni information, and the final third brings two zeros. The three weights add to 1. The two collected numbers add to 2/3. This is fine. They measure different things.

**Try changing the question to B.** Equal shares produce the same message. We have built a way for information to travel. Now we need a way to select what matters.

**Worksheet:** Trace the three readers in [questions 3.3 to 3.5](assets/chapter-3-worksheet.pdf).

## <font color="#388bfd">2. Which of you is useful to me?</font>

Stand at position 2. Look back over every visible slip, including the one in your hand. You want information about A. You can compare the letter A with every order label without knowing anything about the toppings.

Three jobs now have names.

| Job | On our desk | Technical name |
| --- | --- | --- |
| What am I looking for? | The reader at position 2 requests A. | **Query** |
| How can you find me? | Each source shows its order label, A, B or A. | **Key** |
| What can I send if you read me? | Each source offers its two topping numbers. | **Value** |

The query means “find information associated with A.” It says nothing about whether the next topping should be pineapple or pepperoni. The program has to consult the messages to get that information.

### <font color="#79c0ff">Stage 2. Compare one query with every visible key</font>

Write one rule. Give a matching order label 4 points. Give any other visible label 0 points. We chose 4 to make the effect easy to see. This raw number is a **score** for a pair of positions.

| Reader at 2 | Source | Comparison | Score | Source's value |
| --- | --- | --- | ---: | --- |
| A | 0 | A matches A | 4 | `[1, 0]` |
| A | 1 | A differs from B | 0 | `[0, 1]` |
| A | 2 | A matches A | 4 | `[0, 0]` |

**Why does the question get a score?** Follow the first column down. The query stays the same. Follow the second column down. Each visible source gets a turn, including position 2. In the last comparison we use position 2's query to check position 2's own key. Both say A. The same rule gives them 4.

If you were looking through your notes, you could also reread the question. Sometimes it contains a useful clue. This particular question has the right label and supplies no topping. The label determines its match. The message determines its contribution.

```java
// Read one row of the comparison table.
String sought = orderLabels[readerPosition];
for (int sourcePosition = 0; sourcePosition <= readerPosition; sourcePosition++) {
    String offered = orderLabels[sourcePosition];
    scores[sourcePosition] = sought.equals(offered) ? 4.0 : 0.0;
}
```

Every position can take a turn as reader. Every visible position can serve as a source. We call this **self-attention** because the questions and sources come from the same sequence.

**Worksheet:** Explain the last comparison in [questions 3.6 to 3.7](assets/chapter-3-worksheet.pdf).

## <font color="#388bfd">3. How much does each source actually contribute?</font>

Scores of `[4, 0, 4]` cannot be the fractions we use. They add to 8. What if the scores were all zero? Dividing by their sum would fail. We need a rule that works for ties, negative scores and large numbers.

**Softmax** turns a list of scores into nonnegative weights that add to 1. Higher scores get larger weights. Equal scores get equal weights.

| Work on the visible scores only | Slip 0 | Slip 1 | Slip 2 |
| --- | ---: | ---: | ---: |
| Scores | 4 | 0 | 4 |
| Subtract the largest | 0 | -4 | 0 |
| Apply `Math.exp` | 1 | 0.0183 | 1 |
| Divide by the total, about 2.0183 | 0.4955 | 0.0091 | 0.4955 |

Subtracting the same number from every score preserves their relative weights. It keeps the largest exponential at 1, which avoids overflow. Use full precision in Java and round only for display.

<details>
<summary><strong>See how the scores change at each step</strong></summary>

![The two matching scores of 4 become zeros after shifting. Their exponentials equal 1, and they end with equal shares of approximately 0.4955.](assets/softmax-three-steps.svg)

</details>

**Why does a score of zero receive anything?** Before shifting, `Math.exp(0)` is 1. After shifting this row, the middle entry becomes `Math.exp(-4)`, still positive. Try three scores of zero. Each exponential is 1, so each position receives a third. That's Stage 1.

**Why does a covered position get exactly zero?** Leave it out of the list passed to softmax. In row 1, pass just `[0, 4]`. Write the two resulting weights into columns 0 and 1. Column 2 stays zero. Passing `[0, 4, 0]` would quietly give the future some attention.

### <font color="#79c0ff">The calculation that matters</font>

Multiply each message by its own attention weight. Add down the last two columns.

| Source | Weight | Value | Pineapple contribution | Pepperoni contribution |
| --- | ---: | --- | ---: | ---: |
| 0 | 0.4955 | `[1, 0]` | 0.4955 | 0 |
| 1 | 0.0091 | `[0, 1]` | 0 | 0.0091 |
| 2 | 0.4955 | `[0, 0]` | 0 | 0 |
| **Collected at position 2** | | | **0.4955** | **0.0091** |

![One query A matches the keys at positions 0 and 2. Both receive 0.4955 attention. Only position 0 contributes pineapple. Position 1 contributes 0.0091 pepperoni.](assets/one-query.svg)

The question received almost half the attention and sent **zero topping information**. Its weight still matters. It takes part of the total, leaving less for the other two sources.

The position started with an empty topping message. The attention calculation returned `[0.4955, 0.0091]`. This weighted sum is the **attention output**, also called the **mix**. We keep the input slips unchanged and write the result into a new array.

That is what the spotlight does. **The order label helped us find a topping that the question itself never contained.**

[The Order Desk](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/order-desk.html) ([source](demos/order-desk.html))

**Worksheet:** Predict the swap first in [questions 3.8 to 3.9](assets/chapter-3-worksheet.pdf).

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Swap the Toppings</strong></summary>

*Concept: Exchange the information on two slips while keeping the attention paid to each slip fixed.*

![The original desk holds pineapple under A, pepperoni under B and a question about A with no topping message. The separate answer is covered.](assets/order-slips.svg)

## Task

1. Open [The Order Desk](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/order-desk.html). Press **Reset**. Work on **Row 2** with **Matching tags (+4)**. Keep the forecast closed.
2. Copy the three weights and the two numbers in the collected message. Before pressing **Swap toppings**, predict which of those five numbers will change.
3. Swap the toppings. Explain the result using the order labels and the topping messages. Now press **Ask B**. What changed this time?
4. Select **Row 1**. Switch between **Ask A** and **Ask B**. Explain why this row stays exactly the same.

*(Standalone file: [activities/01-swap-the-toppings.md](activities/01-swap-the-toppings.md))*

</details>

**Day 1 homework** · Finish the first nine questions and the first three Java tasks. Bring one sentence explaining why 0 points, 0 attention and a value of `[0, 0]` mean different things.

## <font color="#388bfd">Worksheet Answers - Part 1, Questions 3.1 to 3.9</font>

<details>
<summary><strong>Check after you have made your predictions</strong></summary>

**The three slips**

1. **3.1** All three slips and the scoring rule are given. The next topping is withheld from the calculation. Nothing is trained or generated here.
2. **3.2** Slip 2 is unchanged when the orders exchange toppings. A reader of slip 2 alone must give the same forecast, even though A's correct topping changes.

**Who can read what?**

1. **3.3** At position 1, slips 0 and 1 are visible. Position 2 is hidden by the causal mask even when the computer already holds it.
2. **3.4** Rows 0, 1 and 2 are `[1, 0, 0]`, `[1/2, 1/2, 0]` and `[1/3, 1/3, 1/3]`. The first row has just one eligible source. The next order has pepperoni.
3. **3.5** The output is `[1/3, 1/3]`. Slip 2 receives a third of the attention but contributes zeros in both slots.

**One query, three keys**

1. **3.6** The query is A. The keys are A, B, A. The offered values are `[1, 0]`, `[0, 1]` and `[0, 0]`.
2. **3.7** The score is 4. Both labels say A. The weight is about 0.4955 and the contribution is `[0, 0]` because the question carries no topping.

**Follow the message**

1. **3.8** With three equal visible scores, each receives one third. With the last source masked, the first two receive one half each and the last receives zero.
2. **3.9** Swapping only the toppings leaves `[4, 0, 4]` and the three weights unchanged. The collected message changes from `[0.4955, 0.0091]` to `[0.0091, 0.4955]`. Changing the question to B instead changes which earlier label matches.

</details>

---

← Back to [chapter overview](README.md) | Next: [Day 2](Day2.md)
