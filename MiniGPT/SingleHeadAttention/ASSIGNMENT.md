# Assignment - Learning What to Look For

**Lesson:** [Learning What to Look For](README.md)  
**Due:** Before the start of next class

---

## What to Build

One trainable attention head, built on your Chapter 6 engine and trained on order tickets.

- **The tickets.** Six tokens each: `A topping B topping ? label`. There are six toppings, and the correct next token is the asked label's topping. Three pairings (pineapple with olive, pepperoni with basil, mushroom with onion) are kept out of training in both orders, which leaves 48 training tickets and 12 never-seen tickets.
- **The model.** Learned token cards and position cards, a query, a key, and a value for every position, Chapter 3's causal mask, softmax, and blend, output dials whose result is added back to the card, and unrestricted scores over the nine-token vocabulary.
- **The training.** Chapter 6's lifecycle (Reset, Grade, Measure, Nudge) on all 48 training tickets at once, graded only on the token after the question. Every blame comes from `backward`: this assignment contains no hand-written backward code.
- **The probes.** With the dials frozen, measure the never-seen pairings, a ticket with its two toppings swapped, and all 60 tickets rewritten with Order B first.

> **Note:** The scalar engine is slow on this model, and that slowness is the opening scene of Chapter 8.

---

## Success Criteria

Confirm each of the following before submitting:

- [ ] **One nudge by hand:** your paper trace of the one-dial spotlight lands on a dial of 0.25, a look of 56.2%, a chance of 53.1%, and a loss of 0.6329.
- [ ] **Future blindness:** changing a token after a position changes none of that position's attention weights.
- [ ] **Weights are a forecast:** every row of attention weights is non-negative and sums to 1.
- [ ] **Referee:** the wiggle agrees with `backward` to six decimal places on one query dial, one key dial, one value dial, and one position-card slot.
- [ ] **Training tickets:** all 48 training tickets are answered correctly.
- [ ] **Never-seen pairings:** at least 11 of the 12 never-seen tickets are answered correctly.
- [ ] **Swap probe:** with no dial changed, swapping a ticket's two toppings changes the answer to match.
- [ ] **Order B first:** you report the accuracy on the 60 rewritten tickets and explain it in one sentence.

---

## Submission

Submit **text and a screenshot** on Canvas.

### Text response

Copy the stencil below, fill in each line, and paste it into the Canvas text box:

```
One nudge by hand (dial / look / chance / loss):
Number of dials in my head:
Step where all 48 training tickets were correct:
Never-seen pairings correct (out of 12):
Average look on the correct topping:
Swap probe (ticket, answer before, answer after):
Order B first, correct (out of 60):
What the head learned instead of the rule (one sentence):
Why nobody had to label where to look (two sentences):
```

### Screenshot

The screenshot must show your program's console output with the loss falling over the training run and the four probe results. A screenshot of source code alone does not qualify.
