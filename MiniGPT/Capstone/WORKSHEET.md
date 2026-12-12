<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 11</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">11-capstone</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 11 - The Trial of the Archive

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
<div class="exercise-starter-code__head"><span>Reference (11.1 to 11.26)</span></div>

<div class="exercise-body-text">

No calculator is needed. The only arithmetic is adding, subtracting, and dividing by a small whole number.

The lesson's order tickets, used all through Part 1:

</div>

<div class="exercise-body-code">

```text
A pineapple B olive ? A        the next token should be: pineapple
```

</div>

<div class="exercise-body-text">

- A ticket lists two orders. Each order is a label (`A` or `B`) and then its topping. After the two orders come `?` and the label being asked about. The right answer is that label's topping.
- There are six toppings: `pineapple`, `pepperoni`, `olive`, `mushroom`, `onion`, `basil`. The two toppings on a ticket are always different.
- Either label may be written first, and the question may be about either order. That makes 120 possible tickets.

The lesson's three explanations of one perfect score, with the short names this sheet uses:

| Short name | The explanation | Its answer on any ticket |
| --- | --- | --- |
| Tracking | It tracked the order it was asked about. | The topping of the label after `?` |
| Copying | It copied the first topping on the ticket. | The first topping written |
| Habit | It said the topping it saw most in training. | `pineapple`, every time |

The lesson's results, for three machines of the same shape trained by the same loop:

| Machine | What its training tickets looked like | On the 40 separating tickets | Right on all 120 tickets |
| --- | --- | --- | ---: |
| 1 | The question was always about the first order | copied the first topping 40 times | 50% |
| 2 | The answer was always `pineapple` | said `pineapple` 40 times | 16.7% |
| 3 | Every kind of ticket | tracked the order 40 times | 100% |

</div>
</div>

### Three machines, one perfect score

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- The three machines have: **the same shape** / **three different shapes**.
- They were trained by: **the same loop** / **three different loops**.
- What differed between them: **the number of blocks** / **the training tickets**.
- Before the separating test, the three explanations are: **measured facts** / **guesses that all fit the score**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.2</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Every number in this section was measured on a particular set of tickets. Fill in the middle column. In the last column write **same** if the measurement came out the same for all three machines, and **different** if it did not.

| What the lesson reports | Measured on which tickets? | Same or different? |
| --- | --- | --- |
| "100%" | | |
| "5 out of 5" | | |
| What each machine did "40 times" | | |
| "50%", "16.7%", "100%" | | |

Which of the four measurements can tell the machines apart?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.3</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The easy test is `A pineapple B olive ? A`. Write the token each explanation predicts.

| Tracking | Copying | Habit |
| --- | --- | --- |
| | | |

Why can this ticket not tell the three explanations apart?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.4</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write the token each explanation predicts on each ticket. In the last column, count how many different tokens are in the row.

| Ticket | Tracking | Copying | Habit | Different answers |
| --- | --- | --- | --- | ---: |
| `A olive B basil ? B` | | | | |
| `A olive B basil ? A` | | | | |
| `B pineapple A onion ? B` | | | | |
| `B mushroom A pineapple ? A` | | | | |
| `B onion A pepperoni ? A` | | | | |

Which of the five tickets are separating tests for all three explanations? ________________________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.5</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

A ticket separates all three explanations only when two things are true. Fill in the blanks.

- The question is about the ________________ order written on the ticket, so tracking and copying disagree.
- Neither topping on the ticket is ________________, so habit disagrees with both.

Write a separating ticket of your own that is not in 11.4, and the three predictions.

Ticket: ________________________________ Tracking: ____________ Copying: ____________ Habit: ____________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">11.6</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

On how many of the 120 tickets is the question about the first order written? ________ A machine that always copies the first topping is right on exactly those tickets. What percent of 120 is that? ________ Which machine in the lesson's table has that score? ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">11.7</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Each of the six toppings is the right answer equally often. On how many of the 120 tickets is `pineapple` the right answer? ________ Which machine in the lesson's table is right on exactly those tickets, and what is its score? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.8</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

A machine learns the cheapest rule that fits what it was shown. Write the cheapest rule that fits every training ticket of each machine.

| Machine | What its training tickets looked like | Cheapest rule that fits all of them |
| --- | --- | --- |
| 1 | The question was always about the first order | |
| 2 | The answer was always `pineapple` | |
| 3 | Every kind of ticket | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.9</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Machine 1 scored 100% on its own training tickets, so nothing went wrong in its training. Explain why it still never learned to read the label after `?`.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.10</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate tests their own machine on 30 tickets and it gets all 30 right. Every one of the 30 asks about the first order written, and `pineapple` is the right answer on only 5 of them. Which explanation does this score rule out? ________________ Which two explanations are still tied? ________________ and ________________ What kind of ticket must the classmate add?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

</div>

### An experiment changes one thing

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.11</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Chapter 2 cut the text into three parts before any model was built. Write the part that does each job.

| Job | Part of the text |
| --- | --- |
| The model is built from it | |
| Used to compare runs, as often as you like | |
| Read once, after every decision is made | |

Which two parts together are the held-out text? ________________ and ________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.12</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The lesson's claim is: "A two-block transformer reading 32 tokens of context predicts held-out text better than a model that reads only the previous token, trained on the same tokens." In a fair test of this claim, which two things are the same for both models?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Write a result that would prove the claim wrong.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

A claim precise enough that evidence could prove it wrong is called a ________________.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.13</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

For each question, write the one thing you would change, holding everything else the same.

| To learn whether | Change only this |
| --- | --- |
| the archive rewards reading further back | |
| the text needs a second look | |
| the machine was short of room | |
| the machine was short of examples | |
| word order carries information here | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.14</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate trains a one-block machine that reads 8 tokens and a two-block machine that reads 32 tokens, on the same tokens. The second machine has the lower validation loss. What does that show about the second block alone?

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

Describe one more run that would let the classmate compare with one thing changed at a time.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

A comparison run that differs from the main run in exactly one way is called a ________________.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.15</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

One row of the table in 11.13 takes a part out of the machine instead of changing a size or an amount. Which row? ________________________________ An experiment that removes one part to measure what it contributed is called an ________________.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.16</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The lesson reports these losses on the validation text of the pizza order history. Lower is better.

| Model | Tokens it reads back | Loss on the validation text |
| --- | ---: | ---: |
| Count table | 1 | 0.32155 |
| Count table | 2 | 0.32079 |
| Count table | 3 | 0.32079 |
| The trained network from Chapter 6 | 3 | 0.3222 |

How much lower is the loss when a count table reads two tokens back and not one? ________________ Does reading a third token back lower it again? ________ Which of the four models has the highest loss? ________________________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.17</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate says: "The network's loss went down all through training, and it reads three tokens back, so it learned to use its longer context." Use the numbers in 11.16 to answer them.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.18</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

With 120 training tickets, the count table with the best validation loss reads ________ token(s) back. With 2,000 training tickets, the best one reads ________ tokens back. What one thing was changed between those two results?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Why does reading further back make the validation loss worse when there are only 120 training tickets?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.19</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

A transformer beats the bigram only when two things are both true of the text. Write them.

</div>

<div class="response-box"></div>
</section>

</div>

### What the evidence does not show

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.20</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

A lower loss on the held-out text shows one thing. Write it.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

The lesson names three things it is not proof of: ________________, ________________, and ________________.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.21</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Each tempting conclusion needs its own evidence. Write the letter of the evidence that would support it.

| Tempting conclusion | Letter |
| --- | --- |
| "It understands recipes." | |
| "What it writes is true." | |
| "It wrote this itself." | |
| "It would work on other writing." | |
| "The result is solid." | |

- **A.** The same run from three seeds
- **B.** Held-out text from a different source
- **C.** Searching the training text for its output
- **D.** A separating test for each rival explanation
- **E.** Checking its statements against a source

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">11.22</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

The machine writes a passage that turns out to be copied word for word from its training text. Is the loss on that passage high or low? ________ Why can the loss alone not warn you that the passage was copied?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">11.23</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Why does one training run not make a result solid? What do three seeds add?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.24</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The lesson lists five facts to record about your archive. Write them.

1. ________________________________
2. ________________________________
3. ________________________________
4. ________________________________
5. ________________________________

Name the two groups of people those facts are for.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.25</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Your one change is character tokens against Byte Pair Encoding. Why is the loss per token not a fair way to compare those two models? Which unit from Chapter 2 makes the comparison fair?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.26</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write each term beside its plain meaning: *data card*, *memorization*, *model card*, *provenance*.

| Plain meaning | Term |
| --- | --- |
| Reproducing training passages instead of using patterns that carry over | |
| Where a body of text came from and how it reached you | |
| A short description of a body of text: its source, contents, uses, and limits | |
| A short description of a trained machine: its intended uses, its measured results, and its limits | |

</div>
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
  <p class="callout__text">Part 2 asks the same ideas again on two results tables you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (11.27 to 11.45)</span></div>

<div class="exercise-body-text">

**Both tables in this part are made up for this worksheet.** Nobody trained a machine to get these numbers, and they are not results from the course's machine. Read them the way you would read a report a classmate handed you.

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.27</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| A test on which every explanation predicts the same answer shows that all of the explanations are true. |   |
| A perfect score on a machine's own training examples shows which rule it learned. |   |
| To learn what one setting did, compare two runs that differ in that setting and in nothing else. |   |
| Two models are compared fairly when each one is measured on its own held-out text. |   |
| The test text is read once, after every decision is made. |   |
| A lower loss on held-out text shows that what the machine writes is true. |   |

</div>
</section>

</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (11.28 to 11.34)</span></div>

<div class="exercise-body-text">

**Made-up table 1: the locker cards.** A machine reads cards like this one:

</div>

<div class="exercise-body-code">

```text
L1 blue L2 green ? L1        the next token should be: blue
```

</div>

<div class="exercise-body-text">

A card lists two lockers. Each locker is a label (`L1` or `L2`) and then the color of its lock. After the two lockers come `?` and the label being asked about. There are five colors: `red`, `blue`, `green`, `gold`, `gray`. The two colors on a card are always different, either label may be written first, and the question may be about either locker. That makes 80 possible cards.

The machine scores 100% on its own training cards. It also scores 4 out of 4 on an easy test: the four cards of the form `L1 ____ L2 red ? L2`. Three explanations fit those scores:

| Short name | The explanation |
| --- | --- |
| Reading | It read the label it was asked about and gave that locker's color. |
| Last | It copied the last color on the card. |
| Habit | It said the color it saw most in training, `red`. |

Then the machine was asked six more cards:

| Card | What the card says | The machine said |
| ---: | --- | --- |
| 1 | `L1 blue L2 green ? L1` | `green` |
| 2 | `L2 gold L1 gray ? L2` | `gray` |
| 3 | `L1 green L2 blue ? L2` | `blue` |
| 4 | `L1 red L2 gold ? L1` | `gold` |
| 5 | `L2 gray L1 red ? L1` | `red` |
| 6 | `L2 blue L1 gold ? L2` | `gold` |

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.28</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Two scores were reported before the six cards: 100% on the training cards and 4 out of 4 on the easy test. Explain why neither score can tell the three explanations apart.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.29</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write the color each explanation predicts on each card. In the last column, count how many different colors are in the row.

| Card | Reading | Last | Habit | Different answers |
| ---: | --- | --- | --- | ---: |
| 1 | | | | |
| 2 | | | | |
| 3 | | | | |
| 4 | | | | |
| 5 | | | | |
| 6 | | | | |

Which card is worthless as evidence? ________ Which cards separate all three explanations? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.30</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Count how many of the machine's six answers match each explanation.

| | Reading | Last | Habit |
| --- | ---: | ---: | ---: |
| Answers matched, out of 6 | | | |

Which explanation did the machine follow? ________________ How many of its six answers were right? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.31</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

On card 3 the machine gave the right answer. A classmate counts card 3 as evidence that the machine reads the label. Are they right? Explain.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.32</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Describe training cards for which the rule this machine follows is the cheapest rule that fits all of them. Then say what kind of card must be added to the training cards so that the shortcut stops fitting.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.33</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the table for the 80 possible cards.

| A machine that always | Right on how many of the 80 cards? | Percent of 80 |
| --- | ---: | ---: |
| reads the label asked about | | |
| copies the last color | | |
| says `red` | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.34</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Finish this card so that it separates all three explanations, then write the three predictions.

`L2 gray L1 gold ?` ________ Reading: ____________ Last: ____________ Habit: ____________

</div>
</section>

</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (11.35 to 11.45)</span></div>

<div class="exercise-body-text">

**Made-up table 2: the weather archive.** A classmate's capstone uses an archive of weather reports, 75,000 characters long, with one character as one token. Before training they wrote this claim: "A two-block machine reading 16 tokens of context reaches a lower validation loss than a count table that reads one token back, trained on the same tokens." Every validation loss below was measured on the same 7,500 characters of held-out text, and every run started from seed 1.

| Run | Context length | Blocks | Position cards | Training tokens | Training loss | Validation loss |
| --- | ---: | ---: | --- | ---: | ---: | ---: |
| A, the main run | 16 | 2 | with | 60,000 | 1.52 | 1.84 |
| B | 4 | 2 | with | 60,000 | 1.86 | 1.97 |
| C | 16 | 1 | with | 60,000 | 1.63 | 1.90 |
| D | 16 | 2 | without | 60,000 | 2.11 | 2.27 |
| E | 16 | 2 | with | 15,000 | 0.91 | 2.38 |
| F | 4 | 1 | with | 15,000 | 1.70 | 2.21 |
| Count table, one token back | 1 | none | none | 60,000 | 1.98 | 2.02 |

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.35</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

What is a claim like the classmate's called? ________________ Write the result that would have proved it wrong. Then say whether this table proved it wrong.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.36</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Compare each run with run A. Write how many settings differ, name them, and subtract run A's validation loss.

| Run | How many settings differ from run A? | Which ones? | Validation loss minus run A's |
| --- | ---: | --- | ---: |
| B | | | |
| C | | | |
| D | | | |
| E | | | |
| F | | | |

Which runs are controls for run A? ________________ Using only runs A and F, how much of the gap between them comes from having one block and not two?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.37</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Which run is an ablation? ________ What does its result say about this archive?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.38</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Name the pair of runs that supports each finding.

| Finding | Pair of runs |
| --- | --- |
| This archive rewards reading further back. | |
| This text needs a second look. | |
| With 15,000 training tokens the machine was short of examples. | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.39</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Run E has the lowest training loss in the table and the highest validation loss. Which of those two numbers says how well run E predicts text it has not read? ________________ What is run E most likely doing with its training text, and which setting would have to grow to fix it?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.40</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

The classmate writes: "Run E lost to the count table, 2.38 against 2.02, so on a small archive counting beats the two-block machine." Name the flaw in that comparison, and describe the run that would fix it.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.41</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

The classmate repeats runs A and C from three seeds. Every number is a validation loss.

| Run | Seed 1 | Seed 2 | Seed 3 | Average |
| --- | ---: | ---: | ---: | ---: |
| A, two blocks | 1.84 | 1.80 | 1.88 | |
| C, one block | 1.90 | 1.83 | 1.97 | |

Fill in the two averages. Someone who had only seed 3 of run A and seed 2 of run C would conclude that ________ block(s) is better. Is "the second block helps on this archive" a solid result? Use the six numbers in your answer.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.42</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

The classmate wants to put each statement below in the report. Write the evidence that is still needed for each one.

| Statement | Evidence still needed |
| --- | --- |
| "The machine understands weather." | |
| "Its reports are accurate." | |
| "It wrote this report itself." | |
| "It would write sports reports just as well." | |

A search then finds 40 tokens of the machine's writing, word for word, in the training text. Was the loss on that passage high or low? ________ Which statement in the table does the finding contradict?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">11.43</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The report describes its archive in one line: "Weather reports, 75,000 characters." List four facts about the archive that a reader still needs.

1. ________________________________
2. ________________________________
3. ________________________________
4. ________________________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.44</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

The classmate adds run G. It is the same as run A, except that its tokens come from Byte Pair Encoding. Both runs are measured on the same 7,500 characters of validation text.

| Run | Tokens | Tokens in the validation text | Validation loss per token | Bits per byte |
| --- | --- | ---: | ---: | ---: |
| A | characters | 7,500 | 1.84 | 2.65 |
| G | Byte Pair Encoding | 3,000 | 4.10 | 2.37 |

A classmate says run A predicts better because 1.84 is less than 4.10. Which run predicts the validation text better? ________ Which column shows it? ________________ Why can the two losses per token not be compared?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">11.45</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

Run A beat the count table. Name the two things that must both be true of an archive before that can happen. Then write one thing the classmate may claim from this result, and one thing the result is not proof of.

</div>

<div class="response-box"></div>
</section>

</div>

<footer class="worksheet-footer">
  11 Worksheet - The Trial of the Archive
</footer>
