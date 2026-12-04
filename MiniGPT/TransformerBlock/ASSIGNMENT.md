# Assignment - A Team of Readers

**Lesson:** [A Team of Readers](README.md)  
**Due:** Before the start of next class

---

## What to Build

A complete transformer block on your dense engine, stacked twice, and trained on shuffled order tickets.

- **The block.** Normalize, attend with several heads, add the result to the card. Normalize again, run the feed-forward network at every position, add the result to the card.
- **The stack.** A setting chooses how many blocks run one after another. With one head, one block, no feed-forward part, and no normalization, the machine must reproduce your Chapter 7 head.
- **The tickets.** The same six-token tickets, now with either order written first: 96 to train on and 24 never-seen pairings.
- **The experiment.** Train one block and two blocks from the same kind of start and report both. Then remove one stabilizer from the two-block machine, record what breaks, and restore it.

---

## Success Criteria

Confirm each of the following before submitting:

- [ ] **Chapter 7 is reproduced:** the stripped-down setting matches your Chapter 7 head's scores on one ticket to $10^{-9}$.
- [ ] **Head count is checked:** a card width that does not divide evenly by the number of heads is refused with a clear error.
- [ ] **Feed-forward stays local:** changing the token at one position changes the feed-forward output at that position only.
- [ ] **Normalization by hand:** your code turns the card $[3, 4]$ into $[0.8485, 1.1314]$.
- [ ] **Referee:** `backward` through one full block matches the scalar engine or the wiggle to six decimal places on one dial from each part.
- [ ] **Dials are counted:** your count of dials by part adds up to the total your machine reports.
- [ ] **One block fails:** the one-block machine stays near a coin flip on never-seen tickets, and you report the numbers.
- [ ] **Two blocks pass:** the two-block machine answers at least 22 of the 24 never-seen tickets.
- [ ] **One stabilizer removed:** you report what happened without it and with it restored.

---

## Submission

Submit **text and a screenshot** on Canvas.

### Text response

Copy the stencil below, fill in each line, and paste it into the Canvas text box:

```
Dials by part (cards / attention / feed-forward / read-out / total):
One block (training tickets / never-seen tickets):
Two blocks (training tickets / never-seen tickets):
What block 1's attention writes (one sentence):
What block 2's attention reads (one sentence):
Stabilizer I removed:
What broke, with numbers:
After restoring it, with numbers:
```

### Screenshot

The screenshot must show your program's console output for the one-block run, the two-block run, and the run with a stabilizer removed. A screenshot of source code alone does not qualify.
