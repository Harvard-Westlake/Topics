<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 2</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">2-markov-baseline</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 2 - The Reader with One-Step Memory

<header class="worksheet-header">
  <div class="worksheet-header__field"><span class="worksheet-header__label">Name</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Date</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Block</span><span class="worksheet-header__line"></span></div>
</header>

## Part 1: As You Read

<div class="callout">
  <span class="callout__label">Task</span>
  <p class="callout__text">Part 1 follows the lesson. Stop at each <strong>Worksheet</strong> line in the lesson and answer those questions with the page open. Answers to Part 1 are in the Worksheet Answers section near the end of the <a href="README.md">lesson</a>.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (2.1 to 2.27)</span></div>

<div class="exercise-body-text">

Values of $-\ln p$ you will need, so no calculator is required. Add with all four decimal places, then round your total to three.

| $p$ | 1 | $\frac{2}{3}$ | 0.50 | 0.49 | 0.40 | 0.375 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| $-\ln p$ | 0 | 0.4055 | 0.6931 | 0.7133 | 0.9163 | 0.9808 |
| $p$ | $\frac{1}{3}$ | 0.30 | 0.25 | 0.20 | 0.05 | 0.01 |
| $-\ln p$ | 1.0986 | 1.2040 | 1.3863 | 1.6094 | 2.9957 | 4.6052 |

Values of $e^x$, for turning an average loss into a perplexity:

| $x$ | 0.347 | 0.439 | 0.805 | 0.819 | 0.979 | 1.082 | 1.099 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| $e^x$ | 1.41 | 1.55 | 2.24 | 2.27 | 2.66 | 2.95 | 3.00 |

One more constant: $\ln 2 = 0.693$.

The lesson's pizza lines, used all through Part 1:

</div>

<div class="exercise-body-code">

```text
token identifiers:   pineapple = 0    pizza = 1    pepperoni = 2     V = 3

training line:  pineapple  pizza  pepperoni  pizza  pineapple  [0, 1, 2, 1, 0]
held-out line:  pizza  pineapple  pizza  pepperoni  pizza      [1, 0, 1, 2, 1]

alpha = 1
```

</div>

<div class="exercise-body-text">

The model counts the training line. It is graded on the held-out line, which it never counts.

</div>
</div>

### What is actually new here

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- Counting what followed what is: **new in this chapter** / **a review of the Markov chain you built**.
- To forecast the next token, this model may use: **every token so far** / **the current token only**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.2</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The training line has five tokens. They hold ________ moves from one token to the next. Tally each move under the token it started from.

| Current token | Followed by | Times |
| --- | --- | ---: |
| `pineapple` | | |
| `pizza` | | |
| `pizza` | | |
| `pepperoni` | | |

After `pizza`, the tally says ________________ half the time and ________________ half the time.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.3</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The chapter keeps that table and changes three things about how it is used. Fill in the right-hand column.

| | The Markov chain you built | This chapter's bigram model |
| --- | --- | --- |
| What the table is for | Picking one next word | |
| How you know it is good | You read what it wrote | |
| A move it never counted | Can never happen | |

</div>
</section>

</div>

### Grading a forecast: Steps A, B, and C

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.4</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Step A grades the held-out line. Did the tally count that line? ________ The line has five tokens. How many predictions are graded? ________ Which token is not graded, and why?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.5</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Grade the held-out line with the tally's own fractions. There is no smoothing yet. Fill in every cell.

| Current token | What really came next | Probability the tally gave it | $-\ln$ of that probability |
| --- | --- | ---: | ---: |
| `pizza` | `pineapple` | | |
| `pineapple` | `pizza` | | |
| `pizza` | `pepperoni` | | |
| `pepperoni` | `pizza` | | |

Likelihood, the four probabilities multiplied: ________

Total NLL, the last column added up: ________

Average loss, the total divided by the number of predictions: ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.6</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Each move in the construction repairs one problem. Name the problem.

| Move | What it does | The problem it repairs |
| --- | --- | --- |
| Step A: likelihood | Multiplies every next-token probability into one number | |
| Step B: the logarithm | Turns the long multiplication into an addition | |
| Step C: the negative | Multiplies by $-1$ | |
| The average | Divides by the number of predictions | |

</div>
</section>

</div>

### Why this loss, and how to read it

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.7</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- At each prediction a language model gives: **one chosen token** / **a probability for every possible next token**.
- Token identifiers such as 301 and 17 are: **amounts, so their difference means something** / **labels, so their difference means nothing**.
- When this course says "the loss", it means: **the total NLL** / **the average loss**.

Which grade does your second answer rule out: accuracy, or mean squared error? ________________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.8</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The text says *"I drank a glass of milk."* Model A gave `water` 51% and `milk` 49%. Model B gave `concrete` 99% and `milk` 1%.

| Grade | Model A | Model B |
| --- | ---: | ---: |
| Accuracy: 1 if the top guess was `milk`, 0 if not | | |
| NLL: $-\ln$ of the probability given to `milk` | | |

Which grade tells the two models apart? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.9</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Perplexity is $e$ raised to the average loss. Fill in the three blanks.

- Your average loss in 2.5 gives a perplexity of ________.
- A uniform model over a vocabulary of 512 tokens has a perplexity of exactly ________ on any text.
- A model that gives the true next token 100% every time has a perplexity of ________.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.10</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

One yes-or-no answer is one bit. Fill in what each outcome costs.

| Probability the model gave the outcome | $1$ | $\frac{1}{2}$ | $\frac{1}{4}$ | $\frac{1}{8}$ |
| --- | ---: | ---: | ---: | ---: |
| Bits | | | | |

The four graded predictions on the held-out line cost $1 + 0 + 1 + 0$ = ________ bits. Check it from the loss: total NLL ÷ $\ln 2$ = 1.386 ÷ 0.693 = ________.

As plain text the four graded words take 32 bytes, so the model needs 2 ÷ 32 = ________ bits per byte. Plain text costs ________ bits per byte.

Two models use different tokenizers. Which readout compares them fairly? ________________________

</div>
</section>

</div>

### The ladder of three models

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.11</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Each model on the ladder is allowed to know one thing more than the one before it. Write **yes** or **no** in every cell.

| Model | Uses counts from the training text? | Uses the current token? | Uses anything before the current token? |
| --- | --- | --- | --- |
| 1 Uniform | | | |
| 2 Unigram | | | |
| 3 Bigram | | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.12</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write each model's forecast for the token after `pizza`, as fractions, from the training line (`pineapple` twice, `pizza` twice, `pepperoni` once). There is no smoothing yet.

| # | Model | `pineapple` | `pizza` | `pepperoni` |
| ---: | --- | ---: | ---: | ---: |
| 1 | Uniform | | | |
| 2 | Unigram | | | |
| 3 | Bigram | | | |

Model 1's loss minus model 2's loss is the value of knowing ________________________________.

Model 2's loss minus model 3's loss is the value of remembering ________________________________.

</div>
</section>

</div>

### From counts to probabilities

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.13</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The model never sees words, only token identifiers. Write the training line the way the model receives it: [ ____ , ____ , ____ , ____ , ____ ]. The vocabulary size is $V$ = ________. A row of counts is not yet a forecast. What must each row become before the loss can grade it?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.14</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Walk the training line once and fill in the count grid.

| Current token | next is 0 `pineapple` | next is 1 `pizza` | next is 2 `pepperoni` | Row total |
| --- | ---: | ---: | ---: | ---: |
| 0 `pineapple` | | | | |
| 1 `pizza` | | | | |
| 2 `pepperoni` | | | | |

`pineapple` appears twice in the line. Why is its row total 1 and not 2?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.15</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Divide row 1, the moves leaving `pizza`, by its row total.

$P(0 \mid 1)$ = ________ $P(1 \mid 1)$ = ________ $P(2 \mid 1)$ = ________ The three add up to ________.

Write out in words what $P(0 \mid 1)$ is the probability of.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

</div>

### Why smoothing exists

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.16</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Your answer for $P(1 \mid 1)$ in 2.15 was 0. Fill in the blanks, then circle one.

- Before smoothing, one `pizza pizza` in held-out text costs $-\ln 0$ = ________, and that one term makes the whole evaluation ________________.
- The value of $\alpha$ is: **counted from the training text by the model** / **chosen by the person running the experiment**.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.17</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Redo the grid with $\alpha = 1$ and $V = 3$. Every count gains 1 and every row total gains 3. Write each cell as a fraction and as a decimal.

| Current token | next is 0 `pineapple` | next is 1 `pizza` | next is 2 `pepperoni` | Row sum |
| --- | ---: | ---: | ---: | ---: |
| 0 `pineapple` | | | | |
| 1 `pizza` | | | | |
| 2 `pepperoni` | | | | |

$P(1 \mid 1)$ went from 0 to ________, so `pizza pizza` now costs ________. `pineapple` after `pizza` fell from 0.50 to ________.

The numerator gained $\alpha$. Why must the denominator gain exactly $\alpha V$? And did smoothing create probability, or move it?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.18</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Grade the held-out line with all three models, with $\alpha = 1$. The unigram's smoothed forecast is 0.375 for `pineapple`, 0.375 for `pizza`, and 0.25 for `pepperoni`.

| # | Model | Probability it gave each of the four real next tokens | Total NLL | Average loss | Perplexity |
| ---: | --- | --- | ---: | ---: | ---: |
| 1 | Uniform | | | | |
| 2 | Unigram | | | | |
| 3 | Bigram | | | | |

Knowing which tokens are common was worth ________ − ________ = ________. One token of memory was worth ________ − ________ = ________.

With raw fractions the bigram's average loss on this line was 0.347, your answer to 2.5. Now it is ________. What did the extra loss buy?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.19</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

A vocabulary has 50,000 tokens, and the training text has only 10,000 tokens. With $\alpha = 1$ the unigram denominator becomes 10,000 + ________ = ________, and ________ of it is pretend. As $\alpha$ grows, every row flattens toward the ________________ model. Smoothing with $\alpha$ fixed at 1 is called ________________ smoothing.

</div>
</section>

</div>

### The experiment boundary

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.20</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Before any counting, each document is cut into three parts. Fill in the table.

| Part | Does the model count it? | What you use it for |
| --- | --- | --- |
| Training set, the first 80% | | |
| Validation set, the next 10% | | |
| Test set, the last 10% | | |

You try five values of $\alpha$. You keep the one with the lowest ________________ loss. The ________________ loss is read once, after every choice is frozen.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.21</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

`splitDocuments` makes one clean cut at each boundary. It does not deal the lines into three piles at random. Use "stir the sauce" to explain why dealing would make the test score better than the model deserves.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

The last training token and the first validation token were neighbors in the document. Is that pair counted? ________ Is it graded? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.22</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The lesson runs ten order tickets through the tokenizer in two orders. The word `anchovies` is only on the two held-out tickets. Fill in the table from the lesson.

| | Merges learned from all ten tickets | Split first, merges learned from tickets A to H only |
| --- | ---: | ---: |
| Tokens that one held-out ticket becomes | | |
| Predictions graded on that ticket | | |
| Bits per byte | | |

Which column is the honest score, and why? What is it called when information from held-out text reaches the model before it is graded?

</div>

<div class="response-box"></div>
</section>

</div>

### The six methods, and making the model speak

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.23</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The six methods you write fall into four stages. Write **yes** or **no** in the last column.

| Stage | Methods | Does it change the model's counts? |
| --- | --- | --- |
| Count | `UnigramModel.train`, `BigramModel.train` | |
| Forecast | `UnigramModel.probability`, `BigramModel.probability` | |
| Grade | `MarkovRevisited.evaluate` | |
| Speak | `MarkovRevisited.sampleNext` | |

`evaluate` starts at position 1, not position 0. What does that guarantee about the three models' scores?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.24</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

To write the token after `pizza`, the model draws one random number $r$ and walks the smoothed row $[0.40, 0.20, 0.40]$. Fill in the stretch of $r$ that each token owns.

| Token | Probability | Stretch of $r$ it owns |
| --- | ---: | --- |
| 0 `pineapple` | 0.40 | from 0 up to ________ |
| 1 `pizza` | 0.20 | from ________ up to ________ |
| 2 `pepperoni` | 0.40 | from ________ up to 1 |

$r = 0.73$ picks ________________. $r = 0.10$ picks ________________. $r = 0.45$ picks ________________.

After `pizza`, how often does this model write `pizza`? ________________ Could a Markov chain that keeps raw counts ever write it? ________ What does a fixed seed do for you while debugging?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

</div>

### How far back should it read?

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.25</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

All seven tables are built by counting, on the same 120 tickets, and graded on the same 60. What is the one thing that differs from table to table?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Which column shows whether a table predicts tickets it never read? ________________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.26</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Both tickets end in `? A`. What does a reader that looks back one token see on each ticket, and what does that force it to do? How many tokens back must a reader look to tell the two tickets apart?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.27</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Copy two rows from the lesson's table.

| Tokens read back | Rows in the table | Training loss | Validation loss | Validation contexts never seen in training |
| ---: | ---: | ---: | ---: | ---: |
| 1 (your bigram) | | | | |
| 5 | | | | |

Reading five tokens back made the training loss go ________ and the validation loss go ________. Use the number of rows and the number of training tickets to explain why. Then say which table is best with 2,000 training tickets, and what that shows.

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
  <p class="callout__text">Part 2 asks the same ideas again on a line of tokens you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (2.28 to 2.42)</span></div>

<div class="exercise-body-text">

Every question in this part uses a new example: a weather station writes down one word each day. The tables of constants at the top of this worksheet still apply.

</div>

<div class="exercise-body-code">

```text
token identifiers:   sun = 0    fog = 1    rain = 2     V = 3

training line:  sun  sun  sun  fog  fog  rain  sun   [0, 0, 0, 1, 1, 2, 0]
held-out line:  rain  sun  sun  fog  rain  sun       [2, 0, 0, 1, 2, 0]

alpha = 1
```

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.28</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| When the bigram model forecasts the next day, it uses the current token and nothing earlier. |   |
| The count grid is built from the training line and the held-out line together. |   |
| The first token of the held-out line is graded like every other token. |   |
| Grading a line reads the model's probabilities and changes none of its counts. |   |
| Token identifiers are labels: the gap between token 0 and token 2 means nothing. |   |
| The model works out the best value of alpha by counting. |   |
| After the test loss has been read, alpha may still be adjusted. |   |
| Two models that use different tokenizers are compared fairly in bits per byte. |   |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.29</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The training line has seven tokens. They hold ________ moves from one token to the next. Fill in the count grid.

| Current token | next is 0 `sun` | next is 1 `fog` | next is 2 `rain` | Row total |
| --- | ---: | ---: | ---: | ---: |
| 0 `sun` | | | | |
| 1 `fog` | | | | |
| 2 `rain` | | | | |

`sun` appears four times in the line. Why is its row total 3?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Turn row 0, the moves leaving `sun`, into fractions. Do not smooth yet.

$P(0 \mid 0)$ = ________ $P(1 \mid 0)$ = ________ $P(2 \mid 0)$ = ________ The three add up to ________.

Write out in words what $P(1 \mid 0)$ is the probability of.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.30</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Grade the held-out line with the fractions from your count grid. Do not smooth yet. How many predictions are graded? ________

| Current token | What really came next | Probability the count grid gave it | $-\ln$ of that probability |
| --- | --- | ---: | ---: |
| `rain` | `sun` | | |
| `sun` | `sun` | | |
| `sun` | `fog` | | |
| `fog` | `rain` | | |
| `rain` | `sun` | | |

Likelihood: ________

Total NLL: ________

Average loss: ________

Perplexity: ________

Which of the five predictions cost exactly 0 bits, and which one costs exactly 1 bit?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

An outcome a model gave probability $\frac{1}{16}$ costs ________ bits. To change a total NLL into bits, you divide it by the number ________. For this line that comes to 3.17 bits. As plain text the five graded words take 21 bytes, which is ________ bits. Write the division that gives bits per byte: ________ ÷ ________.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.31</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate grades a 5,000-token file by multiplying the probabilities together, and the program prints `0.0` for all three models. Name what went wrong. Then list, in order, the three changes that turn that product into the average loss.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.32</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The station's record really said `rain` next. Model A gave `fog` 60% and `rain` 40%. Model B gave `sun` 95% and `rain` 5%.

| Grade | Model A | Model B |
| --- | ---: | ---: |
| Accuracy: 1 if the top guess was `rain`, 0 if not | | |
| NLL: $-\ln$ of the probability given to `rain` | | |

Which model made the better forecast, and which grade shows it?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.33</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Write each model's forecast for the day after `fog`, as fractions, from the training line. Do not smooth yet.

| # | Model | `sun` | `fog` | `rain` |
| ---: | --- | ---: | ---: | ---: |
| 1 | Uniform | | | |
| 2 | Unigram | | | |
| 3 | Bigram | | | |

Which of the three models give the same forecast no matter what the current token is? ________________________________

What does the drop in loss from model 2 to model 3 measure?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.34</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The count grid says `rain` is never followed by `rain`. Suppose the next held-out line reads `rain rain`. With unsmoothed fractions, what does that one prediction cost, and what does it do to the whole evaluation?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Now smooth the whole grid with $\alpha = 1$. Write each cell as a fraction and as a decimal.

| Current token | next is 0 `sun` | next is 1 `fog` | next is 2 `rain` | Row sum |
| --- | ---: | ---: | ---: | ---: |
| 0 `sun` | | | | |
| 1 `fog` | | | | |
| 2 `rain` | | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.35</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

After smoothing, `rain` then `rain` has probability ________ and costs ________. `sun` after `rain` fell from ________ to ________. Which row moved furthest from its unsmoothed fractions, and why that row?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.36</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Write the unigram's smoothed forecast with $\alpha = 1$: `sun` ________ `fog` ________ `rain` ________. Then grade the held-out line with all three models.

| # | Model | Probability it gave each of the five real next tokens | Total NLL | Average loss | Perplexity |
| ---: | --- | --- | ---: | ---: | ---: |
| 1 | Uniform | | | | |
| 2 | Unigram, $\alpha = 1$ | | | | |
| 3 | Bigram, $\alpha = 1$ | | | | |

Does the ladder hold? ________ Knowing which tokens are common was worth ________. One token of memory was worth ________.

On any text, a uniform model over a vocabulary of 64 tokens has a perplexity of ________. A model that gives the true next token 100% every time has a perplexity of ________.

The bigram's average loss was lower in 2.30 than it is here. Why did smoothing raise it, and what did the model get in return?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.37</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Redo only the `rain` row with $\alpha = 3$: `sun` ________ `fog` ________ `rain` ________. Compared with $\alpha = 1$, did the row move toward the counts or toward the uniform model? ________________ Which loss do you compare to choose $\alpha$: training, validation, or test? ________________ What is smoothing with $\alpha = 1$ called? ________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.38</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A document of 200 tokens is split 80/10/10 with one clean cut at each boundary. Token positions start at 0.

| Part | Positions | Number of tokens | Does the model count it? |
| --- | --- | ---: | --- |
| Training | 0 to ________ | | |
| Validation | ________ to ________ | | |
| Test | ________ to 199 | | |

Is the pair made of token 159 and token 160 counted? ________ Is it graded? ________ How many predictions are graded in the validation part? ________

A classmate chops the document into short pieces and deals them into the three parts at random instead. Why does the test loss come out better than the model deserves?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.39</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

In a long weather record the word `hail` appears many times, but only in the last tenth, which is the test part. A classmate learns the tokenizer's merge rules from the whole record, then splits it, then trains and grades. What is this mistake called? Does it make the test score look better or worse than the model deserves, and why? Write the steps in the correct order.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.40</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

To write the day after `rain`, the model draws one random number $r$ and walks the smoothed `rain` row from 2.34. Fill in the table.

| Token | Probability | Stretch of $r$ it owns |
| --- | ---: | --- |
| 0 `sun` | | from 0 up to ________ |
| 1 `fog` | | from ________ up to ________ |
| 2 `rain` | | from ________ up to 1 |

$r = 0.07$ picks ________. $r = 0.58$ picks ________. $r = 0.91$ picks ________.

Over many draws, what fraction of the days after `rain` come out as `rain`? ________ Did the training line ever show `rain` after `rain`? ________ Two runs use the same seed. What is true of the text they write?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">2.41</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

One record ends `rain fog` and another ends `sun fog`. Write the smoothed bigram forecast for the next day in each case.

| Record ends | `sun` | `fog` | `rain` |
| --- | ---: | ---: | ---: |
| `rain fog` | | | |
| `sun fog` | | | |

Why could the two rows not be different?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

With 3 tokens, a table that reads one token back has at most 3 rows. A table that reads two tokens back has at most ________ rows, and a table that reads five tokens back has at most ________ rows. The seven-token training line holds only ________ predictions that have five tokens before them.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">2.42</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Three count tables were trained on the same 120 order tickets and graded on 60 tickets they never read. The figures are the lesson's own.

| Table | Rows | Training loss | Validation loss |
| --- | ---: | ---: | ---: |
| P | 317 | 0.768 | 1.688 |
| Q | 9 | 1.334 | 1.351 |
| R | 130 | 1.014 | 1.418 |

Put the three tables in order from shortest memory to longest: ________________ Which one predicts new tickets best? ________ The table with the lowest training loss is not that one. Explain why.

</div>

<div class="response-box"></div>
</section>

</div>

<footer class="worksheet-footer">
  2 Worksheet - The Reader with One-Step Memory
</footer>
