<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 9</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">9-transformer-block</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 9 - A Team of Readers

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
<div class="exercise-starter-code__head"><span>Reference (9.1 to 9.20)</span></div>

<div class="exercise-body-text">

Values you will need, so no calculator is required:

| Calculation | $\sqrt{12.5}$ | $3 \div 3.5355$ | $4 \div 3.5355$ | $\sqrt{25}$ |
| --- | ---: | ---: | ---: | ---: |
| Value | 3.5355 | 0.8485 | 1.1314 | 5 |

The lesson's ticket, used all through Part 1:

</div>

<div class="exercise-body-code">

```text
position:   0    1            2    3            4    5
token:      B    pepperoni    A    pineapple    ?    A

the next token should be: pineapple
```

</div>

<div class="exercise-body-text">

A ticket holds two orders. Each order is a label, `A` or `B`, and then its topping. Position 4 is the question mark. Position 5 names the order being asked about, and it is called the asking position.

</div>
</div>

### One look is not enough

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- Chapter 7's training tickets wrote: **Order A first, every time** / **either order first**.
- This chapter's tickets write: **Order A first, every time** / **either order first**.
- In one round of attention, the positions run: **one after another** / **all at the same moment**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.2</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Read the ticket the way a person would, and fill in the two looks.

| Look | Position doing the looking | Position it looks at | What it comes away with |
| --- | --- | --- | --- |
| First | position 3, `pineapple` | | |
| Second | position 5, the asking `A` | | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">9.3</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The second look needs something the first look made. What is it, and why can it not be read during the same round of attention that writes it?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">9.4</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Chapter 7's head never took the first look, and it still answered every ticket that wrote Order A first. What did it do instead, and why does that fail on the ticket above?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.5</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Here are the lesson's measurements on shuffled tickets, after 400 steps, from six starting dials each.

| Machine | Dials | Right on its training tickets | Right on never-seen tickets |
| --- | ---: | --- | --- |
| One block | 2,489 | 49% to 51% in all six starts | 33% to 50% |
| Two blocks | 4,585 | 100% in all six starts | 96% to 100% |

Every ticket holds two toppings. A machine that picks one of the two by flipping a coin is right about ________ % of the time. Which machine's row looks like that? ________________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">9.6</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Given 2,000 steps, one start of the one-block machine reached 72% on its training tickets and 46% on never-seen tickets. Is it learning the rule or memorizing a list? Say how the two numbers show it.

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">9.7</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Finish the sentence, then answer. "Depth is composition" means the second block reads ________________________________. How many blocks does this course's standard machine have? ________

</div>
</section>

</div>

### Inside one block: move, then compute

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.8</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The feed-forward network runs once at every position. Circle one in each pair.

- Its dials are: **the same at every position** / **different at every position**.
- Working at position 3, it may read: **only the card at position 3** / **the card at position 3 and the cards to its left**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.9</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Write **A** for attention or **F** for the feed-forward network beside each statement.

| Statement | A or F |
| --- | --- |
| Moves information from earlier positions into this one | |
| Computes something new from one position's card | |
| Can never see any other position | |
| Can never compute anything new from what it moved | |
| Is Chapter 5's network: weigh and add, gate, weigh and add | |
| Is the only place positions talk | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.10</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

On the lesson's ticket, the token at position 1 is changed from `pepperoni` to `olive`, and nothing else is touched.

Working by itself, the feed-forward part can change the card at which positions because of that edit? ________________

Which part has to run before position 5 can find out about the edit? ________________

Can position 0 ever find out about the edit? ________ Which rule from Chapter 3 says so?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.11</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The feed-forward network is weigh and add, gate, weigh and add. Count the dials in a tiny one: a card of 2 numbers goes into 3 gated units, and the 3 units go back to a card of 2 numbers. Each weigh and add has one weight for every pair of an input and an output, and one bias for every output.

| Layer | Weights | Biases |
| --- | ---: | ---: |
| First weigh and add: 2 numbers into 3 units | | |
| Second weigh and add: 3 units into 2 numbers | | |

Total dials: ________ A ticket has 6 positions. How many feed-forward dials does the block need to serve all 6? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.12</span><span class="exercise__hint">choose / explain</span></div>

<div class="exercise-body-text">

A card's width is how many numbers it holds. With a card width of 32 and four heads, each head works with ________ numbers, and the four results set side by side hold ________ numbers.

Circle every head count that a card width of 32 allows: **1** / **2** / **3** / **4** / **5** / **8**

One head can track "whose topping am I" while another tracks "what came just before me". What does each head have of its own that lets it look for something different?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">9.13</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

One block runs six steps. Steps 1 and 4 are filled in. Write the other four.

| Step | What happens |
| --- | --- |
| 1 | rescale the card |
| 2 | |
| 3 | |
| 4 | rescale the card |
| 5 | |
| 6 | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">9.14</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Use the Dials column in 9.5. How many dials does the second block add? ________

Some dials sit outside every block: the token cards and position cards going in, and the dials that turn the final card into scores for the next token. How many dials sit outside the blocks? ________

</div>
</section>

</div>

### Two stabilizers, each answering a failure

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.15</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The lesson takes a stabilizer away and measures what breaks.

- Both tests were run on the: **one-block machine** / **two-block machine**.
- Each test took away: **one stabilizer** / **both stabilizers at once**.
- In the test that took away normalization, the learning rate was also raised from ________ to ________.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.16</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The add-back, by hand. A card holds `[3, 4]`. A part reads it, and the part's result is `[0.5, −1]`.

| What is done with the result | The card afterward |
| --- | --- |
| It is added to the card (the add-back) | |
| It replaces the card | |

Which of the two cards afterward still depends on the 3 and the 4? ________________ What is the add-back called? ________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">9.17</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

With the add-back taken away, two of the six starts never fit their own training tickets (91% and 50%), and never-seen tickets landed anywhere from 8% to 96%. With it put back, all six fit, and never-seen tickets landed at 96% to 100%. What extra work does a block have when it replaces the card? On the way back, what travels down the add-back path, and where does it go?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.18</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Normalize the card `[3, 4]` the lesson's way, by root mean square.

| Step | Card `[3, 4]` |
| --- | --- |
| Square every number | |
| Average the squares | |
| Take the square root: this is the card's size | |
| Divide the card by its size | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.19</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The card `[30, 40]` is the same card with every number ten times larger. Without doing the arithmetic, write its normalized card: ________________ What survives normalization, and what is thrown away?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Now a card the lesson did not show, `[1, 7]`. Mean of the squares: ________ Size: ________ Normalized card: ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.20</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

With normalization taken away and the learning rate at 0.5, every start became "not a number" by step 5. Fill in the loop behind that.

One large step makes large dials, which make large ________, which make large ________, which makes the next ________ larger still. Normalization breaks the loop by dividing each ________ by its own size before a part reads it.

Now name the stabilizer that answers each failure.

| Failure the lesson measured | Stabilizer that answers it |
| --- | --- |
| Some starts never fit their own training tickets | |
| The blame grows until the numbers become "not a number" | |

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
  <p class="callout__text">Part 2 asks the same ideas again on a ticket and on cards you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (9.21 to 9.32)</span></div>

<div class="exercise-body-text">

The questions about a ticket in this part use this new one:

</div>

<div class="exercise-body-code">

```text
position:   0    1        2    3        4    5
token:      B    onion    A    basil    ?    B
```

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.21</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| In this chapter every training ticket writes Order A first. |   |
| In one round of attention, a position can read a note that another position writes during that same round. |   |
| The feed-forward network uses the same dials at every position. |   |
| Working at position 4, the feed-forward network can read the card at position 1. |   |
| Each stabilizer was tested by taking it away from the two-block machine, one stabilizer at a time. |   |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.22</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Chapter 7's head learned a spot for each label, not a way to find a label: Order A's topping at position 1, Order B's topping at position 3. Which topping would it name on this ticket? ________________ Which token should really come next? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.23</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Fill in the two looks that find the right answer on this ticket.

| Look | Block it happens in | Position doing the looking | Position it looks at | What it comes away with |
| --- | --- | --- | --- | --- |
| First | | | | |
| Second | | | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">9.24</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate says: "One block is enough if it has two heads. One head takes the first look and the other head takes the second." Correct them.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">9.25</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

The lesson measured a one-block machine on shuffled tickets. After 400 steps it was right on 49% to 51% of its own training tickets. Given 2,000 steps, one start in six reached 72% on its training tickets and 46% on never-seen tickets. A classmate says: "So it only needs more steps." Use the numbers 72% and 46% to answer them, and say what the machine is missing.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.26</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Write the six steps of one block in the order they run. Beside each, write **M** if it moves information between positions, **C** if it computes at one position, or **S** if it is a stabilizer.

| Step | What happens | M, C, or S |
| --- | --- | --- |
| 1 | | |
| 2 | | |
| 3 | | |
| 4 | | |
| 5 | | |
| 6 | | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">9.27</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

On the new ticket, the token at position 3 is changed from `basil` to `olive`, and nothing else is touched. The two-block machine reads both versions.

| Moment | Positions whose cards can differ between the two versions |
| --- | --- |
| Before any block runs | |
| After block 1's attention | |
| After block 1's feed-forward network | |

Which positions can never differ, however many blocks run? ________________ Why?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.28</span><span class="exercise__hint">choose</span></div>

<div class="exercise-body-text">

A card is 12 numbers wide. Circle every head count it allows: **2** / **3** / **5** / **6** / **8**

With three heads, each head works with ________ numbers. Each head has its own ________________, ________________, and ________________ dials.

Now a smaller card, 4 numbers wide, with two heads. Head 1 hands back `[2, −1]` and head 2 hands back `[0, 3]`. Set side by side, the result of the attention part is [ ________ , ________ , ________ , ________ ].

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">9.29</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The card that went into that attention part was `[1, 0, −2, 5]`. Use your result from 9.28.

| What is done with the result | The card afterward |
| --- | --- |
| It is added to the card | |
| It replaces the card | |

What is the first row called? ________________ The lesson measured that without it, two of six starts never fit their own training tickets. Explain why replacing the card makes a block's job harder, and what the path does for blame on the way back.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.30</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Normalize the card `[1, 5, 7]` by root mean square.

| Step | Card `[1, 5, 7]` |
| --- | --- |
| Square every number | |
| Average the squares | |
| Take the square root: this is the card's size | |
| Divide the card by its size | |

Another card holds `[10, 50, 70]`. Write its normalized card: ________________ What did normalization keep, and what did it throw away?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">9.31</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

A small machine has a card width of 4. Its feed-forward network sends the 4 numbers into 6 gated units, and the 6 units back to 4 numbers. Each weigh and add has one weight for every pair of an input and an output, and one bias for every output.

| Layer | Weights | Biases |
| --- | ---: | ---: |
| First weigh and add: 4 numbers into 6 units | | |
| Second weigh and add: 6 units into 4 numbers | | |

Feed-forward dials in one block: ________ A ticket has 6 positions. Feed-forward dials the block needs to serve all 6: ________

The attention part of each block has 64 dials, and 90 dials sit outside the blocks. Total dials with one block: ________ Total dials with two blocks: ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">9.32</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Name the stabilizer that answers each failure.

| Failure the lesson measured | Stabilizer that answers it |
| --- | --- |
| The size of the blame passes 4,000, and every start becomes "not a number" by step 5 | |
| Two of six starts never fit their own training tickets | |

Explain the loop behind the first failure, starting from one large step. Then say exactly what its stabilizer does to break the loop.

</div>

<div class="response-box"></div>
</section>

</div>

<footer class="worksheet-footer">
  9 Worksheet - A Team of Readers
</footer>
