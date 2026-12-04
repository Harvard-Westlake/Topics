<div align="center">

# The Trial of the Archive
*<font color="#8b949e">The capstone is an experiment: a claim about what your machine learned, and a test that could prove the claim wrong.</font>*

</div>

---

> The machine writes passages that sound like the archive. That is impressive to look at and weak as evidence. A machine can sound right for a reason you would never accept if you knew it.

## <font color="#388bfd">Question to Carry</font>

> **What did the machine actually learn, and what test could show you are wrong about it?**

## <font color="#388bfd">Three Machines, One Perfect Score</font>

Three machines of the same shape (two blocks, 4,585 dials) were trained by the same loop. Each scores 100% on its own training tickets, and each scores 5 out of 5 on this test:

```text
A pineapple B olive ? A        the next token should be: pineapple
```

Three different explanations fit that score:

- It **tracked the order** it was asked about.
- It **copied the first topping** on the ticket.
- It **said the topping it saw most** in training.

On that test all three explanations give the same answer, so the test cannot tell them apart. Now ask about the second order on a ticket with no pineapple:

```text
A olive B basil ? B        tracking says: basil      copying says: olive      habit says: pineapple
```

A ticket like this is a **separating test**: the explanations disagree, so the answer is evidence. There are 40 such tickets.

| Machine | What its training tickets looked like | On the 40 separating tickets | On all 120 tickets |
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

## <font color="#388bfd">An Experiment Changes One Thing</font>

Your capstone makes one claim and tests it:

> A two-block transformer reading 32 tokens of context predicts held-out text better than a model that reads only the previous token, trained on the same tokens.

To test a claim like that, every model is trained on the same tokens, measured on the same held-out text, and compared with one thing changed at a time.

| Change only this | To learn whether |
|---|---|
| Context length (8 against 32) | the archive rewards reading further back |
| Depth (one block against two) | the text needs a second look |
| Width | the machine was short of room |
| Amount of training text | the machine was short of examples |
| Position cards (with and without) | word order carries information here |

Two results from earlier chapters show why "the loss went down" is not yet a finding:

- **Better training is not better use of context.** On the pizza order history, a table that counts one token back scores 0.32155 on the validation text. Tables reading two and three tokens back score 0.32079. The trained network scores 0.3222. That history holds almost nothing past the previous token, so there was nothing for a longer memory to win.
- **More context needs more data.** With 120 training tickets, a count table's validation loss is best when it reads one token back and worse when it reads further, because most longer contexts were never seen in training. With 2,000 training tickets, the best table reads five tokens back.

A transformer beats the bigram only when the text holds patterns that span more than one token and there is enough of it to learn them. Which of those your archive offers is the thing you are measuring.

## <font color="#388bfd">What the Evidence Does Not Show</font>

A lower loss shows better next-token prediction on text like the held-out text. Each of the following needs its own evidence.

| Tempting conclusion | Why the loss does not show it | What would |
|---|---|---|
| "It understands recipes." | Three machines above scored perfectly for three different reasons. | A separating test for each rival explanation |
| "What it writes is true." | Fluency is graded. Truth never is. | Checking its statements against a source |
| "It wrote this itself." | A passage copied from training text has very low loss. | Searching the training text for its output |
| "It would work on other writing." | The held-out text came from the same archive. | Held-out text from a different source |
| "The result is solid." | One starting set of dials can be lucky. | The same run from three seeds |

The archive itself is part of the experiment. Record where the text came from, its license, whether the people who wrote it agreed to this use, what you removed, and whose voices are over-represented. A reader needs those facts to judge your result, and the people in the text are owed them.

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

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] State a claim about what your machine learned and name an observation that would prove it wrong.
- [ ] Build a separating test on which two explanations of the same score predict different answers.
- [ ] Compare two models on the same held-out text while changing exactly one thing.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Train your machine on a deliberately lopsided slice of your archive and find the shortcut it learned.

---

[Assignment](ASSIGNMENT.md)

← [The Machine Writes](../TrainingAndGeneration/) | Back to [Project Strata](../)
