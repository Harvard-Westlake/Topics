<div align="center">

# The Hand-Built Spotlight

*<font color="#8b949e">Attention lets one position blend information from earlier positions, giving the most weight to the ones that match what it is looking for.</font>*

</div>

---

> Chapter 2 ended with receipts: generated text that loses the thread the moment the answer depends on anything farther back than one token. A sentence may contain thirty earlier tokens, but only one or two are useful for the next prediction. Remembering everything equally is not enough. The machine needs a spotlight: a way for the current position to examine earlier positions, decide how much each one matters, and combine the useful information. This week, every rule controlling the spotlight is written by you.

**Jump to:** [Day 1](Day1.md) | [Day 2](Day2.md) | [Worksheet](WORKSHEET.md)

## <font color="#388bfd">Question to Carry</font>

> **How can one position selectively use information from earlier positions?**

## <font color="#388bfd">The Table of Cards - Read This First</font>

Everything in this chapter happens on one tiny, fixed example. Someone has already handed you three cards from a stack of pizza orders, in this exact order:

```text
position 0:   PINEAPPLE   (the card carries: SWEET)
position 1:   PEPPERONI   (the card carries: SAVORY)
position 2:   PINEAPPLE   (the card carries: SWEET)   <- the current position
```

![Three cards in a row on a table, labeled position 0, position 1 and position 2. Each card shows its token in large letters on its face: PINEAPPLE, PEPPERONI, PINEAPPLE. Under each face is a smaller tag showing what the card carries: SWEET, SAVORY, SWEET. A label beside the faces reads the face, the token: how a card gets found. A label beside the tags reads what it carries: what gets used in a mix. An arrow under the cards shows the order on the table, and the card at position 2 is outlined in purple and marked as the current position.](assets/table-of-cards.svg)

Three ground rules:

1. **The sequence is given.** Nobody is generating these tokens. Chapter 2's sampler is switched off. We are *reading* a sequence that already exists, like a sentence already written on the page.
2. **Position means order, nothing more.** Position 0 is the first card, position 1 the second, position 2 the third.
3. **The table is not the library.** The cards on the table are only the tokens of *this* sequence. They are not the training text and not the vocabulary. This chapter has no training text at all: every number in it is written by hand.

### <font color="#79c0ff">What the reading is for</font>

The reason to read these three cards at all is the card that comes after them, which nobody has turned over yet:

```text
position:      0            1            2            3
card:          PINEAPPLE    PEPPERONI    PINEAPPLE    ?
                                         ^            ^
                                    standing here    the card to guess
```

- **The card to guess is one position ahead of the reader.** Standing at position 2, the newest card read, the job is a guess about position 3, which is not on the table.
- **Chapter 2's reader guessed from the current card alone.** It looked at the `PINEAPPLE` at position 2 and nothing else, so any two tables that end in `PINEAPPLE` got the same guess.
- **This chapter lets the current card collect from the cards before it first.** What it collects, together with what it holds itself, is what the guess is made from.

Almost all of this chapter is about the collecting: which earlier cards count, and for how much. [Day 2](Day2.md) ends by turning what was collected into a guess, so you can see what the collecting was for.

### <font color="#79c0ff">Why each card now carries something</font>

In Chapters 1 and 2 a token was only a name: one integer in a list. The only thing the machine knew about a token was which tokens tended to follow it. This chapter asks each token for one more thing, and the reason is in the question above: to *use information* from an earlier card, that card has to hold some.

- **A mix needs something that can be combined.** Half of the name `PINEAPPLE` plus half of the name `PEPPERONI` means nothing.
- **So every card comes with a short description of its token.** A description can be mixed: "mostly sweet, a little savory" is a meaningful result.
- **The description belongs to the token, not to the seat.** Both `PINEAPPLE` cards carry the same thing, wherever they sit.

How much does a card carry, and who decided it?

| When | What each card carries | Who wrote it |
| --- | --- | --- |
| Day 1 | One word: `SWEET` or `SAVORY` | A person, so the mixing can be followed by eye |
| Day 2 | Four numbers, one for each of four properties: topping, sweet, savory, laundry | A person: they are typed into the provided starter file |
| Chapter 5 onward | A longer list of numbers | The machine learns it |

So a card has two parts, and they do different jobs. Its **face** is the token (`PINEAPPLE`): the face is how a card gets *found*. What it **carries** (`SWEET`) is what gets *used* once it is found.

## <font color="#388bfd">One Matrix, Three Ways to Fill It</font>

Here is everything this chapter computes, in one picture. For each card, write a recipe: **how much of each card on the table goes into that card's mix.** Three cards means three recipes, and stacking the recipes makes a grid.

![A grid with three rows and three columns. The rows are labeled on the left as the card doing the mixing: standing at position 0, position 1 and position 2. The columns are labeled across the top as the card being mixed in: card 0 PINEAPPLE, card 1 PEPPERONI, card 2 PINEAPPLE. Row 0 holds 1, then two grey cells holding 0. Row 1 holds one half, one half, then a grey cell holding 0. Row 2 holds one third three times. A note beside each row shows that the row adds up to 1. The grey cells above the diagonal are labeled cards to the right, never allowed, always exactly 0. The bottom row is outlined and labeled the recipe for the card at position 2.](assets/attention-matrix.svg)

Read the grid one row at a time:

- **A row belongs to the card doing the mixing.** The bottom row is the recipe for the card at position 2.
- **A column is a card being mixed in.** The bottom row says: one third of card 0, one third of card 1, one third of card 2.
- **Every row adds up to 1,** because the numbers in a row are shares of one whole mix.
- **The grey cells are always exactly 0.** A card may use itself and the cards to its left, never a card to its right. Day 1 explains why.

This grid is the **attention matrix**. Each number in it is an **attention weight**: the share one card gets in another card's mix. The picture shows the simplest recipe there is, equal shares.

### <font color="#79c0ff">Three ways to fill the same grid</font>

Every way of filling the grid makes the same two moves:

1. **Score.** Each allowed card gets a **score**: any number, where a bigger number means "this card should count for more".
2. **Share.** The scores in a row are turned into weights that add up to 1.

The chapter fills the grid three ways. A way of filling it is called a **filling**. The three are alternatives: the grid is filled by Filling 1, **or** by Filling 2, **or** by Filling 3, never by two at once. They differ in one thing only, which is who writes the scores.

| Way to fill the grid | Who writes the scores | Card&nbsp;0 | Card&nbsp;1 | Card&nbsp;2 |
| --- | --- | ---: | ---: | ---: |
| **Filling&nbsp;1: equal&nbsp;scores** | Nobody. Every allowed card gets the same score. | 0.333 | 0.333 | 0.333 |
| **Filling&nbsp;2: manual&nbsp;scores** | You, with a points rule you make up. | 0.965 | 0.018 | 0.018 |
| **Filling&nbsp;3: computed&nbsp;scores** | Arithmetic on numbers written on the cards. | 0.384 | 0.233 | 0.384 |

The three number columns are the bottom row of the grid under each filling: the share of each card in the mix at position 2.

![The same three by three grid drawn three times side by side, titled Filling 1 equal scores, Filling 2 manual scores and Filling 3 computed scores. In all three the cells above the diagonal are grey and hold 0, and every row adds up to 1. Filling 1 holds 1.000; 0.500, 0.500; 0.333 three times. Filling 2 holds 1.000; 0.500, 0.500; 0.965, 0.018, 0.018. Filling 3 holds 1.000; 0.378, 0.622; 0.384, 0.233, 0.384. The bottom row of each grid is outlined in purple, and the word or sits between the grids. A caption reads same grid, same grey zeros, every row adds up to 1: only the scores behind the numbers changed.](assets/three-fillings.svg)

What stays the same in all three: the grid, the rows that add up to 1, and the grey zeros. What changes: who decides how big each share is.

**Worksheet:** to see if you understand the setup, do [questions 3.1 to 3.4](WORKSHEET.md).

## <font color="#388bfd">Two Days, Two Pages</font>

Each class period has its own page. Nothing on either page trains: you first learn *what* the spotlight computes, and how a machine finds good numbers for itself begins in Chapter 4.

| Day | Page | What happens | Homework |
| --- | --- | --- | --- |
| 1 | [Day 1: Mixing by Hand](Day1.md) | Stage 1 fills the grid with equal shares. Stage 2 fills it from scores you write by hand, and shows how scores become shares. | [Worksheet](WORKSHEET.md) questions 3.5 to 3.21, then [Assignment](ASSIGNMENT.md) Part 1 |
| 2 | [Day 2: Mixing by Arithmetic](Day2.md) | Cards become lists of numbers. Stage 3 computes the scores from those numbers, the whole calculation runs at one position, and the finished mix is turned into a guess about the next card. | [Worksheet](WORKSHEET.md) questions 3.22 to 3.39, then [Assignment](ASSIGNMENT.md) Part 2 |

Part 2 of the [worksheet](WORKSHEET.md) (questions 3.40 to 3.54) asks every idea once more on a table of cards you have not seen. Do it with both pages closed.

## <font color="#388bfd">The Starter Code</font>

The starter code is in [starter/](starter/): four files. One contains all the TODOs, and the rest are complete.

| File | Status | Role |
| --- | --- | --- |
| [FixedAttention.java](starter/FixedAttention.java) | **TODO&nbsp;1–7** | Every attention calculation in the chapter, plus provided validators |
| [AttentionFixtures.java](starter/AttentionFixtures.java) | Complete | The hand-written cards: the three-card table, GYM SOCK, the Order A retrieval sequence, and two example scoring rules |
| [ScoreRule.java](starter/ScoreRule.java) | Complete | The one-method interface a hand-written scoring rule implements |
| [Ch3_FixedAttention_Tester.java](starter/Ch3_FixedAttention_Tester.java) | Complete | Reproduces every worked trace in this chapter and runs the required tests |

Each TODO belongs to one filling, or to the machinery all three fillings share:

| TODO | Method | What it builds | Taught on |
| --- | --- | --- | --- |
| 1 | `uniformCausalWeights` | **Filling 1: equal scores** | Day 1 |
| 2 | `stableSoftmax` | Shared: turns any row of scores into shares | Day 1 |
| 3 | `applyWeights` | Shared: mixes what the cards carry, using any filling's grid | Day 1 |
| 4 | `dotProduct` | The arithmetic behind Filling 3, on its own first | Day 2 |
| 5 | `ruleBasedCausalWeights` | **Filling 2: manual scores** | Day 2 |
| 6 | `dotProductCausalWeights` | **Filling 3: computed scores**, which the code calls dot-product scores | Day 2 |
| 7 | `formatMatrix` | Shared: prints any filling's grid | Day 2 |

## <font color="#388bfd">Evidence Checkpoint</font>

Four observations your finished code must produce:

1. **Three matrices, one table of cards.** Print the Filling 1, Filling 2, and Filling 3 attention matrices for the three-card table. Every row sums to approximately 1, and every cell above the diagonal is exactly 0.000.
2. **The spotlight beats the blur.** At position 2, the `sweet` number is 0.667 under equal shares and 0.767 under computed scores. Print both.
3. **Retrieval works.** On the provided Order A retrieval sequence, your manual scores put most of the earlier-position weight on the `Order A` and `pineapple` cards, not on the `Order B` and `pepperoni` cards.
4. **The future is powerless.** Replacing the last card with GYM SOCK leaves the mixes at positions 0 and 1 identical.

## <font color="#388bfd">Misconception Checkpoint</font>

> **Misconception:** Attention is a weighted routing calculation, not a human act of noticing or understanding.

Each trap below caught a real learner. The page that settles each one is named beside it.

| If you catch yourself thinking… | Remember | Settled on |
| --- | --- | --- |
| "The positions are being generated as we go." | The sequence is given. Attention reads, and Chapter 2's sampler is off. | This page |
| "All previous positions means everything in the training text." | Only the cards on the table. This chapter has no training text at all. | This page |
| "Scoring a card means guessing the card that comes next." | Scores go to cards already on the table. The guess about the next card is made afterwards, from the finished mix. | Day 1 |
| "A score of 4 means a probability of 4." | Scores are arbitrary numbers. Only after softmax do they become weights that add up to 1. | Day 1 |
| "Softmax gave PEPPERONI weight zero." | Softmax never gives an allowed card exactly zero. Exact zeros come only from the cards to the right. | Day 1 |
| "The query is built from the whole sentence." | The query comes from the current position alone. It is *compared against* every allowed key. | Day 1 |
| "Just multiply the token identifiers from Chapter 1." | Identifiers are labels. Only a list of properties can be compared by arithmetic. | Day 2 |
| "Matrices are new math I haven't learned." | A matrix here is a stack of cards, and matrix multiplication is your loop run once per row. | Day 2 |
| "Stage 3 is built on top of Stage 1's matrix." | The three fillings never stack: each one replaces the scores of the one before. | Day 2 |
| "The asking card should not be in its own mix." | It is the newest card read, and the only card Chapter 2's reader used. The spotlight adds the earlier cards to it. | Day 2 |
| "The card with the largest weight is the machine's guess." | A weight says where the mix was collected from. The guess is about a card that is not on the table. | Day 2 |
| "A large attention weight explains the model's decision." | A weight says where information was collected from, which is not the whole reason for an output. | Day 2 |

## <font color="#388bfd">Optional Extensions</font>

1. Interactive HTML attention heat map: color each attention-matrix cell by its weight. (The [Classmate Matrix](demos/classmate-matrix.html) source is a worked example. Build yours from your own attention code.)
2. Distance-based attention penalty added to a `ScoreRule`.
3. Local attention that considers only the most recent `k` positions.
4. Comparison between masked and unmasked attention on the same sequence.
5. Entropy measurement: a number describing how concentrated or spread out each attention row is.
6. Rule-based retrieval challenge using synthetic sequences you author for a classmate.

---

You have built a useful spotlight, but every rule was written manually: you chose the +4, you chose the four properties, you decided toppings matter. Modern models receive none of that. The next question is how numbers like these can adjust *themselves*, and it begins with a table that learns.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Turn a row of scores into attention weights by hand, leaving out the cards to the right.
- [ ] Trace the whole calculation (score, mask, softmax, blend) at one position of the three-card table.
- [ ] Explain what makes the spotlight a soft lookup, and why a future card's weight is exactly zero.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Add a sharpness setting that multiplies every score before softmax, and find the value where the spotlight behaves like `HashMap.get`.

---

[Assignment](ASSIGNMENT.md)

← [The Reader with One-Step Memory](../MarkovBaseline/) | Next: [A Table That Learns](../TrainableBigram/)
