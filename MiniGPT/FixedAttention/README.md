<div align="center">

# The Hand-Built Spotlight

*<font color="#8b949e">Attention lets a position collect information from the sequence it is reading.</font>*

</div>

---

**Jump to:** [Day 1](Day1.md) | [Day 2](Day2.md) | [Worksheet](assets/chapter-3-worksheet.pdf) | [Assignment](ASSIGNMENT.md)

## <font color="#388bfd">How can the same word mean two different things?</font>

Read each sentence up to its last word.

> I deposited my paycheck at the **bank**.<br>
> I sat beside the river **bank**.

Cover everything except **bank**. Can you tell which bank you are standing next to?

Suppose our Java tokenizer gives both occurrences the same token ID. A reader that uses only that last ID, like Chapter 2's bigram, has to give both sentences the same forecast. You used information from another word to tell them apart. Which word did you use in each sentence?

Here is the problem we will solve inside the model.

> **How can information at one position become useful at another position?**

We will make the problem small enough to see every number. The computer will get the equivalent of an open-notes question. Watch what it does with its notes *before* it tries to answer.

## <font color="#388bfd">Three slips from the pizzeria</font>

The cook has already written these slips, in order. Read the last one aloud.

| Position | What the slip says | Order label | Topping written here |
| ---: | --- | :---: | --- |
| 0 | Order A gets pineapple. | A | Pineapple |
| 1 | Order B gets pepperoni. | B | Pepperoni |
| 2 | What topping goes on Order A? | A | None |

![Three visible slips show A with pineapple, B with pepperoni, and a request about A with no topping. A separate covered answer is kept for grading.](assets/order-slips.svg)

Imagine someone gives you **only** slip 2. You know which order to look up. You cannot know its topping. Hand slip 0 back and you can answer. What traveled from slip 0 to slip 2?

Now exchange the toppings on slips 0 and 1. The question on slip 2 is word for word identical. The correct answer changed. A program that reads only slip 2 has no way to tell you made the switch.

### <font color="#79c0ff">Two questions, two moments</font>

1. **Look back and collect.** From position 2, ask “Which of the slips I can read are useful to me, and what information can I take from each?” The result is a list of numbers summarizing topping information. This is the job of **attention**.
2. **Guess forward.** Given those numbers, how likely is each possible next topping? A separate piece of code makes that forecast on Day 2. Only then do we uncover the actual next topping to grade it.

The final slip is already on the table. The answer goes **after** it. If you hear someone call slip 2 “the asking card,” they mean the position currently collecting information.

### <font color="#79c0ff">Why are there only three positions?</font>

We chose three because we need one useful order, one distracting order and one question. Each slip stands for **one prepared record** in this exercise. A real tokenizer might split “Order A gets pineapple” into several tokens. We have done the work of attaching a topping to an order for you. Later, the model will have to discover useful relationships in ordinary token sequences.

| What you might be picturing | What is on the desk today |
| --- | --- |
| Every token the model knows | A vocabulary lists possible symbols. Only the records in this example occupy positions. |
| Everything the model trained on | We use no training corpus here. A person supplied the slips and the rules. |
| Chapter 2's table of transition counts | We keep its question about the next token. We set the count table aside. |
| A new token appearing at each step | All three slips are given. Moving to a different position changes which slips the reader may use. |

The **context window** limits how many positions the model can use at once. The three slips are our current input. A wider window could hold more slips. When we calculate what position 0 can use, we cover positions 1 and 2. When we reach position 2, all three are visible. Day 1 explains why.

**Worksheet:** Record your starting ideas in [questions 3.1 to 3.2](assets/chapter-3-worksheet.pdf).

## <font color="#388bfd">Two class periods</font>

| Read | What you will discover | Practice |
| --- | --- | --- |
| [Day 1](Day1.md) | How a slip can get almost half the attention and contribute no topping information. | [Worksheet](assets/chapter-3-worksheet.pdf) 3.3 to 3.9 and [assignment](ASSIGNMENT.md) Part 1 |
| [Day 2](Day2.md) | How arithmetic can find a match and how the collected information becomes a forecast. | [Worksheet](assets/chapter-3-worksheet.pdf) 3.10 to 3.16 and [assignment](ASSIGNMENT.md) Part 2 |

The [Java starter](starter/) keeps the order labels and topping messages in separate arrays. Try the same experiments in [The Order Desk](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/order-desk.html) ([source](demos/order-desk.html)). If you have the files locally, open `demos/order-desk.html` in a browser.

### <font color="#79c0ff">When the roles get confusing</font>

Ask a classmate to point to three different things. Where is the question written? Which earlier slip contains the answer? When does the program get to check its forecast? A correct explanation includes all three.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Explain why a position can supply the question and also be considered as a source.
- [ ] Change what one slip carries while keeping the amount of attention it receives fixed. Predict the effect.
- [ ] Explain why 100% attention to one position tells you so little about the next token.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Design a pair of slips where matching the order label alone fails. What extra information would help?

---

[Assignment](ASSIGNMENT.md)

← [The Reader with One-Step Memory](../MarkovBaseline/) | Next: [A Table That Learns](../TrainableBigram/)
