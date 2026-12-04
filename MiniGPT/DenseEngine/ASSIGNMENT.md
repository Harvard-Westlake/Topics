# Assignment - From Glass Box to Engine

**Lesson:** [From Glass Box to Engine](README.md)  
**Due:** Before the start of next class

---

## What to Build

A second engine that trains the models you already have, using plain `double` arrays and loops in place of receipts.

- **The parts.** Card lookup, a weigh-and-add layer, the gate, softmax with the loss, and the three attention steps (match scores, causal softmax, blend). Each part runs forward and backward, and each keeps a blame array beside its values.
- **The scope.** Only what Chapters 5 through 7 need. This is not a general numerical library: no extra dimensions, no views, no broadcasting.
- **The referee.** Your Chapter 6 engine, unchanged. Every backward loop is accepted only when it matches the scalar engine on the same tiny model.
- **The payoff.** Chapter 7's attention head, trained again on the dense engine from the same starting dials, with both runs timed.

---

## Success Criteria

Confirm each of the following before submitting:

- [ ] **Receipt count:** you predict the receipts for a square layer of width 128 before measuring, and report both numbers.
- [ ] **Feature network agrees:** on one flashcard, the dense and scalar versions of the Chapter 5 network match on every score, the loss, and every dial's blame to $10^{-9}$.
- [ ] **Attention head agrees:** on one ticket, the dense and scalar versions of the Chapter 7 head match on every attention weight, the loss, and every dial's blame to $10^{-9}$.
- [ ] **Two envelopes:** a card that appears twice in one context collects both blames in the dense engine, matching the scalar engine.
- [ ] **Wrong shapes are refused:** a layer handed an input of the wrong length stops with a clear error instead of computing.
- [ ] **Same run, less time:** the dense head's loss matches the scalar head's loss at every reported step, and you report both run times.
- [ ] **No objects in the inner loop:** your innermost numeric loops create no objects and no arrays.

---

## Submission

Submit **text and a screenshot** on Canvas.

### Text response

Copy the stencil below, fill in each line, and paste it into the Canvas text box:

```
Receipts at width 128 (predicted / measured):
Feature network, largest gap between engines:
Attention head, largest gap between engines:
Loss at step 50 (scalar / dense):
Time for the full run (scalar / dense):
The dense engine is faster by:
The scalar engine's job from now on (one sentence):
```

### Screenshot

The screenshot must show your program's console output with both equivalence checks and the two run times. A screenshot of source code alone does not qualify.
