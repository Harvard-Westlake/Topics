<div align="center">

# Project Strata

*<font color="#8b949e">Project Strata is a tiny transformer language model that you build in Java, one layer at a time, from first principles.</font>*

</div>

---

A neighborhood pizzeria has kept everything for fifty years: order tickets, recipe cards, customer reviews, and delivery notebooks. The whole collection of documents (the pizzeria's archive) has been digitized, but sections are damaged or missing. (*Strata* are layers; a pizza is built in layers, and so is this machine.)

Your task is not to build a chatbot. It is to build a transparent statistical instrument that answers one precise question:

> **Given everything the machine has read so far, what is likely to come next?**

At the beginning, the machine cannot even distinguish a word from a newline. Over eleven chapters it will gradually acquire:

1. A symbol system.
2. One-step memory.
3. Selective access to earlier text.
4. Adjustable numerical parameters.
5. Internal representations.
6. The ability to learn from error.
7. Learned self-attention.
8. Efficient numerical machinery.
9. Several rounds of attention working together.
10. A complete training and generation system.
11. The ability to demonstrate, with evidence, that it improves over a Markov baseline.

The pizzeria's archive is the shared default *initial* source of truth, because it provides a coherent continuing example that everyone already has opinions about: pineapple on pizza starts an argument in any classroom, and an argument about which token comes next is exactly this course's subject. You may later replace it with another approved archive. The story is not fictional decoration. Every narrative event exposes a real technical limitation. For example, the course repeatedly uses diagnostic passages such as:

```text
Order A was topped with pineapple.
Order B was topped with pepperoni.
The topping on Order A was ______.
```

A one-token Markov model cannot reliably connect the blank with "pineapple." A Markov model with a longer memory, or any other fixed-window model, succeeds only when the relevant phrase is nearby. Widening the window does not rescue it: every extra token of memory multiplies the number of contexts the model must already have seen, and Chapter 2 measures how quickly the examples run out. An attention-based model has a mechanism for selecting the earlier mention of "Order A."

---

## <font color="#388bfd">Five Ideas Hold the Course Together</font>

Eleven chapters build many parts. Five ideas connect them, and each one is measured in a chapter instead of being asserted.

Two words recur in the table. A **dial** is one adjustable number inside the machine, and training is the turning of dials. A **flashcard** is one training example: a few tokens of text on the front, and the token that really came next on the back.

| | The idea | Where you watch it happen |
| --- | --- | --- |
| 1 | **The next token is the only teacher.** Nothing is ever labeled except what came next. | Chapter 4 grades a forecast against the next token. In Chapter 7 that one grade teaches a spotlight where to look. |
| 2 | **Blame only flows through dials.** A part can learn only if a small turn changes the result a little. | Chapter 3 makes a lookup soft, Chapter 4 follows a smooth loss downhill, and Chapter 6 delivers exact blame to every dial. |
| 3 | **Shared numbers carry a lesson from one example to the next.** That is what generalizing is, and it can hurt as well as help. | In Chapter 5 a flashcard about `pineapple` moves nearly every dial, and the forecast for `pepperoni` runs through those same dials, so a lesson learned on one topping carries over to the other. Chapter 6 shows the cost: retrain those shared dials on a new pattern, and the pizza skill they held is overwritten. |
| 4 | **The dials hold the procedure. The page holds the facts.** Training teaches the dials how to look something up. The thing being looked up is in the text the machine is reading. | Chapter 7's attention head (one trained spotlight that chooses which earlier token to read) answers tickets whose toppings it never saw paired in training, so the answer cannot be stored in its dials. Chapter 10's machine answers questions about tickets it wrote a moment ago. |
| 5 | **The data decides what is worth learning, and only a separating test shows what was learned.** | Chapter 2's context ladder: seven count tables, each reading one token further back than the last, where the amount of training text decides which one predicts best. Chapter 7's "Order B first" failure: a head trained only on tickets that list Order A first gets every ticket that lists Order B first wrong. Chapter 11's three suspects: three machines with the same perfect score for three different reasons, until one test tells them apart. |

Three design reasons ride along with the chain:

- **Depth is composition.** In Chapter 9 a second look reads what the first look wrote.
- **Position is data.** In Chapter 7 a head with no position cards scores exactly 50% on its own training tickets.
- **Stability is designed.** In Chapters 9 and 10 every stabilizer answers a failure you have already measured.

### <font color="#79c0ff">One animation per chapter</font>

Each chapter has one interactive page that shows its idea happening, and a short activity that asks for a prediction before anything is pressed. Chapter 2 is the largest chapter, so it has two more pages that step through its pipeline.

| Chapter | Animation | What it leaves you with |
| --- | --- | --- |
| 1 | [The Merge Loom](https://harvard-westlake.github.io/Topics/MiniGPT/Tokenizer/demos/merge-loom.html) ([source](Tokenizer/demos/merge-loom.html)) | A token is a learned abbreviation, and every merge fits more text into the same view. |
| 2 | [The Context Ladder](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/context-ladder.html) ([source](MarkovBaseline/demos/context-ladder.html)) | A longer memory sees more and runs out of examples faster. |
| 2 | [Count, Forecast, Grade, Speak](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/count-forecast-grade-speak.html) ([source](MarkovBaseline/demos/count-forecast-grade-speak.html)) | Counting writes the tables, and forecasting, grading, and speaking only read them. |
| 2 | [Split First, Then Merge](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/split-first-then-merge.html) ([source](MarkovBaseline/demos/split-first-then-merge.html)) | A tokenizer that has read the test text makes the score better than the model deserves. |
| 3 | [The Order Desk](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/order-desk.html) ([source](FixedAttention/demos/order-desk.html)) | Swap the toppings or change the question. Which experiment changes the attention weights? |
| 4 | [The Downhill Table](https://harvard-westlake.github.io/Topics/MiniGPT/TrainableBigram/demos/downhill-table.html) ([source](TrainableBigram/demos/downhill-table.html)) | A loss smooth enough to follow downhill rebuilds the counted table. |
| 5 | [Shared Cards](https://harvard-westlake.github.io/Topics/MiniGPT/ObjectNetwork/demos/shared-cards.html) ([source](ObjectNetwork/demos/shared-cards.html)) | One flashcard moves one row of a table and nearly every dial of a network. |
| 6 | [Three Starts](https://harvard-westlake.github.io/Topics/MiniGPT/ScalarAutograd/demos/three-starts.html) ([source](ScalarAutograd/demos/three-starts.html)) | Blame is exact, so dials that start identical stay identical. |
| 7 | [Learning Where to Look](https://harvard-westlake.github.io/Topics/MiniGPT/SingleHeadAttention/demos/learning-where-to-look.html) ([source](SingleHeadAttention/demos/learning-where-to-look.html)) | Nobody labels where to look: the next token teaches it. |
| 8 | [Glass Box and Engine](https://harvard-westlake.github.io/Topics/MiniGPT/DenseEngine/demos/glass-box-and-engine.html) ([source](DenseEngine/demos/glass-box-and-engine.html)) | The fast engine computes the same numbers, and only the time changes. |
| 9 | [Two Hops](https://harvard-westlake.github.io/Topics/MiniGPT/TransformerBlock/demos/two-hops.html) ([source](TransformerBlock/demos/two-hops.html)) | A shuffled ticket needs two looks, and one block has only one. |
| 10 | [The Machine Writes](https://harvard-westlake.github.io/Topics/MiniGPT/TrainingAndGeneration/demos/the-machine-writes.html) ([source](TrainingAndGeneration/demos/the-machine-writes.html)) | Some loss belongs to the data, and the machine writes by reading its own picks. |
| 11 | [Three Suspects](https://harvard-westlake.github.io/Topics/MiniGPT/Capstone/demos/three-suspects.html) ([source](Capstone/demos/three-suspects.html)) | One perfect score fits three explanations until a test separates them. |

---

## <font color="#388bfd">The Pattern Every Chapter Follows</font>

Every chapter uses the same recognizable structure:

| Stage | What happens |
| --- | --- |
| **Opening scene** | A short narrative shows the existing model failing. You see the failure before receiving the solution. |
| **Question to carry** | One persistent question you should be able to repeat while programming. |
| **Vocabulary before notation** | Every new term is defined before it appears in an equation, diagram, method name, or assignment specification. No term appears in an overview, a roadmap, or a list before the section that shows it, and a grid is drawn with labelled values before it is given a name. Acronyms are written in full before abbreviated forms appear. |
| **Worked trace** | A tiny complete example with numbers small enough to calculate by hand. Early chapters provide complete traces; middle chapters leave selected cells blank; later chapters require you to generate and interpret your own. |
| **Reference implementation** | The concept in its most inspectable form, even when that form is slow: an object-per-connection network, a scalar computation graph, a triple-loop attention implementation, an ASCII attention table. |
| **Efficient implementation** | Only after the concept is stable do you build the denser version used by the final model. |
| **Evidence checkpoint** | Observable proof: a test passes, a distribution sums to one, a model overfits a tiny dataset, a gradient matches a numerical approximation, a loss falls, a saved model reproduces its output exactly. |
| **Misconception checkpoint** | Each chapter explicitly confronts one misleading interpretation. |
| **Worksheet** | A printable sheet asks every idea of the chapter twice: Part 1 while you read, at each **Worksheet** line in the lesson, and Part 2 afterwards, on an example you have not seen. |
| **Animation and activity** | One interactive page that shows the chapter's idea happening, with a short activity that asks you to predict before you press. |
| **Optional extensions and one stretch goal** | Work past the core, never required. The core is always implementable with the Java Development Kit (JDK) alone, and access to stronger hardware never affects the required grade. |

---

## <font color="#388bfd">Who This Course Is For</font>

You should enter with Java and one earlier project, a Markov chain. Nothing else is assumed:

- Classes, interfaces, and inheritance
- Arrays and `ArrayList`
- `HashMap`
- File input and output
- A method that calls itself (recursion)
- Algebra: rearranging an equation and working with exponents
- A Markov chain: you have built a table of what follows what and used it to generate text

Everything else is taught in the chapter that first needs it:

| Idea | Taught in |
| --- | --- |
| A probability as a share of a count, and a forecast for every possible next token | Chapter 2 (after a four-row reminder of the Markov chain) |
| The natural logarithm, written $\ln$ and computed with `Math.log` | Chapter 2 |
| A list of numbers as a vector, and the dot product of two vectors | Chapter 3 |
| A slope, and stepping downhill along it | Chapter 4 |
| Walking a chain of calculations in order, forward and then backward | Chapter 6 |

Calculus, linear algebra, statistics, and graph algorithms are **not assumed**.

## <font color="#388bfd">Core Software Restriction</font>

The required implementation may use:

- Java standard-library classes
- `java.lang.Math`, `java.util`, `java.io`, `java.nio.file`
- JUnit for tests

It may **not** use:

- PyTorch, TensorFlow, or Deep Java Library
- General matrix packages
- Automatic-differentiation packages
- Tokenizer packages
- Pretrained models

## <font color="#388bfd">The Final Model</font>

You will build a small **decoder-only transformer language model**. "Decoder-only" means the model processes previous tokens and predicts the next token; it does not contain a separate input encoder. A reasonable standard configuration:

| Setting | Standard value |
| --- | ---: |
| Vocabulary size | 320–384 tokens |
| Context length | 32 tokens |
| Internal vector width | 32 numbers |
| Attention heads | 4 |
| Transformer blocks | 2 |
| Feed-forward width | 64 |
| Approximate parameters | 42,000 |

With a vocabulary of 384 tokens, width 32, two blocks, and an untied output matrix, the model contains approximately 42,200 trainable numbers: 12,288 in the token cards, 1,024 in the position cards, about 8,300 in each block, and 12,288 in the output matrix. That is large enough to demonstrate the complete algorithm but small enough to inspect and train using ordinary processor code. It is a **tiny transformer**, not a modern large language model.

Two blocks are the standard because Chapter 9 measures the difference: on shuffled order tickets a one-block machine stays near 50%, and a two-block machine reaches 100% on the tickets it trained on and 96% to 100% on pairings it never saw.

**Final success criterion.** Using the same training and held-out text:

$$\text{transformer validation loss} < \text{order-one Markov validation loss}$$

The transformer must make measurably better held-out next-token predictions than a bigram model.

---

## <font color="#388bfd">The Eleven Chapters at a Glance</font>

| Chapter | Title | Persistent question | Capability gained |
| --- | --- | --- | --- |
| 1 | [Patterns Become Tokens](Tokenizer/) | What should count as one symbol? | Byte-level tokens and learned Byte Pair Encoding merges |
| 2 | [The Reader with One-Step Memory](MarkovBaseline/) | What can be predicted from only the previous token? | Markov baseline and rigorous evaluation |
| 3 | [The Hand-Built Spotlight](FixedAttention/) | How can a token selectively use earlier information? | Conceptual causal self-attention without learning |
| 4 | [A Table That Learns](TrainableBigram/) | How can probabilities improve themselves? | Softmax, loss, gradients, and trainable bigram |
| 5 | [From Exact Symbols to Features](ObjectNetwork/) | How can similar patterns share knowledge? | Object-oriented neural network and forward propagation |
| 6 | [Following the Error Backward](ScalarAutograd/) | Which parameters caused a mistake? | Backpropagation and scalar automatic differentiation |
| 7 | [Learning What to Look For](SingleHeadAttention/) | If the text only says what came next, how does the machine learn where to look? | Trainable single-head causal attention, built on the scalar engine |
| 8 | [From Glass Box to Engine](DenseEngine/) | How can the same learning run fast without hiding what it does? | Dense arrays and explicit gradients, checked against the scalar engine |
| 9 | [A Team of Readers](TransformerBlock/) | What can the machine do with two looks that it cannot do with one? | Multi-head attention and stacked transformer blocks |
| 10 | [The Machine Writes](TrainingAndGeneration/) | What changes when the machine reads its own writing instead of the archive? | End-to-end transformer training and text generation |
| 11 | [The Trial of the Archive](Capstone/) | What did the machine actually learn, and what test could show you are wrong? | Domain experiment, separating tests, and responsible evaluation |

Learned attention comes before the fast engine on purpose. Chapter 6's scalar engine can already train one attention head, so Chapter 7 pays off the question the course opened with while the receipts are still visible. Chapter 8 then makes the same computation fast, with a result you care about already in hand.

This is a spiral curriculum. Attention appears first in a simple, non-learning form, then returns as learned single-head attention, multi-head attention, and finally stacked transformer computation. The [original transformer paper](https://arxiv.org/abs/1706.03762) introduced a network architecture based primarily on attention mechanisms; this course exposes that mechanism progressively instead of presenting the entire architecture at once. The [companion repository](https://github.com/andrewtheiss/llm-from-scratch) covers the same architectural destination (tokenization, transformer architecture, training, and generation) in a framework-backed, workshop-sized sequence.

### <font color="#79c0ff">Worksheets</font>

Every chapter has a printable worksheet. Part 1 is answered while you read, at each **Worksheet** line in the lesson, and its answers are at the end of the lesson page. Part 2 asks the same ideas again on an example you have not seen, with the lesson closed, and is handed in. To print one, open it and use the **Print** button at the top of the page. Chapter 3's worksheet is a PDF: open it and print it from there.

| Chapter | Worksheet | Part 1: as you read | Part 2: on your own |
|---|---|---|---|
| 1 | [Patterns Become Tokens](Tokenizer/WORKSHEET.md) | 1.1 to 1.23 | 1.24 to 1.35 |
| 2 | [The Reader with One-Step Memory](MarkovBaseline/WORKSHEET.md) | 2.1 to 2.27 | 2.28 to 2.42 |
| 3 | [The Hand-Built Spotlight](FixedAttention/assets/chapter-3-worksheet.pdf) | 3.1 to 3.16 | 3.17 to 3.24 |
| 4 | [A Table That Learns](TrainableBigram/WORKSHEET.md) | 4.1 to 4.57 | 4.58 to 4.78 |
| 5 | [From Exact Symbols to Features](ObjectNetwork/WORKSHEET.md) | 5.1 to 5.54 | 5.55 to 5.78 |
| 6 | [Following the Error Backward](ScalarAutograd/WORKSHEET.md) | 6.1 to 6.49 | 6.50 to 6.72 |
| 7 | [Learning What to Look For](SingleHeadAttention/WORKSHEET.md) | 7.1 to 7.20 | 7.21 to 7.32 |
| 8 | [From Glass Box to Engine](DenseEngine/WORKSHEET.md) | 8.1 to 8.20 | 8.21 to 8.32 |
| 9 | [A Team of Readers](TransformerBlock/WORKSHEET.md) | 9.1 to 9.20 | 9.21 to 9.32 |
| 10 | [The Machine Writes](TrainingAndGeneration/WORKSHEET.md) | 10.1 to 10.26 | 10.27 to 10.42 |
| 11 | [The Trial of the Archive](Capstone/WORKSHEET.md) | 11.1 to 11.26 | 11.27 to 11.45 |

---

## <font color="#388bfd">Reference Documentation</font>

Cross-cutting references consulted throughout the course:

| Document | Covers |
| --- | --- |
| [Model Museum](Docs/model-museum.md) | The cumulative comparison directory every assignment contributes to |
| [Ethics and Context Strand](Docs/ethics-and-context.md) | The per-chapter social-context questions |
| [Java Architecture](Docs/java-architecture.md) | The common cumulative package structure and shared interfaces |
| [Instructor Scaffolding](Docs/instructor-scaffolding.md) | What is provided versus what you implement, per chapter |
| [Acceptance Tests](Docs/acceptance-tests.md) | The permanent test suite that must keep passing as the project grows |
| [Grading](Docs/grading.md) | Assignment and capstone grading patterns |
| [Design Rationale](Docs/design-rationale.md) | Why the course is sequenced this way |

---

## <font color="#388bfd">Lessons</font>

| Week | Lesson | What you'll build |
| --- | --- | --- |
| 1 | [Patterns Become Tokens](Tokenizer/) | Byte Pair Encoding trainer: count adjacent pairs, merge the most frequent |
| 2 | [The Reader with One-Step Memory](MarkovBaseline/) | Uniform, unigram, and bigram models with held-out evaluation |
| 3 | [The Hand-Built Spotlight](FixedAttention/) | Three non-learning causal attention mechanisms |
| 4 | [A Table That Learns](TrainableBigram/) | Trainable bigram with softmax, cross-entropy, and gradient descent |
| 5 | [From Exact Symbols to Features](ObjectNetwork/) | Object-oriented fixed-context neural network, forward pass |
| 6–7 | [Following the Error Backward](ScalarAutograd/) | Scalar automatic-differentiation engine and a trained tiny network |
| 8 | [Learning What to Look For](SingleHeadAttention/) | Trainable single-head causal attention, tested on pairings it never saw |
| 9 | [From Glass Box to Engine](DenseEngine/) | Dense-array numerical engine verified against the scalar reference |
| 10 | [A Team of Readers](TransformerBlock/) | Multi-head attention, feed-forward network, and two stacked transformer blocks |
| 11–12 | [The Machine Writes](TrainingAndGeneration/) | Training loop, Adam, checkpointing, and text generation |
| 13–15 | [The Trial of the Archive](Capstone/) | Capstone experiment, ablation, and evaluation report |

Chapter 6 receives extra time because backpropagation is the largest conceptual transition. Chapter 10 receives extra time because integration bugs differ from algorithmic bugs. The capstone receives several weeks because training, evaluation, and writing cannot be compressed into one programming night.

---

## <font color="#388bfd">The Course Promise</font>

By the end of Project Strata you will have personally implemented and connected: a learned tokenizer, a Markov baseline, softmax probabilities, cross-entropy loss, gradient descent, neural embeddings, forward propagation, backpropagation, scalar automatic differentiation, dense numerical operations, causal self-attention, learned queries, keys, and values, multi-head attention, feed-forward computation, residual connections, normalization, an adaptive optimizer, checkpointing, autoregressive generation, controlled evaluation, and data and model documentation.

Most importantly, the story remains focused from the first page to the last:

> **How does a machine progress from counting what usually follows one symbol to selectively using an entire context, and how can we prove that the resulting system actually learned?**

---

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] State the one precise question the archive machine is built to answer.
- [ ] Name the five ideas that hold the course together and the chapter where each one is measured.
- [ ] State the final success criterion as a comparison between two measured quantities.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Estimate the parameter count of the standard configuration from its settings table.
