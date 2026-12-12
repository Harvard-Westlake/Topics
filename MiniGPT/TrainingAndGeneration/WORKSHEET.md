<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 10</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">10-training-and-generation</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 10 - The Machine Writes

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
<div class="exercise-starter-code__head"><span>Reference (10.1 to 10.26)</span></div>

<div class="exercise-body-text">

Values of the natural logarithm and of $e^x$ you will need, so no calculator is required:

| $n$ | 2 | 3 | 4 | 5 | 6 |
| --- | ---: | ---: | ---: | ---: | ---: |
| $\ln n$ | 0.693 | 1.099 | 1.386 | 1.609 | 1.792 |

| $x$ | 0 | −0.5 | −1 | −1.5 |
| --- | ---: | ---: | ---: | ---: |
| $e^x$ | 1.0000 | 0.6065 | 0.3679 | 0.2231 |

The lesson's ticket, with its seven tokens numbered:

</div>

<div class="exercise-body-code">

```text
position   0    1           2    3           4    5    6
token      A    pineapple   B    pepperoni   ?    A    pineapple
```

</div>

<div class="exercise-body-text">

The rules every ticket follows:

- Two orders, labeled `A` and `B`. Either label may be written first.
- Each order has one of six toppings: `pineapple`, `pepperoni`, `olive`, `mushroom`, `onion`, `basil`. The two toppings on a ticket are different.
- Then a question mark, the label being asked about, and that order's topping.

</div>
</div>

### The shift: every position is a flashcard

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- The tickets the machine is graded on were: **written by the machine** / **written before training began**.
- Grading every position gives the machine: **new dials** / **more flashcards from the same ticket**.
- The answer sheet for position 2 is: **the token at position 3 of the same ticket** / **a separate file of answers**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.2</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Here is another ticket: `B olive A basil ? B olive`. Slide it one step against itself and fill in both rows.

| Position | 0 | 1 | 2 | 3 | 4 | 5 |
| --- | --- | --- | --- | --- | --- | --- |
| Input: what the machine reads | | | | | | |
| Target: what it is graded on | | | | | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.3</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The ticket in 10.2 has seven tokens. How many flashcards did the shift make from it? ________ Which of its tokens is never an input? ________________ Which is never a target? ________________

A window holds 32 archive tokens as input. How many flashcards is that? ________ How many archive tokens are read in all, counting the last target? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.4</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

In your table for 10.2, position 2 is graded on `basil`, and `basil` sits in the input row one column to the right. Why can position 2 not simply read it? Name what stops it, and say what the grade would be worth without that.

</div>

<div class="response-box"></div>
</section>

</div>

### The floor: surprise that belongs to the data

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.5</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

In Chapter 9 only one position of each ticket was graded. Which one? ________________ Can the token it must guess be known from the tokens before it? ________ In this chapter, how many positions of a ticket are graded? ________ Can every one of their tokens be known? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.6</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the table for the ticket `B olive A basil ? B olive`. Use the values of $\ln n$ at the top of this sheet.

| Position | The machine has read | It must guess | Can it know? | Best possible loss |
| ---: | --- | --- | --- | ---: |
| 0 | `B` | | | |
| 1 | `B olive` | | | |
| 2 | `B olive A` | | | |
| 3 | `B olive A basil` | | | |
| 4 | `B olive A basil ?` | | | |
| 5 | `B olive A basil ? B` | | | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">10.7</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Where six toppings are equally likely, the best forecast gives each one a chance of ________, and the loss on that chance is $-\ln$ ________ $= \ln$ ________. Where the token can be known, the best forecast gives it a chance of ________, and the loss is ________.

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">10.8</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Add your six best possible losses from 10.6, then divide by 6.

Sum: ________ Average: ________

The lesson's machine reached 0.6825. Is it still learning the tickets, or has it finished? ________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.9</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate says: "The loss stopped at 0.6825, nowhere near 0, so the machine failed." Correct them. Then say what a loss clearly *below* the floor would tell you.

</div>

<div class="response-box"></div>
</section>

</div>

### Writing: the machine reads its own picks

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.10</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair, for a machine that is **writing**.

- An answer sheet: **grades every token** / **does not exist**.
- The dials: **change after each token** / **stay exactly as training left them**.
- The machine reads: **the true archive** / **the start it was given and its own earlier picks**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.11</span><span class="exercise__hint">true / false</span></div>

<div class="exercise-body-text">

Number the three steps of writing in order, 1 to 3. Then circle the step that training never did.

| Statement | T or F |
| --- | --- |
| Draw one token from the forecast. |   |
| Append the token and go around again. |   |
| Read everything written so far and forecast the next token. |   |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.12</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Suppose the machine is given `A`, picks `olive`, and then picks `olive` again, where a label belongs. Is the odd pick erased before the next forecast? ________ Write exactly what the machine reads to make its next forecast: ________________________

During training, what would it have read at that point instead?

</div>

<div class="response-box"></div>
</section>

</div>

### Temperature, and where the facts are kept

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.13</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- Temperature is used: **while training** / **while writing**.
- Changing the temperature changes: **the dials** / **only the forecast the draw is made from**.
- In the lesson's example, the scores the machine computed are `2, 1, 0` at: **temperature 1 only** / **every temperature**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.14</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Work the bottom row of the lesson's table yourself: the scores `2, 1, 0` at temperature 2.

| Step | Token 1 | Token 2 | Token 3 |
| --- | ---: | ---: | ---: |
| The unrestricted scores | 2 | 1 | 0 |
| Divide by the temperature | | | |
| Subtract the largest | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.15</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Read the lesson's table. The likeliest token's chance is ________ at temperature 0.5, ________ at temperature 1, and ________ at temperature 2. If the temperature kept rising, what would all three chances move toward? ________ Does a higher temperature ever change *which* token is the likeliest? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.16</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Why can the machine not divide by a temperature of 0? What does it do instead, and why does that make every ticket identical for a given start?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.17</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Use the lesson's table of 500 tickets written at each temperature.

| Temperature | Not well formed | Well formed but wrong | Well formed and correct |
| ---: | ---: | ---: | ---: |
| 1 | | | |
| 3 | | | |

The dials were the same in both rows. Explain how a higher temperature alone can lead to a ticket that is not well formed.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.18</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Suppose the machine has written `B onion A mushroom ? A`. What must the seventh token be for the ticket to answer its own question? ________________ Was that topping stored in the dials? ________ Where is it, and who put it there?

</div>

<div class="response-box"></div>
</section>

</div>

### Keeping a long run alive

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.19</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The three tools were measured on: **the final machine reading the archive** / **the two-block machine reading tickets**.

Fill in the table. In the last column write **the blame**, **the step**, or **neither**.

| Tool | The failure it answers | What it changes |
| --- | --- | --- |
| Clipping | | |
| Adam | | |
| Checkpoint | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.20</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Two dials have blame 6 and 8, and the limit is 1.

Squares: ________ and ________ Sum: ________ Size, the square root: ________ Every blame is divided by ________ Clipped blame: ________ and ________

Before clipping, the first blame was three quarters of the second. Is it still? ________ What did clipping keep, and what did it cut?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

On another step the blame is 0.3 and 0.4, with the same limit. Its size is ________. What does clipping do to it? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.21</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

The learning rate is 0.01. Plain descent moves a dial by the learning rate times its blame: down for a positive blame, up for a negative one. Fill in where each dial lands.

| Dial | Starts at | Blame | After one step of plain descent | After Adam's first step |
| --- | ---: | ---: | ---: | ---: |
| P | 0.50 | 3.2 | | |
| Q | 0.50 | −0.004 | | |

Under plain descent, how many times as far as Q did P move? ________ Under Adam? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.22</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Adam's running averages count the newest steps the most. To see the idea by hand, use plain averages over four steps.

| Dial | Blame on steps 1 to 4 | Average of the blame | Average of the squares | Square root of that | First average ÷ the square root |
| --- | --- | ---: | ---: | ---: | ---: |
| Steady | 2, 2, 2, 2 | | | | |
| Flipping | 2, −2, 2, −2 | | | | |

Which dial takes full steps? ________________ Why is it sensible for the other one to take small steps?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.23</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Use the lesson's measurements. Plain descent is too slow at a learning rate of ________ and kills half the starts at ________. Adam passes in at least five starts of six from ________ to ________. Does Adam remove the choice of a learning rate? Give the measurement that settles it.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.24</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

List the six things the lesson's checkpoint holds.

1. ________________ 2. ________________ 3. ________________ 4. ________________ 5. ________________ 6. ________________

A different checkpoint saved only the first three on the lesson's list. After a reload, would the machine's forecasts match the ones before the save? ________ Would its next 20 training losses match an uninterrupted run? ________ Why?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.25</span><span class="exercise__hint">answer</span></div>

<div class="exercise-body-text">

Draw a line from each name to what it means.

| Name | Meaning |
| --- | --- |
| Autoregressive | Always taking the likeliest token |
| Input-target shift | Scaling all the blame down together when its size passes a limit |
| Greedy decoding | Producing one token at a time and feeding each one back in |
| Gradient clipping | Using a window as input and the same window moved one token later as the targets |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.26</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The lesson warns that a machine can write "bake at 900 degrees for an hour" as smoothly as a real instruction. What did training reward: text that is true, or text that continues the way the archive does? What does that mean for someone reading fluent writing?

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
  <p class="callout__text">Part 2 asks the same ideas again on examples you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (10.27 to 10.42)</span></div>

<div class="exercise-body-text">

Most questions in this part use a new kind of ticket, from a lunch counter:

</div>

<div class="exercise-body-code">

```text
position   0    1      2    3       4    5       6    7    8
token      X    soup   Y    fries   Z    beans   ?    Y    fries
```

</div>

<div class="exercise-body-text">

The rules every lunch ticket follows:

- The counter sells five sides: `soup`, `salad`, `fries`, `rice`, `beans`.
- A ticket lists three orders, always labeled `X`, `Y`, `Z` in that order. The three sides on a ticket are all different.
- Then a question mark, one of the three labels, and that order's side.
- Customers choose freely: every side still allowed, and every label that could be asked about, is equally likely.

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.27</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| Grading every position of a ticket adds new dials to the machine. |   |
| The causal mask is what lets every position be graded in one pass. |   |
| Every position of a ticket asks for a token that can be known from the tokens before it. |   |
| While it writes, the machine is graded against an answer sheet after every token. |   |
| While it writes, an odd pick stays on the page and is read at every later step. |   |
| Raising the temperature changes the dials. |   |
| Clipping and Adam act while the machine trains, not while it writes. |   |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.28</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Slide the lunch ticket one step against itself and fill in both rows.

| Position | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Input | | | | | | | | |
| Target | | | | | | | | |

How many flashcards does this ticket make? ________ A training window holds 16 archive tokens as input. How many flashcards is that? ________ How many archive tokens are read in all? ________ This move is called the input-target ________________.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.29</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Fill in the table for the lunch ticket.

| Position | It must guess | Can it know? | Best possible loss |
| ---: | --- | --- | ---: |
| 0 | | | |
| 1 | | | |
| 2 | | | |
| 3 | | | |
| 4 | | | |
| 5 | | | |
| 6 | | | |
| 7 | | | |

Average over the eight positions: ________

Explain where your number for position 0 comes from.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.30</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A run on lunch tickets stops falling at a loss just above your average from 10.29. A classmate says it failed, because the loss is nowhere near 0. Correct them.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

Suppose another run leaves out the causal mask, and its loss falls far below your average. What could each position read? Name the problem, and say what that loss is worth.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.31</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write the three steps the machine repeats while it writes.

1. ________________________ 2. ________________________ 3. ________________________

Which step did training never do? ________ Producing one token at a time and feeding each one back in is called ________________.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.32</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Suppose a machine trained on lunch tickets is given `X`, and the page now reads `X rice Y soup Z beans ? Z`. Every token after the first `X` was its own pick. What must the last token be for the ticket to answer its own question? ________________ Is that side stored in the dials? ________ Where is it, and who put it there?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.33</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Suppose a small machine has three tokens to choose from, with unrestricted scores `soup` 3, `rice` 1, `beans` 0. Fill in its forecast at temperature 2.

| Step | `soup` | `rice` | `beans` |
| --- | ---: | ---: | ---: |
| The unrestricted scores | 3 | 1 | 0 |
| Divide by the temperature | | | |
| Subtract the largest | | | |
| Raise $e$ to each | | | |
| Divide by the total, which is ________ | | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.34</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

At temperature 1 the same scores give the forecast `0.844, 0.114, 0.042`. Which forecast is flatter, that one or yours from 10.33? ________________ Is `soup` the likeliest token in both? ________

At temperature 0, the machine reaches this forecast in 100 tickets that all started the same way. In how many does it write `soup`? ________ Taking the likeliest token every time is called ________________ decoding.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.35</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The lesson's trained machine wrote 500 tickets at each temperature. At temperature 1.5, all 500 were well formed and correct. At temperature 2, 499 were well formed and 494 of those were correct.

At temperature 2, how many tickets were well formed but wrong? ________ How many were not well formed? ________

The dials were identical at both temperatures. Explain what changed, and how it can end in a wrong ticket.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.36</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Three dials have blame `2, −4, 4`, and the limit is 3.

Size of the blame: ________ Clipped blame: ________, ________, ________ Size after clipping: ________

Scaling all the blame down together like this is called gradient ________________.

On another step the blame is `0.6, −0.8`, with the same limit. Its size is ________. What does clipping do to it? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.37</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

The learning rate is 0.002. Fill in where each dial lands.

| Dial | Starts at | Blame | After one step of plain descent | After Adam's first step |
| --- | ---: | ---: | ---: | ---: |
| R | 1.300 | −40 | | |
| S | −0.700 | 0.5 | | |

Which dial did plain descent move farther, and how many times as far? ________________ Which dial did Adam move farther? ________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.38</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Use plain averages over four steps in place of Adam's running averages.

| Dial | Blame on steps 1 to 4 | Average of the blame | Average of the squares | Square root of that | First average ÷ the square root |
| --- | --- | ---: | ---: | ---: | ---: |
| G | 0.5, 0.5, 0.5, 0.5 | | | | |
| H | 4, −4, −4, 4 | | | | |

Which dial has the larger blame? ________ Which takes the larger steps under Adam? ________ Explain why.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.39</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

On the lesson's two-block machine, plain descent was too slow at a learning rate of 0.01 and killed half the starts at 0.3. Adam passed in at least five starts of six from 0.001 to 0.01, and died in six starts of six at 0.1. A classmate says: "With Adam, the learning rate no longer matters." Answer them with one of these measurements, then say what Adam did change.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">10.40</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

A checkpoint must let a run continue as if nothing happened. Besides every dial, name the five other things the lesson's checkpoint holds.

1. ________________ 2. ________________ 3. ________________ 4. ________________ 5. ________________

After a reload, the machine's first forecast differs from the saved machine's in the sixth decimal place. Does the checkpoint pass? ________ State the test it must meet.

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.41</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Suppose the lunch machine writes `X fries Y soup Z rice ? X fries`. The ticket is well formed and answers its own question correctly, and nobody at the counter ever placed that order. Is the ticket evidence that the order happened? ________ What is fluent writing evidence of, and what is it not evidence of?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">10.42</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The chapter opened with a question: what changes when the machine reads its own writing instead of the archive? Answer it. Use the words *answer sheet* and *odd pick*.

</div>

<div class="response-box"></div>
</section>

</div>

<footer class="worksheet-footer">
  10 Worksheet - The Machine Writes
</footer>
