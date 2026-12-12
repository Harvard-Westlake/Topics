<div align="center">

# Patterns Become Tokens
*<font color="#8b949e">A tokenizer turns text into a list of numbered symbols, and Byte Pair Encoding builds those symbols by gluing together the pair of neighbors that appears most often.</font>*

</div>

---

> The pizzeria's archive has been digitized, but the machine does not see words, sentences, or recipes. It sees bytes. Even the word "mozzarella" has no special status. Before the machine can predict anything, your team must decide what its basic symbols will be. Choose symbols that are too small and every sentence becomes extremely long. Choose symbols that are too large and most of them will appear too rarely to learn.

## <font color="#388bfd">Question to Carry</font>

> **What should count as one reusable unit of text?**

**Worksheet:** this chapter has a printable [worksheet](WORKSHEET.md). Stop at each Worksheet line below and do the questions it names.

## <font color="#388bfd">Vocabulary</font>

| Term | Definition |
|---|---|
| Corpus | The complete collection of text used in an experiment. |
| Document | One separately identifiable item in the corpus, such as one book, report, or notebook. |
| Character | A textual symbol such as `A`, `7`, `?`, or a newline. |
| Unicode | A standard that assigns identifiers to characters used by many writing systems. |
| Unicode Transformation Format, 8-bit form, abbreviated UTF-8 | A way to store Unicode characters as sequences of bytes. |
| Byte | An integer from 0 through 255 representing eight bits of data. |
| Token | One discrete unit presented to the language model. |
| Token identifier | The integer assigned to a token. The number itself has no semantic magnitude. |
| Tokenizer | A program that converts text into token identifiers. |
| Vocabulary | The complete set of tokens recognized by a tokenizer. |
| Adjacent pair | Two tokens that appear side by side in the same document. |
| Merge | Replacing every non-overlapping occurrence of one adjacent pair with a single new token. |
| Byte Pair Encoding, abbreviated BPE | A tokenization method that repeatedly merges the most frequent adjacent pair. |

[Byte Pair Encoding](https://aclanthology.org/P16-1162/) became an influential method for representing text with variable-length subword units. For this course, you implement a deliberately small byte-based version rather than using a production vocabulary containing tens of thousands of tokens.

## <font color="#388bfd">Provided: From Files to Tokens</font>

Every training document in this course is a plain UTF-8 text file. That is the standard corpus format for the entire project: one `.txt` file per document, attached to the tokenizer by path. The starter code handles the whole loading pipeline for you:

```text
files  →  bytes  →  integer tokens
```

Copy the starter class from [starter/Tokenizer.java](starter/Tokenizer.java). Its `addFiles` method is complete:

```java
public void addFiles(Path... files) throws IOException {
    for (Path file : files) {
        byte[] bytes = Files.readAllBytes(file);
        List<Integer> tokens = new ArrayList<>(bytes.length);

        for (byte b : bytes) {
            tokens.add(Byte.toUnsignedInt(b));
        }

        documents.add(tokens);
    }
}
```

This method quietly removes three problems that have nothing to do with the algorithm you are here to learn:

1. **File input.** `Files.readAllBytes` reads an entire file into memory in one call. You never touch streams or readers.
2. **Signed Java bytes.** Java's `byte` type runs from −128 to 127, so a byte like `0xE9` (part of the UTF-8 encoding of `é`) shows up as a *negative* number. `Byte.toUnsignedInt` converts every byte to its true value from 0 through 255.
3. **Token identifiers outgrow bytes.** Every merge invents a new token, and the first one is numbered 256, already too large for a byte. Storing tokens as `int` from the start means merging never requires a change of representation.

Each file becomes its own entry in `documents`, and the lists are never concatenated. That matters: the last byte of one report and the first byte of the next were never actually next to each other, so they must never be counted as a pair.

Beyond loading, the starter provides three more pieces of scaffolding:

- **`vocabularySize()`:** returns `nextTokenId`: 256 byte tokens plus the merges *actually performed*. Calling `train(256)` does **not** guarantee a vocabulary of 512, because training stops early when no pair occurs at least twice. Downstream code must ask the tokenizer for its vocabulary size, never assume it.
- **The `MergeRule` record and `getMergeRules()`:** the ordered list of what training learned. Part 2 fills it in; the section below explains why it is the tokenizer's most important product.
- **`encode` and `decode` stubs:** empty for now, waiting on the list of merge rules. Filling them in is this week's stretch goal, and `encode` becomes necessary the moment experiments must tokenize text the trainer never saw.

**Worksheet:** to see if you understand how files become tokens, do [questions 1.1 to 1.3](WORKSHEET.md).

## <font color="#388bfd">Your Task: Two Parts</font>

The entire assignment is two methods. Everything else (loading, the training loop, access to the documents) is already written.

```java
// PART 1:
// Count every adjacent pair across all documents.
private Map<Pair, Integer> countPairs()

// PART 2:
// Find the most common pair, assign it a new token ID,
// and replace every non-overlapping occurrence in every document.
private boolean mergeMostFrequentPair()
```

The supplied `train` method simply calls Part 2 repeatedly:

```java
public void train(int merges) {
    for (int i = 0; i < merges; i++) {
        if (!mergeMostFrequentPair()) {
            break;
        }
    }
}
```

### <font color="#79c0ff">Part 1 - count adjacent pairs</font>

Walk every document and count how many times each adjacent pair occurs, across all documents combined. For a single document

```text
[97, 98, 97, 98]
```

the correct counts are:

```text
(97, 98) -> 2
(98, 97) -> 1
```

The `Pair` record in the starter code already works as a `HashMap` key: records get `equals` and `hashCode` for free.

**Worksheet:** to see if you understand counting adjacent pairs, do [questions 1.4 and 1.5](WORKSHEET.md).

### <font color="#79c0ff">Part 2 - merge the most frequent pair</font>

One call performs one merge, following these rules:

1. Count all pairs using Part 1.
2. Select the winning pair **deterministically**: prefer the larger count; if counts tie, prefer the smaller left token identifier; if those also tie, prefer the smaller right token identifier.
3. If no pair occurs at least **twice**, return `false`: there is nothing worth merging, and `train` will stop.
4. Claim a new token identifier with `nextTokenId++`. The first merge creates token 256, the second 257, and so on.
5. Record what was learned: append `new MergeRule(left, right, newToken)` to `mergeRules`.
6. In **every** document, replace each non-overlapping occurrence of the pair with the new token, scanning left to right.
7. Return `true`.

If the most frequent pair in

```text
[97, 98, 97, 98, 99]
```

is `(97, 98)`, the merge assigns `256 = (97, 98)` and produces:

```text
[256, 256, 99]
```

**Non-overlapping, left to right.** In `[97, 97, 97]`, Part 1 counts `(97, 97)` twice: positions 0–1 and 1–2. But the merge produces `[256, 97]`, not `[256, 256]`: once the first two tokens are consumed by a replacement, the middle `97` is gone, so the second occurrence no longer exists.

> **Warning:** The lists hold `Integer` objects. Comparing a list element to an `int` such as `best.left()` works, because Java unboxes the `Integer`. Comparing two list elements to each other with `==` does **not** work reliably: it compares object references, and it happens to succeed for values under 128 and fail above. Use `int` values or `.equals` in comparisons.

**Worksheet:** to see if you understand one merge, do [questions 1.6 to 1.9](WORKSHEET.md).

### <font color="#79c0ff">Why ties must break deterministically</font>

Suppose `(97, 98)` and `(32, 101)` both occur five times, and nothing occurs six. Which merges first? If your answer is "whichever the loop happens to see first," your tokenizer is built on sand: the counts live in a `HashMap`, and `HashMap` iteration order is **unspecified**. It can differ between two correct programs, and even between runs. Two students could train on the identical file, both implement everything "correctly," and produce different vocabularies. A saved experiment could stop being reproducible.

The tie rule removes the coin flip: larger count first; then smaller left identifier; then smaller right identifier. With it, the same input produces the same merges, every time, on every machine. Determinism is what makes tokenizers comparable, gradable, and (later in the course) reloadable.

**Worksheet:** to see if you understand the tie rule, do [questions 1.10 and 1.11](WORKSHEET.md).

### <font color="#79c0ff">The rules are the tokenizer</font>

Training mutates `documents`, but the transformed documents are not the durable product: the **ordered list of merge rules** is. Without that list, your tokenizer can only ever transform the text it trained on. With it, the same learned vocabulary can be applied anywhere:

- `encode` can tokenize *new* text (a validation set, a test set, a user's prompt) by converting it to bytes and replaying the rules **in learned order**. Order matters: a later rule may merge tokens that only exist because an earlier rule created them.
- `decode` can reverse the process, expanding each learned token back through its rule until only bytes remain, reconstructing the original text exactly.

That is why Part 2 appends a `MergeRule` on every merge. The `encode` and `decode` stubs in the starter stay unimplemented this week (they are the stretch goal), but the list they depend on must be built now: retrofitting it later means retraining every tokenizer you ever saved.

**Worksheet:** to see if you understand why the list of rules is kept in order, do [questions 1.12 and 1.13](WORKSHEET.md).

## <font color="#388bfd">Worked Trace</font>

A file containing the seven characters `abab ab` loads as (`a` = 97, `b` = 98, space = 32):

```text
[97, 98, 97, 98, 32, 97, 98]
```

**Merge 1.** The pair counts are:

```text
(97, 98) -> 3
(98, 97) -> 1
(98, 32) -> 1
(32, 97) -> 1
```

`(97, 98)` wins with 3, becomes token 256, and the document shrinks from 7 tokens to 4:

```text
[256, 256, 32, 256]
```

**Merge 2.** The new counts are `(256, 256) -> 1`, `(256, 32) -> 1`, and `(32, 256) -> 1`. No pair occurs at least twice, so `mergeMostFrequentPair` returns `false` and training stops, even if more merges were requested.

**Worksheet:** to see if you understand the worked trace, do [questions 1.14 to 1.16](WORKSHEET.md).

## <font color="#388bfd">What a Token Buys</font>

A language model makes **one prediction per token**, and it can only look back a fixed number of tokens. So the tokenizer quietly decides two things for every later chapter: how many guesses a line of text costs, and how much text fits in the machine's view.

Run the loop on seven short order tickets (279 bytes in all) and watch a view of eight tokens:

| Merges performed | Tokens in the whole stack | What a view of 8 tokens holds |
|---:|---:|---|
| 0 | 279 | `order A ` |
| 20 | 142 | `order A was topped with pine` |
| 62 (no repeated pair is left) | 30 | the whole first ticket, in 4 tokens |

- **Too few merges** and the view is a few letters wide: the machine cannot see the order label and the topping at once.
- **Too many merges** and whole phrases become single tokens that appear once or twice, which leaves nothing to learn from.

The frozen rules also show what the tokenizer learned about. Replay them on text it never saw:

| New text | Bytes | Tokens |
|---|---:|---:|
| `the topping on order B was olive.` | 33 | 5 |
| `jazz quiz: fix my bug` | 21 | 20 |

Text that looks like the training text shrinks. Text that does not barely shrinks at all. **The tokenizer is the first thing the machine learns, and it learns it from one particular archive.**

The tokenizer makes two promises to every later chapter:

- **Nothing is lost.** Decoding an encoded text gives back exactly the original bytes.
- **The rules are frozen.** Validation text, test text, and prompts are cut with the rules learned from the training text, replayed in the order they were learned.

> **Note:** Chapters 3 through 9 use whole words such as `pineapple` as tokens so the arithmetic stays readable, and your tokenizer returns in Chapter 10.

[The Merge Loom](https://harvard-westlake.github.io/Topics/MiniGPT/Tokenizer/demos/merge-loom.html) ([source](demos/merge-loom.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Watch the Merges</strong></summary>

*Concept: Watch the most common pair of neighbors fuse into one token, and see how much more text fits in view each time.*

![The text pizza pizza drawn as a row of eleven one-character tokens, with the two i z pairs outlined. An arrow leads to a second row of nine tokens in which each i z pair has become a single token numbered 256. A caption reads 11 tokens become 9, and a note says four pairs tied at two each, so the smallest left identifier won.](assets/merge-shrinks-the-line.svg)

## Task

1. Open [The Merge Loom](https://harvard-westlake.github.io/Topics/MiniGPT/Tokenizer/demos/merge-loom.html). In Step 2, read the bars and predict which pair will merge first.
2. Press **Merge once**. Record the new token and how many tokens the whole stack lost.
3. Press **Play** and let it run until it stops. Record how many merges it performed and what the eight blue boxes in Step 1 hold at the end.
4. In Step 3, press **ticket-like** and then **nothing like a ticket**. Record the bytes and the tokens for each.
5. Type a sentence of your own. Write one sentence explaining why it shrank a lot or a little.

*(Standalone file: [activities/01-watch-the-merges.md](activities/01-watch-the-merges.md))*

</details>

**Worksheet:** to see if you understand what a token buys, do [questions 1.17 to 1.21](WORKSHEET.md).

## <font color="#388bfd">One Pass or Many?</font>

There are two honest ways to write the replacement in Part 2, and the [assignment](ASSIGNMENT.md) grades them differently:

- **Multiple passes (B level).** Repeatedly search a document from the beginning for the next occurrence of the pair, replace it, and search again. This is correct, but every replacement rescans the document, so a merge can cost time proportional to *n²* for a document of *n* tokens.
- **Single pass (A level).** Walk each document exactly once, left to right, building a new list: when the tokens at positions `i` and `i + 1` match the pair, append the new token and jump ahead two positions; otherwise append the current token and move ahead one. One merge then costs time proportional to *n*: the best possible, since every token must at least be looked at.

Carry this question into later chapters: even the single-pass version recounts *every* pair from scratch after *every* merge, though one merge only changes counts near the positions it touched. Could the counts be updated instead of recomputed? That is the first of the optional extensions.

**Worksheet:** to see if you understand the two ways to replace a pair, do [questions 1.22 and 1.23](WORKSHEET.md).

## <font color="#388bfd">Evidence Checkpoint</font>

Train on a real archive file and watch the numbers. Add a `main` method (or a separate test class) that:

1. Adds one or more `.txt` files.
2. Prints the total token count before training.
3. Runs `train(128)`, printing each merge as it happens: the pair chosen and the token identifier it received.
4. Prints the total token count after training.
5. Prints `vocabularySize()` and `getMergeRules().size()`, and confirms that vocabulary size equals 256 plus the merges *performed*, which may be fewer than the 128 requested.

On ordinary English text the token count should fall substantially, and the earliest merges should be recognizable: spaces attached to common letters, then fragments like `th` and `in`. On the tiny `abab ab` trace above, your program must reproduce the numbers by hand exactly.

## <font color="#388bfd">Worksheet Answers - Part 1</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**From files to tokens**

1. **1.1:** already written in the starter code; learned nothing yet, so every token is one byte.
2. **1.2:** `[98, 97, 32, 98]`. The smallest value is 0 and the largest is 255. Every merge invents a new token, and the first is numbered 256, which does not fit in a byte.
3. **1.3:** 256, then 259, then 496.

**Your task, Part 1**

1. **1.4:** no. Each file is its own document, and the documents are never joined. Those two bytes were never next to each other.
2. **1.5:** `(97, 98)`, `(98, 97)`, `(97, 98)`, so `(97, 98)` is found 2 times and `(98, 97)` 1 time. With the second document: 3 and 1, because the 98 that ends one document and the 97 that starts the next are not a pair.

**Your task, Part 2**

1. **1.6:** no. It looks only at the counts: the pair found most often wins, and a fixed rule settles ties.
2. **1.7:** 256; `[256, 256, 99]`; 257.
3. **1.8:** 2 times, at positions 0 and 1 and at positions 1 and 2. The merge produces `[256, 97]`. Replacement goes left to right without overlap: once the first two tokens are used up, the middle 97 is gone.
4. **1.9:** no. An identifier is a label, a name for one token. A bigger number does not mean a more important token.

**Why ties must break deterministically**

1. **1.10:** no, the order is unspecified. No: a tie needs a rule that gives the same answer every time.
2. **1.11:** `(32, 101)`, by left identifier, since 32 is smaller than 97. `(97, 32)`, by right identifier, since the left identifiers are equal and 32 is smaller than 98. `(97, 98)`, by count, since 3 is larger than 2.

**The rules are the tokenizer**

1. **1.12:** the ordered list of merge rules. It can cut new text into tokens and turn tokens back into text. The changed documents only cover the text that was trained on.
2. **1.13:** after rule 1: `[256, 32, 256]`. After rule 2: `[257, 256]`. In the wrong order, rule 2 finds nothing, because token 256 does not exist yet. Rule 1 then gives `[256, 32, 256]`: 3 tokens where the right order gives 2.

**Worked trace**

1. **1.14:** no. `train(5)` performs at most 5 merges. It stops as soon as no pair occurs at least twice.
2. **1.15:** counts 3, 1, 1, 1. `(97, 98)` wins and becomes token 256. The document becomes `[256, 256, 32, 256]`.
3. **1.16:** counts 1, 1, 1. It returns `false`, because no pair occurs at least twice. 1 merge in all, `vocabularySize()` returns 257, and the list holds 1 rule.

**What a token buys**

1. **1.17:** no, the rules are frozen. They were learned from the training text only.
2. **1.18:** 279, then 142, then 30. With no merges, every token is one byte.
3. **1.19:** too few: the view is only a few letters wide, so the machine cannot see the order label and the topping at once. Too many: whole phrases become single tokens that appear once or twice, which leaves nothing to learn from.
4. **1.20:** the first text looks like the training tickets, so the pairs the rules were learned from are in it. The second holds almost none of them. The rules were learned from one particular archive.
5. **1.21:** nothing is lost, and the rules are frozen. Bytes `[97, 98, 97, 98, 32, 97, 98]`, characters `abab ab`.

**One pass or many?**

1. **1.22:** no. The final documents are identical, and only the amount of work differs. About 2 times for the single pass, and about 4 times for multiple passes at their worst.
2. **1.23:** position 0: a match, append 256, move ahead 2. Position 2: tokens 97, 98, a match, append 256, move ahead 2. Position 4: no match, append 99, move ahead 1. New document `[256, 256, 99]`.

## <font color="#388bfd">Misconception Checkpoint</font>

> **Misconception:** Token identifier 301 is not "more meaningful" or "larger" than token identifier 17. Identifiers are labels.

## <font color="#388bfd">Optional Extensions</font>

1. **Incremental pair counts:** After a merge, update the counts around the replaced positions instead of recounting every document from scratch.
2. **Compression experiment:** Train with 64, 128, 256, and 512 merges and plot vocabulary size against tokens per original byte.
3. **Vocabulary browser:** Print each learned token's text in human-readable form, with newlines and tabs escaped.

---

The machine now possesses an alphabet, but an alphabet does not predict anything. The next chapter gives it the smallest possible memory.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Count every adjacent pair in a short list of tokens and name the pair that merges first, using the tie rule.
- [ ] Merge that pair left to right without overlap, and say when training must stop.
- [ ] Explain what the ordered list of merge rules lets the tokenizer do with text it never trained on.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Implement `encode` and `decode`, then show that decoding an encoded file returns the original file byte for byte.

---

[Assignment](ASSIGNMENT.md)

← Back to [Project Strata](../) | Next: [The Reader with One-Step Memory](../MarkovBaseline/)
