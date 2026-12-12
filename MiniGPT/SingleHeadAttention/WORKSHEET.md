<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 7</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">7-single-head-attention</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 7 - Learning What to Look For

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
<div class="exercise-starter-code__head"><span>Reference (7.1 to 7.20)</span></div>

<div class="exercise-body-text">

Values of $e^x$ and of $-\ln p$ you will need, so no calculator is required. Keep four decimal places while you work.

| $x$ | 0 | −0.1244 | −0.245 | −0.25 | −0.5 | −1 | −2 | −4 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| $e^x$ | 1.0000 | 0.8830 | 0.7827 | 0.7788 | 0.6065 | 0.3679 | 0.1353 | 0.0183 |

| $p$ | 0.500 | 0.531 | 0.561 |
| --- | ---: | ---: | ---: |
| $-\ln p$ | 0.693 | 0.633 | 0.578 |

The lesson's ticket, used all through Part 1:

</div>

<div class="exercise-body-code">

```text
position:   0    1            2    3            4    5
token:      A    pineapple    B    pepperoni    ?    A     <- asking position
```

</div>

<div class="exercise-body-text">

It reads: Order A had pineapple, Order B had pepperoni, which topping was on Order A? The token that should come next is `pineapple`.

</div>
</div>

### Nobody labels where to look

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- After the machine makes its forecast, it is told: **which position it should have looked at** / **only which token came next**.
- Before the first nudge, the dial holds: **0, so neither topping is favored** / **a number a person picked to favor `pineapple`**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.2</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

The one-dial spotlight scores only the two positions that hold a topping. Run it forward with the dial at 0.

| Step | Position 1: `pineapple` | Position 3: `pepperoni` |
| --- | ---: | ---: |
| The scores: they differ by the dial | 0 | 0 |
| The look: softmax of the scores | | |
| The blend: one slot per topping | | |
| The forecast: softmax of the blend | | |

The next token turns out to be `pineapple`. The loss is $-\ln$ of the chance the forecast gave it: $-\ln($ ________ $)$ = ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.3</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Follow the blame from the loss back to the dial. Fill in each link at dial = 0.

| Link in the chain | Its sensitivity | At dial = 0 |
| --- | --- | ---: |
| loss, back to the forecast | forecast minus answer sheet | ________ − ________ = ________ |
| forecast, back to the look | a look that leaves one topping arrives at the other | ________ |
| look, back to the dial | look × (1 − look) | ________ × ________ = ________ |

Blame on the dial = ________ × ________ × ________ = ________

Which rule from Chapter 6 says to multiply the three? ________________

Check the last link the Chapter 4 way, with a wiggle. With the dial at +0.01 the look at position 1 is 0.5025. With the dial at −0.01 it is 0.4975. Slope = ( ________ − ________ ) ÷ 0.02 = ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.4</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Take one nudge at a learning rate of 1.

New dial = old dial − learning rate × blame = ________ − ________ × ( ________ ) = ________

The two scores now differ by the new dial. Run softmax to get the new look.

| Step | Position 1: `pineapple` | Position 3: `pepperoni` |
| --- | ---: | ---: |
| The scores | | 0 |
| Subtract the largest score | | |
| Raise $e$ to each | | |
| Divide by the total, which is ________ | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.5</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

The new look is the new blend. Run softmax on the blend to get the new forecast, then grade it.

| Step | `pineapple` | `pepperoni` |
| --- | ---: | ---: |
| The blend | | |
| Subtract the largest | | |
| Raise $e$ to each | | |
| Divide by the total, which is ________ | | |

New loss = $-\ln($ ________ $)$ = ________ Is that larger or smaller than the loss in 7.2? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.6</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

Go back to dial = 0. Suppose the next token had been `pepperoni`. The answer sheet now holds 0 for `pineapple`, so the first link is $0.5 - 0 = +0.5$.

Blame on the dial = ________ × ________ × ________ = ________ New dial at a learning rate of 1 = ________

Which position does the look move toward? ________ What does positive blame tell a dial to do?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">7.7</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

After the nudge in 7.4 the look at position 1 rose from 50% to 56.2%. Who told the machine that position 1 was the right place to look? What was the only message it received?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">7.8</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

`HashMap.get` either returns an entry or it does not. Why can blame not improve it by small nudges? Which Chapter 3 calculation made the spotlight's lookup soft?

</div>

<div class="response-box"></div>
</section>

</div>

### Three learned roles, one old pipeline

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.9</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

For each part of the spotlight, write what this chapter does with it: **learned** or **unchanged**.

| Part of the spotlight | In Chapter 3 | In this chapter |
| --- | --- | --- |
| The numbers on each card | typed in by a person | |
| The query and the key behind each score | the same stat card, used twice | |
| The causal mask | removes the cards to the right | |
| Softmax | turns the scores into weights | |
| The blend | mixes the values by the weights | |

How many backward formulas do you write by hand in this chapter? ________ Which Chapter 6 method delivers blame to every dial? ________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.10</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

Fill in the three roles.

| Role | Plain meaning | In `HashMap` terms |
| --- | --- | --- |
| Query | | |
| Key | | |
| Value | | |

At one position, are the query, the key, and the value made from three different cards, or from the same card? ________________ What makes the three differ?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.11</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The token `A` sits at position 0 and at position 5 of the ticket. A card is the token card plus the position card, added slot by slot. Use these made-up cards, 4 numbers wide:

</div>

<div class="exercise-body-code">

```text
token card for A:               [1, 0, 2, 0]
position card for position 0:   [0, 1, 0, 0]
position card for position 5:   [2, 0, −1, 1]
```

</div>

<div class="exercise-body-text">

| | slot 0 | slot 1 | slot 2 | slot 3 |
| --- | ---: | ---: | ---: | ---: |
| Card for `A` at position 0 | | | | |
| Card for `A` at position 5 | | | | |

Are the two cards the same? ________ With no position cards, would they be? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.12</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Here is a paper head, small enough to run by hand. Its numbers were picked to be easy. A real head learns its own. The head width is 4. The query dials turned the card at position 5 into the query `[2, 0, 1, 2]`. The key dials turned each position's card into the key shown. Three rows are done for you.

| Position | Token | Key | query · key | Score: dot product ÷ √(head width) |
| --- | --- | --- | ---: | ---: |
| 0 | `A` | `[0, 1, 0, 0]` | 0 | 0 |
| 1 | `pineapple` | `[2, 0, 2, 1]` | | |
| 2 | `B` | `[0, 3, 0, 0]` | 0 | 0 |
| 3 | `pepperoni` | `[2, 1, 2, −1]` | | |
| 4 | `?` | `[0, 2, 0, 0]` | 0 | 0 |
| 5 | `A` | `[−1, 0, 2, 0]` | | |

Every dot product here was divided by ________. The lesson's measured head has head width 8. What are its dot products divided by? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.13</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Position 5 is the last position, so the causal mask removes nothing from its row. Run softmax on your six scores from 7.12. Round the last row to three decimal places.

| Step | pos 0 | pos 1 | pos 2 | pos 3 | pos 4 | pos 5 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| The scores | | | | | | |
| Subtract the largest score | | | | | | |
| Raise $e$ to each | | | | | | |
| Divide by the total, which is ________ | | | | | | |

What share of the look lands on the correct topping? ________

Now stand at position 3 instead. Which positions does the causal mask remove? ________________ If the token at position 5 changed, would position 3's row of weights change? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.14</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The value dials turned each position's card into a value. On this paper head only the two toppings hand anything over:

</div>

<div class="exercise-body-code">

```text
value at position 1 (pineapple):   [1, 0, 1, 0]
value at position 3 (pepperoni):   [0, 1, 1, 0]
value at every other position:     [0, 0, 0, 0]
```

</div>

<div class="exercise-body-text">

Blend the values, using your weights from 7.13.

Blend = [ ________ , ________ , ________ , ________ ]

The output dials turn that blend into `[1, −1, 0, 2]`, and the head adds it to the card at position 5, which is your second answer to 7.11. What does position 5 hold now?

[ ________ , ________ , ________ , ________ ]

What would position 5 have lost if the output had replaced the card?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.15</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

Here are two tickets:

</div>

<div class="exercise-body-code">

```text
A pineapple B pepperoni ? A        should say: pineapple
A pepperoni B pineapple ? A        should say: pepperoni
```

</div>

<div class="exercise-body-text">

A head with no position cards gives both the same forecast. Why? Then explain where the lesson's measured 50% on the training tickets comes from.

</div>

<div class="response-box"></div>
</section>

</div>

### A rule or a list?

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.16</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- In every training ticket, the order written first is: **always Order A** / **Order A or Order B**.
- Training grades: **every token of the ticket** / **only the token after the question**.
- The 12 never-seen tickets are used: **to nudge the dials** / **only as a test**.

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.17</span><span class="exercise__hint">compute</span></div>

<div class="exercise-body-text">

Count the tickets.

Every ticket: ________ toppings for Order A × ________ toppings left for Order B × ________ labels to ask about = ________

Never seen: ________ held-out pairings × ________ orders of the two toppings × ________ labels to ask about = ________

Left to train on: ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.18</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The head has 457 dials and trains on 48 tickets. Why does "100% on the training tickets" not show that it learned a rule? Which row of the lesson's results table does show it, and why?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.19</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Swap the two toppings in the ticket `A olive B basil ? A`.

New ticket: ________________________________ Correct next token: ________

The lesson's head answers both tickets correctly. Did any dial change between the two? ________

The dials hold ________________________. The ticket holds ________________________.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.20</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Rewrite `A olive B basil ? A` with Order B written first and the same facts.

New ticket: ________________________________ Correct next token: ________ What the lesson's head names: ________

Which position did the head take its answer from, and why that one? What did it learn in place of "find the label"?

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

Finding a label and then stepping to the token after it takes ________ looks. One head makes ________.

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
  <p class="callout__text">Part 2 asks the same ideas again on a ticket you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (7.21 to 7.32)</span></div>

<div class="exercise-body-text">

Every question in this part uses this new ticket:

</div>

<div class="exercise-body-code">

```text
position:   0    1        2    3           4    5
token:      A    olive    B    mushroom    ?    B     <- the asking position
```

</div>

<div class="exercise-body-text">

It reads: Order A had olive, Order B had mushroom, which topping was on Order B? The token that should come next is `mushroom`.

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.21</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| During training the machine is told which position holds the answer. |   |
| The causal mask, softmax, and the blend are the same calculations as in Chapter 3. |   |
| At one position, the query, the key, and the value are made from three different cards. |   |
| Every blame in this chapter comes from `backward`, with no backward formula written by hand. |   |
| The never-seen pairings are used to nudge the dials. |   |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.22</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

A one-dial spotlight reads this ticket. The dial is how much more the asking position scores position 1 than position 3, and it starts at 0. The next token turns out to be `mushroom`. Fill in the chain at dial = 0.

| Link in the chain | At dial = 0 |
| --- | ---: |
| loss, back to the forecast | |
| forecast, back to the look | |
| look, back to the dial | |
| Blame on the dial | |

One nudge at a learning rate of 2 moves the dial to ________. Which position does the look move toward? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.23</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Run the spotlight forward with the nudged dial, then grade it.

| Step | Position 1: `olive` | Position 3: `mushroom` |
| --- | ---: | ---: |
| The scores | | 0 |
| Subtract the largest score | | |
| Raise $e$ to each | | |
| The look: divide by the total, which is ________ | | |
| The blend | | |
| Subtract the largest | | |
| Raise $e$ to each | | |
| The forecast: divide by the total, which is ________ | | |

Loss after the nudge = ________ Loss before the nudge = ________ Did the nudge help? ________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.24</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate says: "The dial moved because the machine was shown that position 3 holds the answer." Correct them. What was the machine told, and what was never graded?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.25</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

Another classmate swaps softmax for a hard rule: the whole look goes to whichever position has the higher score. With the dial at 0.25, position 1 gets 100% of the look. They wiggle the dial up to 0.26 and down to 0.24.

Look at position 1 with the dial at 0.26: ________ With the dial at 0.24: ________

So the look's sensitivity to the dial is ________, and the blame that reaches the dial is ________. What does that mean for training?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.26</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The token `B` sits at position 2 and at position 5 of this ticket. Use these made-up cards, 4 numbers wide:

</div>

<div class="exercise-body-code">

```text
token card for B:               [0, 2, 1, 0]
position card for position 2:   [1, 0, 0, 2]
position card for position 5:   [0, −1, 3, 1]
```

</div>

<div class="exercise-body-text">

| | slot 0 | slot 1 | slot 2 | slot 3 |
| --- | ---: | ---: | ---: | ---: |
| Card for `B` at position 2 | | | | |
| Card for `B` at position 5 | | | | |

Now take every position card away. Write the one other ticket, with Order A still written first, that gets exactly the same forecast as this part's ticket.

Other ticket: ________________________________ Its correct next token: ________

Of those two tickets, how many can a head with no position cards answer correctly? ________ Explain.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.27</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

A paper head with head width 4 reads the ticket. The query at position 5 is `[1, 2, 0, 2]`.

| Position | Token | Key | query · key | Score |
| --- | --- | --- | ---: | ---: |
| 0 | `A` | `[0, 0, 3, 0]` | | |
| 1 | `olive` | `[2, 1, 1, 0]` | | |
| 2 | `B` | `[2, −1, 0, 0]` | | |
| 3 | `mushroom` | `[2, 1, 0, 2]` | | |
| 4 | `?` | `[0, 0, 1, 0]` | | |
| 5 | `B` | `[2, 0, 5, 2]` | | |

Which position's card was turned into the query? ________ Finish each line in plain words.

- A query is ________________________________________________
- A key is ________________________________________________
- A value is ________________________________________________

A wider head has head width 16. One of its dot products is 8. What is the score? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">7.28</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Turn your six scores into the look at position 5. Round the last row to three decimal places.

| Step | pos 0 | pos 1 | pos 2 | pos 3 | pos 4 | pos 5 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| The scores | | | | | | |
| Subtract the largest score | | | | | | |
| Raise $e$ to each | | | | | | |
| Divide by the total, which is ________ | | | | | | |

What share of the look lands on the correct topping? ________ Which position gets the second-largest share? ________

Now stand at position 1 instead. Which positions may it use? ________________ The token at position 3 is changed from `mushroom` to `basil`. Which positions' rows of weights can change? ________________ Which step protects the other rows? ________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.29</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The values on this paper head:

</div>

<div class="exercise-body-code">

```text
value at position 1 (olive):       [2, 0, 0, 1]
value at position 3 (mushroom):    [0, 2, 1, 0]
value at position 5 (B):           [1, 1, 0, 0]
value at every other position:     [0, 0, 0, 0]
```

</div>

<div class="exercise-body-text">

Blend the values, using your weights from 7.28.

Blend = [ ________ , ________ , ________ , ________ ]

The output dials turn that blend into `[0.5, −1, 2, 0]`. Use your card for `B` at position 5 from 7.26. What does position 5 hold after the head?

[ ________ , ________ , ________ , ________ ]

Did you add the output to the card, or swap it in for the card? Say why the head does it that way.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.30</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

A new ticket world has 5 toppings, and 2 pairings are held out in both orders.

Every ticket: ________ Never seen: ________ Left to train on: ________

The lesson's head scored 100% on its 48 training tickets and 100% on its 12 never-seen tickets. Which of those two results could a model that only stored its training tickets also have produced, and which could it not? Explain.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.31</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

With every dial frozen, the lesson's head reads this part's ticket, and then the same ticket with its two toppings swapped.

Swapped ticket: ________________________________ Its correct next token: ________

The head is right both times. What changed between the two runs, and what did not? Say what the dials hold and what the ticket holds.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">7.32</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

Rewrite this part's ticket with Order B written first and the same facts.

New ticket: ________________________________ Correct next token: ________ What the lesson's head names: ________

Which position does the head take its answer from, and why that one? A classmate wants to fix this by training on twenty toppings in place of six, still with Order A written first. Will that work? Say what finding a label would take that one head does not have.

</div>

<div class="response-box"></div>
</section>

</div>

<footer class="worksheet-footer">
  7 Worksheet - Learning What to Look For
</footer>
