# Assignment - The Trial of the Archive

**Lesson:** [The Trial of the Archive](README.md)  
**Duration:** 3 class periods  
**Due:** Before the start of the next lesson's class

---

## What to Build

One experiment on an archive you chose, written up so a reader can check it. See [Grading](../Docs/grading.md) for the capstone weighting.

### The archive

The default is three public-domain cookbooks or other food writing. Approved alternatives include public-domain fiction, environmental field reports, campus history, public planning documents, publicly licensed oral histories, historical newspapers, and museum collection descriptions.

> **Warning:** Do not use private messages, identifiable student data, or any text you lack permission to use.

Your corpus report states the title, source, license, number of documents, size in bytes and in tokens, vocabulary size, what you cleaned or removed, where documents begin and end, how you split training, validation, and test text, and whose voices the archive over-represents.

### The claim

State one hypothesis before you train. A suitable one:

> A two-block transformer reading 32 tokens of context reaches a lower validation loss than an order-one Markov model trained on the same tokens.

### The models

Train and measure all of these on the same tokens and the same split:

| Model | Parameters | Context length | Training steps | Training loss | Validation loss | Test loss |
|---|---:|---:|---:|---:|---:|---:|
| Uniform | | 0 | none | | | |
| Unigram | | 0 | none | | | |
| Bigram Markov | | 1 | none | | | |
| Fixed-context network | | | | | | |
| One attention head | | | | | | |
| Transformer, two blocks | | | | | | |
| Your one change | | | | | | |

### The one change

Change one thing and hold the rest as steady as you can. Approved changes: context length 8 against 32, one block against two, one head against four, with and without position cards, with and without the feed-forward part, with and without the residual path, with and without normalization, character tokens against Byte Pair Encoding, or half the training text against all of it.

### The separating test

Name two different explanations for your best model's score. Build at least five examples on which those explanations predict different next tokens, and report which one the model followed.

### The reading

Give fixed prompts at fixed seeds and at more than one temperature. Show writing that works, writing that fails, and any passage that matches the training text. Put the bigram's writing beside it.

---

## Success Criteria

Confirm each of the following before submitting:

- [ ] **Corpus report:** source, license, size, cleaning, split, and known limits are all stated.
- [ ] **Hypothesis first:** the claim is written down, with what would count as proving it wrong, before any result.
- [ ] **Full table:** every row of the model table is filled in from the same tokens and the same split.
- [ ] **Test text untouched:** the test loss was measured once, after every other decision was made.
- [ ] **One change:** your comparison differs in exactly one setting, and you say what the result means.
- [ ] **Three seeds:** the standard model was trained from three seeds, and you report all three losses.
- [ ] **Separating test:** at least five examples on which two explanations disagree, with the model's answers.
- [ ] **Memorization check:** you searched the training text for the model's own output and report what you found.
- [ ] **Limits:** you state one use of this model that would be inappropriate, and why.
- [ ] **Bits per byte:** any comparison across two different tokenizers is reported in bits per byte.

---

## Submission

Submit **text and a screenshot** on Canvas, and attach your written report.

### Text response

Copy the stencil below, fill in each line, and paste it into the Canvas text box:

```
Archive (title / source / license):
Hypothesis:
What would prove it wrong:
Validation loss (bigram / fixed-context network / one head / transformer):
Test loss (bigram / transformer):
Three seeds, validation loss:
The one thing I changed, and both results:
Two rival explanations of my best score:
Separating test (examples / which explanation the model followed):
Memorized passage found (yes or no, and where):
One inappropriate use of this model:
```

### Screenshot

The screenshot must show your program's console output with the final validation and test losses for the bigram and the transformer. A screenshot of source code alone does not qualify.
