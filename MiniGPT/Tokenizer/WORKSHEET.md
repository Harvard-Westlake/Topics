<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 1</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">1-tokenizer</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 1 - Patterns Become Tokens

<header class="worksheet-header">
  <div class="worksheet-header__field"><span class="worksheet-header__label">Name</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Date</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Block</span><span class="worksheet-header__line"></span></div>
</header>

## Part 1: As You Read

<div class="callout">
  <span class="callout__label">Task</span>
  <p class="callout__text">Part 1 follows the lesson. Stop at each <strong>Worksheet</strong> line in the lesson and answer those questions with the page open. Answers to Part 1 are in the <a href="README.md">lesson</a>, under Worksheet Answers.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (1.1 to 1.23)</span></div>

<div class="exercise-body-text">

Byte values you will need, so no character chart is required:

| Character | space | `a` | `b` | `c` | `d` | `e` |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Byte | 32 | 97 | 98 | 99 | 100 | 101 |

The lesson's file, used all through Part 1. It holds the seven characters `abab ab`:

</div>

<div class="exercise-body-code">

```text
character:   a    b    a    b    space   a    b
token:       97   98   97   98   32      97   98
```

</div>

<div class="exercise-body-text">

Written as one document, that is `[97, 98, 97, 98, 32, 97, 98]`: seven tokens, one for each byte.

</div>
</div>

### From files to tokens

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.1</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Circle one in each pair.

- Reading the files and turning each byte into a token is: **written by you** / **already written in the starter code**.
- Before the first merge, the tokenizer has: **learned nothing yet, so every token is one byte** / **already found the common words**.

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">1.2</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

A file holds the four characters `ba b`. Write the document it loads as.

[ ________ , ________ , ________ , ________ ]

Before any merge, what is the smallest value a token can have? ________ The largest? ________ Why does the starter code store tokens as `int` and not as Java's `byte`?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.3</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

`vocabularySize()` returns the 256 byte tokens plus the merges actually performed. Fill in the table.

| Situation | `vocabularySize()` |
| --- | ---: |
| Before any merge | |
| After 3 merges | |
| `train(256)` was called, and training stopped after 240 merges | |

</div>
</section>

</div>

### Your task, Part 1: count adjacent pairs

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">1.4</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Two files are loaded. The first ends with token 98 and the second begins with token 97. Does counting treat that `(98, 97)` as an adjacent pair? Why or why not?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.5</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Count the adjacent pairs in the single document `[97, 98, 97, 98]`.

| Positions | Pair found there |
| --- | --- |
| 0 and 1 | |
| 1 and 2 | |
| 2 and 3 | |

Totals: `(97, 98)` is found ________ times, and `(98, 97)` is found ________ time.

A second document, `[97, 98]`, is loaded as well. New totals across both documents: `(97, 98)` ________ `(98, 97)` ________

</div>
</section>

</div>

### Your task, Part 2: merge the most frequent pair

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.6</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

When the tokenizer chooses the pair to merge, does it check whether the pair is part of a real word? What is the only thing it looks at?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.7</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

`(97, 98)` is the most frequent pair in `[97, 98, 97, 98, 99]`, and this is the first merge of the training run.

Identifier of the new token: ________ The document after the merge: ________________________ Identifier the next merge will get: ________

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.8</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

The document is `[97, 97, 97]`. How many times does counting find `(97, 97)`? ________ What does merging `(97, 97)` into token 256 produce? ________________ Why does the result not hold two 256s?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.9</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

A classmate says token 256 must matter more than token 97, because its number is bigger. Are they right? What does a token identifier tell you?

</div>

<div class="response-box"></div>
</section>

</div>

### Why ties must break deterministically

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.10</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The pair counts are kept in a `HashMap`. Does a `HashMap` hand back its entries in the same order on every run and in every correct program? ________ So can "the first pair my loop saw" be the way a tie is settled? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.11</span><span class="exercise__hint">choose</span></div>

<div class="exercise-body-text">

Apply the tie rule. In each row, circle the pair that merges first. Then write what decided it: *count*, *left identifier*, or *right identifier*.

| One pair | Another pair | Decided by |
| --- | --- | --- |
| `(97, 98)`, found 5 times | `(32, 101)`, found 5 times | |
| `(97, 98)`, found 3 times | `(97, 32)`, found 3 times | |
| `(97, 98)`, found 3 times | `(32, 101)`, found 2 times | |

</div>
</section>

</div>

### The rules are the tokenizer

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">1.12</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Training changes the documents, and it also builds an ordered list of merge rules. Which of the two is the tokenizer you keep? ________________________ What can it do that the changed documents cannot?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">1.13</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

A tokenizer learned two rules, in this order. Rule 1 turns `(97, 98)` into token 256. Rule 2 turns `(256, 32)` into token 257. Encode the new text `ab ab` by replaying the rules.

| Step | Document |
| --- | --- |
| The bytes of `ab ab` | `[97, 98, 32, 97, 98]` |
| After replaying rule 1 | |
| After replaying rule 2 | |

Now replay the rules in the wrong order: rule 2 first, then rule 1. What is the result, and why is it different?

</div>

<div class="response-box"></div>
</section>

</div>

### Worked trace

<div class="worksheet-grid">

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.14</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

`train(5)` is called on the file `abab ab`. Is the tokenizer certain to perform 5 merges? What decides when it stops?

</div>

<div class="response-box"></div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.15</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Merge 1. Count the pairs in `[97, 98, 97, 98, 32, 97, 98]`.

| Pair | Count |
| --- | ---: |
| `(97, 98)` | |
| `(98, 97)` | |
| `(98, 32)` | |
| `(32, 97)` | |

Winning pair: ________________ New token: ________ Document after the merge: ________________________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.16</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Merge 2. Count the pairs in the document you wrote for 1.15.

| Pair | Count |
| --- | ---: |
| `(256, 256)` | |
| `(256, 32)` | |
| `(32, 256)` | |

What does `mergeMostFrequentPair` return this time? ________ Merges performed in all: ________ `vocabularySize()` now returns: ________ Rules in the list: ________

</div>
</section>

</div>

### What a token buys

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.17</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

The tokenizer is handed a prompt it never trained on. Do its rules change? ________ Which text were the rules learned from? ________________________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.18</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

A language model makes one prediction per token. The lesson's seven order tickets are 279 bytes in all. How many predictions does it take to write the whole stack?

| Merges performed | Predictions for the whole stack |
| ---: | ---: |
| 0 | |
| 20 | |
| 62 | |

Why is the first row the same as the number of bytes?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.19</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The number of merges can be too small or too large. Say what goes wrong at each end.

| | What goes wrong |
| --- | --- |
| Too few merges | |
| Too many merges | |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.20</span><span class="exercise__hint">explain</span></div>

<div class="exercise-body-text">

The same frozen rules cut `the topping on order B was olive.` from 33 bytes to 5 tokens, and `jazz quiz: fix my bug` from 21 bytes to only 20 tokens. Why did one shrink so much and the other barely at all?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.21</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

The tokenizer makes two promises to every later chapter. Write them.

1. ________________________________ 2. ________________________________

Test the first promise on the worked trace. Decode `[256, 256, 32, 256]`, where token 256 stands for `(97, 98)`.

Bytes: ________________________________ Characters: ________________

</div>
</section>

</div>

### One pass or many?

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.22</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Do the multiple-pass way and the single-pass way ever produce different final documents? ________ A document doubles in length. About how many times more work does one merge take the single-pass way? ________ The multiple-pass way, at its worst? ________

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.23</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Walk `[97, 98, 97, 98, 99]` once, left to right, merging `(97, 98)` into token 256. Fill in each step.

| Position `i` | Tokens at `i` and `i + 1` | Match? | Append | Move ahead by |
| ---: | --- | --- | ---: | ---: |
| 0 | 97, 98 | | | |
| 2 | | | | |
| 4 | 99, then nothing | | | |

New document: ________________________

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
  <p class="callout__text">Part 2 asks the same ideas again on two files you have not seen. Do it with the lesson closed. It is collected.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (1.24 to 1.35)</span></div>

<div class="exercise-body-text">

Every question in this part uses two new files, loaded as two documents by a tokenizer that has not merged anything yet:

</div>

<div class="exercise-body-code">

```text
file one:   deed
file two:   deeded
```

</div>

<div class="exercise-body-text">

The byte values are in the table at the top of this sheet.

</div>
</div>

<div class="worksheet-grid">

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.24</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

Write **T** or **F** beside each statement.

| Statement | T or F |
| --- | --- |
| You write the code that reads the files and turns each byte into a token. |   |
| Before the first merge, every token is one byte. |   |
| The tokenizer chooses a pair to merge by checking whether it is part of a real word. |   |
| The last token of file one and the first token of file two count as an adjacent pair. |   |
| `train(50)` always performs 50 merges. |   |
| When the tokenizer cuts text it never trained on, it learns new rules from that text. |   |

</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.25</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Write the two documents as tokens.

File one: ________________________________ File two: ________________________________

Tokens in both files together: ________ Identifier the first merge's new token will get: ________ Why can that number not be stored in one byte?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>
</section>

<section class="exercise">
<div class="exercise__head"><span class="exercise__id">1.26</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Count every adjacent pair across both documents.

| Pair | Count |
| --- | ---: |
| `(100, 101)` | |
| `(101, 101)` | |
| `(101, 100)` | |
| `(100, 100)` | |

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">1.27</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

Which pair merges first? ________________ Which part of the tie rule decided it? ________________________________

If `(100, 101)` had tied with `(100, 32)` instead, which of those two would merge first? ________________

A classmate settles ties with "whichever pair my loop reaches first". Both programs are otherwise correct. Explain how the two of you could end up with different tokenizers from the same two files.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.28</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

Carry out the training run, one merge at a time.

| | Pair merged | New token | File one after the merge | File two after the merge |
| --- | --- | ---: | --- | --- |
| Merge 1 | | | | |
| Merge 2 | | | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.29</span><span class="exercise__hint">fill in / explain</span></div>

<div class="exercise-body-text">

The run was started with `train(10)`. How many merges were performed? ________ Why did training stop?

</div>

<div class="response-box response-box--scaffold">
  <span>answer:</span>
</div>

<div class="exercise-body-text">

Fill in what training left behind.

| | Before training | After training |
| --- | ---: | ---: |
| Tokens in both files together | | |
| `vocabularySize()` | | |
| Rules in the list | | |

</div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.30</span><span class="exercise__hint">fill in</span></div>

<div class="exercise-body-text">

A different document is `[120, 120, 120, 120, 120]`. How many times does counting find `(120, 120)`? ________ A tokenizer that has not merged anything yet merges that pair. Write the document after the merge: ________________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">1.31</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

Go back to the two rules you learned in 1.28. Encode the new text `dee deed` by replaying them.

| Step | Document |
| --- | --- |
| The bytes of `dee deed` | |
| After replaying rule 1 | |
| After replaying rule 2 | |

A classmate replays rule 2 first and rule 1 second. How many tokens do they end with? ________ Explain what went wrong.

</div>

<div class="response-box"></div>

<div class="exercise-body-text">

Which did you need for this question: the changed training documents, or the list of rules? ________________________

</div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">1.32</span><span class="exercise__hint">correct / explain</span></div>

<div class="exercise-body-text">

Which characters does token 257 stand for? ________ Decode file two, as it is after training, back into characters: ________________ Which of the tokenizer's promises did that check? ________________________

A classmate says token 257 must matter more than token 101, because 257 is the bigger number. Correct them.

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">1.33</span><span class="exercise__hint">answer / explain</span></div>

<div class="exercise-body-text">

Encode the new text `a bad cab` with your two rules. Bytes: ________ Tokens after encoding: ________ Why did it shrink that much, or that little? Did encoding it change the rules?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">1.34</span><span class="exercise__hint">compute / explain</span></div>

<div class="exercise-body-text">

A language model makes one prediction per token. How many predictions does it take to write both files before training? ________ After training? ________

The model can look back only 3 tokens. Looking at the first 3 tokens of file two, how many characters does it see before training? ________ After training? ________

These two files are tiny. On a large archive, what goes wrong if training stops after very few merges, and what goes wrong if it runs for far too many?

</div>

<div class="response-box"></div>
</section>

<section class="exercise exercise--wide">
<div class="exercise__head"><span class="exercise__id">1.35</span><span class="exercise__hint">trace / table</span></div>

<div class="exercise-body-text">

Walk file two, as it was before training, once from left to right, merging the pair from rule 1 into token 256. Use one row for each step. You may not need every row.

| Position `i` | Tokens at `i` and `i + 1` | Match? | Append | Move ahead by |
| ---: | --- | --- | ---: | ---: |
| | | | | |
| | | | | |
| | | | | |
| | | | | |
| | | | | |

New document: ________________________

That was the single-pass way. If the document were 3 times as long, one merge would take about ________ times the work. The multiple-pass way, at its worst, would take about ________ times the work. Would the two ways ever produce different documents? ________

</div>
</section>

</div>

<footer class="worksheet-footer">
  1 Worksheet - Patterns Become Tokens
</footer>
