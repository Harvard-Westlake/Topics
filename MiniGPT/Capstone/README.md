<div align="center">

# The Trial of the Archive
*<font color="#8b949e">The capstone is an experiment: a claim about what your machine learned, and a test that could prove the claim wrong.</font>*

</div>

---

> The machine writes passages that sound like the archive. That is impressive to look at and weak as evidence. A machine can sound right for a reason you would never accept if you knew it.

## <font color="#388bfd">Question to Carry</font>

> **What did the machine actually learn, and what test could show you are wrong about it?**

**Worksheet:** this chapter has a printable [worksheet](WORKSHEET.md). Stop at each Worksheet line below and do the questions it names.

## <font color="#388bfd">Three Machines, One Perfect Score</font>

Three machines of the same shape (two blocks, 4,585 dials) were trained by the same loop. Each scores 100% on its own training tickets, and each scores 5 out of 5 on this test:

```text
A pineapple B olive ? A        the next token should be: pineapple
```

Three different explanations fit that score:

- It **tracked the order** it was asked about.
- It **copied the first topping** on the ticket.
- It **said the topping it saw most** in training.

Call the three tracking, copying, and habit. For habit to fit the score, the topping seen most has to be `pineapple`.

On that test all three explanations give the same answer, so the test cannot tell them apart. Now ask about the second order on a ticket with no pineapple:

```text
A olive B basil ? B        tracking says: basil      copying says: olive      habit says: pineapple
```

A ticket like this is a **separating test**: the explanations disagree, so the answer is evidence. With six toppings, either label written first, and the question about either order, there are 120 possible tickets. On 40 of them the three explanations give three different answers.

| Machine | What its training tickets looked like | On the 40 separating tickets | Right on all 120 tickets |
|---|---|---|---:|
| 1 | The question was always about the first order | copied the first topping 40 times | 50% |
| 2 | The answer was always `pineapple` | said `pineapple` 40 times | 16.7% |
| 3 | Every kind of ticket | tracked the order 40 times | 100% |

Nothing in the first machine's tickets ever rewarded reading the label, so it never learned to. **The data decides what is worth learning.** The machine learns the cheapest rule that fits what it was shown, and a score only tells you which rule when the test could have come out differently.

[Three Suspects](https://harvard-westlake.github.io/Topics/MiniGPT/Capstone/demos/three-suspects.html) ([source](demos/three-suspects.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Name the Three Suspects</strong></summary>

*Concept: Design a ticket on which three explanations of the same perfect score give three different answers.*

![Three boxes labeled Model 1, Model 2 and Model 3, each showing a score of 5 out of 5 on the easy test. Below them a single ticket, A olive B basil question mark B, sends three arrows to three different answers: basil labeled tracked the order, olive labeled copied the first topping, and pineapple labeled said the usual topping.](assets/one-score-three-explanations.svg)

## Task

1. Open [Three Suspects](https://harvard-westlake.github.io/Topics/MiniGPT/Capstone/demos/three-suspects.html). Read the easy test in Step 1 and write down why it cannot tell the three explanations apart.
2. In Step 2, build a ticket on which all three explanations predict different tokens. Write the ticket and the three predictions before you press anything.
3. Press **Ask the three models**. Record which explanation each model matched.
4. Build two more separating tickets and ask again. Read the tally table.
5. In Step 3, name each suspect and press **Check my claims**. Write one sentence on what each model's training tickets must have looked like.

*(Standalone file: [activities/01-name-the-three-suspects.md](activities/01-name-the-three-suspects.md))*

</details>

**Worksheet:** to see if you understand separating tests, do [questions 11.1 to 11.10](WORKSHEET.md).

## <font color="#388bfd">An Experiment Changes One Thing</font>

Your capstone makes one claim and tests it:

> A two-block transformer reading 32 tokens of context predicts held-out text better than a model that reads only the previous token, trained on the same tokens.

A claim this precise, one that evidence could prove wrong, is called a **hypothesis**.

To test a claim like that, every model is trained on the same tokens, measured on the same held-out text, and compared with one thing changed at a time. A comparison run that differs from the main run in exactly one way is called a **control**.

| Change only this | To learn whether |
|---|---|
| Context length (8 against 32) | the archive rewards reading further back |
| Depth (one block against two) | the text needs a second look |
| Width | the machine was short of room |
| Amount of training text | the machine was short of examples |
| Position cards (with and without) | word order carries information here |

The last row takes a part out of the machine instead of changing a size or an amount. An experiment that removes one part to measure what it contributed is called an **ablation**. Chapter 9 ran one when it took away the add-back and recorded what broke.

Two results from earlier chapters show why "the loss went down" is not yet a finding. The first comes from the pizza order history of Chapters 4 to 6. Four models were measured on the same validation text, and each number is a loss, so lower is better:

| Model | Tokens it reads back | Loss on the validation text |
|---|---:|---:|
| Count table | 1 | 0.32155 |
| Count table | 2 | 0.32079 |
| Count table | 3 | 0.32079 |
| The trained network from Chapter 6 | 3 | 0.3222 |

- **Better training is not better use of context.** On the pizza order history, a table that counts one token back scores 0.32155 on the validation text. Tables reading two and three tokens back score 0.32079. The trained network scores 0.3222. That history holds almost nothing past the previous token, so there was nothing for a longer memory to win.
- **More context needs more data.** On Chapter 2's order tickets, with 120 training tickets, a count table's validation loss is best when it reads one token back and worse when it reads further, because most longer contexts were never seen in training. With 2,000 training tickets, the best table reads five tokens back.

A transformer beats the bigram only when the text holds patterns that span more than one token and there is enough of it to learn them. Which of those your archive offers is the thing you are measuring.

**Worksheet:** to see if you understand changing one thing at a time, do [questions 11.11 to 11.19](WORKSHEET.md).

## <font color="#388bfd">What the Evidence Does Not Show</font>

A lower loss shows better next-token prediction on text like the held-out text. Each of the following needs its own evidence.

| Tempting conclusion | Why the loss does not show it | What would |
|---|---|---|
| "It understands recipes." | Three machines above scored perfectly for three different reasons. | A separating test for each rival explanation |
| "What it writes is true." | Fluency is graded. Truth never is. | Checking its statements against a source |
| "It wrote this itself." | A passage copied from training text has very low loss. | Searching the training text for its output |
| "It would work on other writing." | The held-out text came from the same archive. | Held-out text from a different source |
| "The result is solid." | One starting set of dials can be lucky. | The same run from three seeds |

The archive itself is part of the experiment. Record where the text came from, its license, whether the people who wrote it agreed to this use, what you removed, and whose voices are over-represented. A reader needs those facts to judge your result, and the people in the text are owed them. Where a text came from and how it reached you is its **provenance**. Written up as one short description, these facts are a **data card**. The matching description of the trained machine (what it is for, what was measured, and where it stops working) is a **model card**.

These are the names for the ideas in this chapter. Held-out text, memorization, and bits per byte come from earlier chapters, and each of the others is explained above where it first comes up.

| Term | Definition |
|---|---|
| Hypothesis | A claim precise enough that evidence could prove it wrong. |
| Separating test | An example on which two explanations of the same score predict different answers. |
| Control | A comparison run that differs from the main run in exactly one way. |
| Ablation | An experiment that removes one part of the machine to measure what it contributed. |
| Held-out text | Text kept away from training, used only to measure. |
| Memorization | Reproducing training passages instead of using patterns that carry over. |
| Provenance | Where a body of text came from and how it reached you. |
| Data card | A short description of a body of text: its source, contents, uses, and limits. |
| Model card | A short description of a trained machine: its intended uses, its measured results, and its limits. |
| Bits per byte | Loss converted to a unit that stays comparable when two models use different tokens. |

> **Misconception:** Better next-token prediction is not proof of reasoning, factual reliability, or understanding: it is evidence of better statistical modeling of this text.

**Worksheet:** to see if you understand what a lower loss does and does not show, do [questions 11.20 to 11.26](WORKSHEET.md).

## <font color="#388bfd">Worksheet Answers - Part 1</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**Three machines, one perfect score**

1. **11.1:** the same shape; the same loop; the training tickets; guesses that all fit the score.
2. **11.2:** "100%" was measured on each machine's own training tickets: same. "5 out of 5" was measured on the easy test, five tickets like `A pineapple B olive ? A`: same. "40 times" was measured on the 40 separating tickets: different. The three percents were measured on all 120 tickets: different. Only the last two can tell the machines apart.
3. **11.3:** `pineapple` three times. Every explanation predicts the same token, so a right answer fits all three.
4. **11.4:** row by row: `basil`, `olive`, `pineapple` (3); `olive`, `olive`, `pineapple` (2); `pineapple`, `pineapple`, `pineapple` (1); `pineapple`, `mushroom`, `pineapple` (2); `pepperoni`, `onion`, `pineapple` (3). The first ticket and the last ticket separate all three.
5. **11.5:** second; `pineapple`. Any ticket that asks about the second order written and has no pineapple works. One example is `A basil B onion ? B`: tracking says `onion`, copying says `basil`, habit says `pineapple`.
6. **11.6:** 60 tickets, which is 50%. Machine 1.
7. **11.7:** 120 ÷ 6 = 20 tickets. Machine 2, at 16.7%.
8. **11.8:** Machine 1: copy the first topping. Machine 2: say `pineapple`. Machine 3: track the order asked about, because no shortcut fits every kind of ticket.
9. **11.9:** on every one of its training tickets, copying the first topping gave the right answer. Reading the label was never needed, so nothing rewarded it. The data decides what is worth learning.
10. **11.10:** habit, which would be right only 5 times out of 30. Tracking and copying are still tied. Add tickets that ask about the second order written.

**An experiment changes one thing**

1. **11.11:** training text; validation text; test text. The validation text and the test text together are the held-out text.
2. **11.12:** the tokens they are trained on, and the held-out text they are measured on. The claim is wrong if the transformer's loss on that held-out text is equal to or higher than the loss of the model that reads only the previous token. A hypothesis.
3. **11.13:** context length; depth, one block against two; width; the amount of training text; position cards, with and without.
4. **11.14:** nothing about the second block alone. Two things changed at once, so the gain cannot be given to either one. One more run: a two-block machine that reads 8 tokens, or a one-block machine that reads 32. A control.
5. **11.15:** position cards, with and without. An ablation.
6. **11.16:** 0.32155 − 0.32079 = 0.00076. No: two back and three back both score 0.32079. The trained network, at 0.3222.
7. **11.17:** a table that only counts one token back already scores 0.32155, and reading further back gains 0.00076 at most. The network's 0.3222 is not below either table. This history holds almost nothing past the previous token, so a falling loss cannot show that the longer context was used.
8. **11.18:** one; five. Only the amount of training text changed. With 120 tickets, most of the longer contexts in the validation text were never seen in training.
9. **11.19:** the text holds patterns that span more than one token, and there is enough text to learn them.

**What the evidence does not show**

1. **11.20:** better next-token prediction on text like the held-out text. It is not proof of reasoning, factual reliability, or understanding.
2. **11.21:** D, E, C, B, A.
3. **11.22:** low. A machine that reproduces its training text predicts every next token of it well, so memorization looks like skill to the loss. Only a search of the training text finds it.
4. **11.23:** one starting set of dials can be lucky. Three seeds show whether the result holds from different starts.
5. **11.24:** where the text came from; its license; whether the people who wrote it agreed to this use; what you removed; whose voices are over-represented. They are for a reader judging your result, and for the people in the text.
6. **11.25:** the two models cut the same text into different tokens, so one token is a different amount of text in each. Bits per byte.
7. **11.26:** memorization; provenance; data card; model card.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] State a claim about what your machine learned and name an observation that would prove it wrong.
- [ ] Build a separating test on which two explanations of the same score predict different answers.
- [ ] Compare two models on the same held-out text while changing exactly one thing.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Train your machine on a deliberately lopsided slice of your archive and find the shortcut it learned.

---

[Assignment](ASSIGNMENT.md)

← [The Machine Writes](../TrainingAndGeneration/) | Back to [Project Strata](../)
