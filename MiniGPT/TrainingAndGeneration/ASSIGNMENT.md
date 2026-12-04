# Assignment - The Machine Writes

**Lesson:** [The Machine Writes](README.md)  
**Duration:** 2 class periods  
**Due:** Before the start of the next lesson's class

---

## What to Build

Two runnable programs: one that trains your machine on the archive and saves it, and one that loads a saved machine and writes.

- **Training.** Windows are drawn only from the training split and never cross from one document into the next. Every position of a window is graded. The run reports training loss and validation loss as it goes, keeps the best checkpoint, and stops loudly the moment any number is not finite.
- **Stepping.** Plain gradient descent first, to prove the loop works on the tickets. Then clipping, then Adam.
- **Checkpoints.** One file holds the tokenizer's merge rules, the machine's shape, every dial, Adam's averages, the step count, the best validation loss, and the seed.
- **Writing.** From a prompt, the machine writes token by token: greedy, with a temperature, and limited to its top few choices. The same seed gives the same text.
- **The comparison.** On the same validation text, report the loss of the Chapter 2 bigram, the Chapter 5 fixed-context network, and the transformer.

---

## Success Criteria

Confirm each of the following before submitting:

- [ ] **Shift:** a window of five tokens produces four input tokens and the four targets that follow them.
- [ ] **Ticket floor:** trained on tickets with every position graded, your loss settles within 0.01 of 0.6824, and you explain that number.
- [ ] **Windows stay inside documents:** no training window contains the end of one document and the start of the next.
- [ ] **Validation is read-only:** measuring validation loss changes no dial.
- [ ] **Clipping:** a blame whose size is over the limit is scaled to exactly the limit, with its direction unchanged.
- [ ] **A dead run, revived:** you show one run that becomes "not a number" and the same run surviving with clipping.
- [ ] **Adam's first step:** on the first step, every dial that received blame moves by the learning rate.
- [ ] **Checkpoint round trip:** a saved and reloaded machine gives identical forecasts and, with the same seed, identical text.
- [ ] **Greedy repeats:** greedy writing gives the same text every time.
- [ ] **Top choices only:** with a limit of `k`, no token outside the `k` likeliest is ever drawn.
- [ ] **Three models compared:** bigram, fixed-context network, and transformer, on the same validation text.

---

## Submission

Submit **text and a screenshot** on Canvas.

### Text response

Copy the stencil below, fill in each line, and paste it into the Canvas text box:

```
Loss on tickets, every position graded:
The floor, position by position:
Run that died (learning rate / step it died on):
Same run with clipping (final loss):
Validation loss (bigram / fixed-context network / transformer):
Best checkpoint (step / validation loss):
One passage at temperature 0.5:
One passage at temperature 1.5:
What changed between the two passages (one sentence):
What the machine reads while writing that it never read while training (one sentence):
```

### Screenshot

The screenshot must show your training program's console output with training and validation loss falling, and one passage written from a reloaded checkpoint. A screenshot of source code alone does not qualify.
