<div align="center">

# The Reader with One-Step Memory
*<font color="#8b949e">A bigram model predicts the next token from the one before it by counting what followed what, and a loss function grades every such prediction.</font>*

</div>

---

> The archive machine can now read every page as integers. Yet when asked what comes next, it has no answer. Your first prediction system will have a memory of exactly one token. It will ask: "Whenever I saw this token before, what usually followed it?" The result will sometimes look surprisingly convincing, and then fail whenever the answer depends on anything farther back.

## <font color="#388bfd">Question to Carry</font>

> **What can be predicted when the model remembers only the previous token?**

**Worksheet:** this chapter has a printable [worksheet](WORKSHEET.md). Stop at each Worksheet line below and do the questions it names.

## <font color="#388bfd">Vocabulary</font>

Every term below is used in this chapter, roughly in the order it appears.

| Term | Definition |
| --- | --- |
| Language model | A system that gives a probability to every possible next token. |
| Context | The earlier tokens a model is allowed to use when it predicts. |
| Markov model | A model whose forecast depends on its current state alone. The Markov chain you have already built is one. |
| State | What a Markov model remembers at one moment: here, exactly one token. |
| Transition | One move from a token to the token right after it. |
| Unigram | One token on its own. A unigram model counts how often each token appears. |
| Bigram | Two tokens in a row. A bigram model counts transitions. |
| Baseline | A simple model kept for comparison, so a more complicated one can prove it is better. |
| Conditional probability | The probability of one thing given that another is known, written $P(\text{next} \mid \text{current})$. |
| Likelihood | The probability a model gave to a whole stretch of text that really occurred. |
| Arithmetic underflow | A computed value so close to zero that the computer rounds it to exactly zero. |
| Loss | A penalty score for a model's predictions. Lower is better. |
| Negative log-likelihood, abbreviated NLL | The loss this course uses: the sum of $-\ln P$ over every graded prediction. |
| Perplexity | The loss restated as the number of equally likely choices the model was, on average, choosing between. |
| Bit | One yes-or-no answer. |
| Bits per byte | The loss restated as the number of bits a compressor built on the model would need for each byte of the original file. |
| Categorical distribution | A list of probabilities, one for each choice in a fixed set, that adds up to 1. |
| Smoothing | Reserving a little probability for things never seen in training. |
| Additive smoothing | Smoothing by adding the same small constant $\alpha$ to every count. |
| Laplace smoothing | Additive smoothing with $\alpha = 1$. |
| Hyperparameter | A setting the experimenter chooses instead of the model learning it, such as $\alpha$. |
| Training set | The text the model counts. |
| Validation set | Text the model never counts, used to compare settings. |
| Test set | Text the model never counts, scored once at the end. |
| Held-out text | The validation and test sets together: text kept away from the counting. |
| Data leakage | Any way information from held-out text reaches the model before it is graded on that text. |
| Sampling | Picking one outcome at random, with each outcome's chance equal to its probability. |
| Seed | The starting number of a random generator. The same seed gives the same draws. |

## <font color="#388bfd">What Is Actually New Here</font>

You have built a Markov chain before, so the first idea in this chapter is a review: **count what followed what**. Take five tokens:

```text
pineapple  pizza  pepperoni  pizza  pineapple
```

Five tokens hold four moves from one token to the next. Tally each move under the token it started from:

| Current token | Followed by | Times |
| --- | --- | ---: |
| `pineapple` | `pizza` | 1 |
| `pizza` | `pepperoni` | 1 |
| `pizza` | `pineapple` | 1 |
| `pepperoni` | `pizza` | 1 |

After `pizza`, the tally says `pepperoni` half the time and `pineapple` half the time. This is the table your Markov chain kept: each current token is a **state**, and each row counts the moves out of that state. The table is the entire model. A model that predicts from its current state alone is called a **Markov model**, and because this one counts tokens two at a time it is also called a **bigram model**. The counting is a `HashMap` and a loop.

The chapter keeps that table and changes three things about how it is used:

| | The Markov chain you built | This chapter's bigram model |
| --- | --- | --- |
| What the table is for | Picking one next word | Giving a **probability to every possible next token** |
| How you know it is good | You read what it wrote | A score measured on text it never counted |
| A move it never counted | Can never happen | Gets a small probability: unlikely instead of impossible |

The first change raises a question a lookup never has to face:

> **How do you grade a prediction that never commits to a single answer?**

That question (not the counting) is the real challenge of this chapter. The answer is a **loss**: one number that says how good a model's forecasts were. It is the measuring stick for *every model you build for the rest of the course*. The transformer in Chapter 10 will be judged by exactly the same number you implement this week. Keep this chapter runnable through Chapter 11: it is the course's permanent baseline.

Four questions carry the chapter, and each answer raises the next one:

1. [How do you grade a forecast that never commits to one answer?](#assigning-probability-to-reality)
2. [Which models are worth grading, and what does each one know?](#the-ladder-of-three-models)
3. [What breaks when a count is zero, and how is it repaired?](#why-smoothing-exists)
4. [Which text may the grade be measured on?](#prediction-not-memorization-the-experiment-boundary)

**Worksheet:** to see if you understand what this chapter keeps from your Markov chain and what it changes, do [questions 2.1 to 2.3](WORKSHEET.md).

## <font color="#388bfd">Assigning Probability to Reality</font>

To understand **negative log-likelihood** (NLL), start with what a language model is actually trying to do: **assign a probability to reality.**

If a model is good, it will say that the actual text in your test set (the text that really occurred) had a high probability of occurring. If the model is bad, it will be *surprised* by the test set and assign it a very low probability. Everything in this section is the step-by-step construction of that idea into a number your code can compute.

Three pieces of notation appear below. Each one is something you already write in Java.

| Symbol | Read it as | In code |
| --- | --- | --- |
| $P(\text{pepperoni} \mid \text{pizza})$ | the probability that `pepperoni` comes next, given that the current token is `pizza` | one cell of the tally, turned into a fraction: here $\frac{1}{2}$ |
| $\sum_{i=1}^{N}$ | add up one term for each $i$ from 1 to $N$ | a `for` loop with `total +=` |
| $\ln$ | the natural logarithm, the only logarithm this course uses | `Math.log` |

### <font color="#79c0ff">Step A: Likelihood - the core idea</font>

The model's job is one next token at a time. But one prediction is not a grade: any model can get one token right by luck. A document asks for the same job again and again, once at every position, so a fair grade has to cover **every next-token prediction in the document at once**.

Take a new line that the tally never counted:

```text
pizza  pineapple  pizza  pepperoni  pizza
```

The first token has nothing before it, so it is not graded. Each of the other four is one prediction, and the tally from the top of the chapter gives each one a probability:

| Current token | What really came next | Probability the tally gave it |
| --- | --- | ---: |
| `pizza` | `pineapple` | $\frac{1}{2}$ |
| `pineapple` | `pizza` | $1$ |
| `pizza` | `pepperoni` | $\frac{1}{2}$ |
| `pepperoni` | `pizza` | $1$ |

To turn four predictions into one number, multiply them, the same way the chance of two coin flips both landing heads is $\frac{1}{2} \times \frac{1}{2}$:

$$L = P(\text{pineapple} \mid \text{pizza}) \times P(\text{pizza} \mid \text{pineapple}) \times P(\text{pepperoni} \mid \text{pizza}) \times P(\text{pizza} \mid \text{pepperoni})$$

$$L = \tfrac{1}{2} \times 1 \times \tfrac{1}{2} \times 1 = \tfrac{1}{4}$$

This number is the **likelihood**: the probability the model gave to the whole line. It is not a different goal from next-token prediction. It is every next-token prediction graded together: each factor is one forecast, and one bad forecast drags the whole product down. The higher the likelihood, the better the model matches reality. In principle, we could stop here: train models, compute likelihoods on held-out text, and crown the model with the highest one.

### <font color="#79c0ff">Step B: The logarithm - the engineering fix</font>

Pure likelihood has a fatal mechanical problem. Four predictions already brought the product down to $\frac{1}{4}$, and a real test document asks for thousands. Probabilities are fractions: numbers like $0.05$. If your test document has 10,000 tokens, you are multiplying 10,000 such fractions together, and the product shrinks at every step. The true answer is about $10^{-13{,}010}$, and the smallest number a Java `double` can hold is about $10^{-324}$: multiply by $0.05$ again and again and a `double` reaches exactly $0.0$ on the 249th multiplication. This is called **arithmetic underflow**, and once it happens, every model scores identically: zero.

The fix is the logarithm. Because of the rule

$$\ln(A \times B) = \ln(A) + \ln(B)$$

taking the logarithm transforms the impossible multiplication into a safe addition:

$$\ln L = \ln \tfrac{1}{2} + \ln 1 + \ln \tfrac{1}{2} + \ln 1 = -0.693 + 0 - 0.693 + 0 = -1.386$$

Now, instead of shrinking toward zero, the running total just becomes increasingly negative (the logarithm of a fraction is a negative number) and negative numbers of any size are easy for a computer to hold.

Notice what the sum did to the grade: it is now **one term per prediction**. The grade for the whole line is the grades of its next-token predictions, added up.

### <font color="#79c0ff">Step C: The negative - the machine learning convention</font>

Machine learning optimizes models by *minimizing* a **loss function**: think of golf, where a lower score is better. Log-likelihood points the wrong way for that: it is a negative number we want to push *toward zero*. So we multiply by $-1$ to make it a positive penalty that we want to shrink:

$$\text{NLL} = -\sum_{i=1}^{N} \ln P(w_i \mid w_{i-1})$$

| Piece | Meaning | On the pizza line |
| --- | --- | --- |
| $N$ | how many predictions are graded | 4 |
| $w_i$ | the token that really came next at prediction $i$ | `pineapple`, `pizza`, `pepperoni`, `pizza` |
| $w_{i-1}$ | the token just before it: the current token | `pizza`, `pineapple`, `pizza`, `pepperoni` |
| NLL | the total penalty | $0.693 + 0 + 0.693 + 0 = 1.386$ |

Lower NLL means better forecasts. Each term $-\ln P$ has a natural reading as **surprise**: an outcome the model expected costs little; an outcome the model called nearly impossible costs enormously. (Note the extreme case: if the model assigns the true next token probability $0$, the penalty is $-\ln 0 = \infty$. Hold that thought: it is exactly why smoothing exists later in this lesson.)

A longer document always has a larger total, so the last move is to divide by the number of predictions: $1.386 \div 4 = 0.347$. This **average loss** is the measuring stick: the surprise per next-token prediction. The detour through the whole line ends where it started, with a score for predicting the next token. The whole line was only the way to make that score fair, by averaging over every prediction instead of trusting one.

**Worksheet:** to see if you understand how four forecasts become one loss, do [questions 2.4 to 2.6](WORKSHEET.md).

### <font color="#79c0ff">Why not accuracy?</font>

Why not grade like a quiz: the percentage of next tokens guessed exactly right?

Because accuracy is all-or-nothing, and probabilistic predictions live in the in-between. Suppose the text says *"I drank a glass of milk."*

- **Model A** predicts "water" with 51% confidence and "milk" with 49%.
- **Model B** predicts "concrete" with 99% confidence and "milk" with 1%.

Accuracy gives both models the same score (zero, both guessed wrong), treating them as equally bad. That is plainly false: Model A nearly had it; Model B was arrogantly, absurdly wrong. NLL separates them exactly as it should: Model A pays $-\ln(0.49)$, a modest penalty, while Model B pays $-\ln(0.01)$, a huge one. **NLL measures confidence and nuance, not just right and wrong.**

### <font color="#79c0ff">Why not mean squared error?</font>

Mean squared error is the right tool for *continuous* quantities: predicting a house price, where being off by \$1,000 is measurably better than being off by \$100,000. But next-token prediction is a **categorical** problem. There is no mathematical distance between the token "Apple" and the token "Zebra": token 301 is not "far from" token 17; they are just different categories (remember Chapter 1's misconception: identifiers are labels). Squaring the difference between token identifiers would measure something meaningless.

NLL (which is mathematically identical to **cross-entropy loss**, a name you will meet again in Chapter 4) is designed precisely for this situation: it measures how far the model's probability distribution is from the distribution of what actually happened.

### <font color="#79c0ff">Perplexity: the human translation</font>

NLL is mathematically ideal for computers and nearly meaningless to humans. "My model's average NLL is 4.2" gives you no intuition at all. That is why your `EvaluationResult` record carries two translations, and the first is **perplexity**:

$$\text{perplexity} = e^{\text{average loss}}$$

Perplexity answers: *on average, how confused was the model at each step?* A perplexity of 50 means that at every prediction, the model was as confused as if it were rolling a fair 50-sided die.

On the pizza line the average loss was $0.347$, so the perplexity is $e^{0.347} = 1.41$. Two of the four predictions were a coin flip between 2 tokens and two were certain (1 token), and 1.41 is the average in between.

Two anchor points make this concrete, and give you a free correctness test:

- Your **uniform model** with vocabulary size 512 must have a perplexity of **exactly 512** on any text. It is maximally confused; its average loss is exactly $\ln V$ (about $6.24$ for $V = 512$, about $5.55$ for $V = 256$). If your evaluation prints anything else, the bug is in the evaluation, not the model.
- A **perfect model** that assigns 100% to the true next token every time has perplexity **1**: no confusion at all.

Every real model lives between those poles, and this week you will watch the bigram model pull away from 512 toward something meaningfully smaller.

### <font color="#79c0ff">Bits per byte: the compression test</font>

The second translation starts from a claim that sounds unrelated to grading: **predicting text and compressing text are the same skill.**

Play a guessing game. You are at the pizzeria counter with an order line, and the kitchen has to learn that line from you. The kitchen holds the same tally you do, and it may only ask yes-or-no questions. One yes-or-no answer is one **bit**.

- After `pizza`, the tally says `pepperoni` or `pineapple`, half and half. The kitchen asks "pepperoni?" and you answer once: **1 bit**.
- After `pepperoni`, the tally says `pizza` every time. The kitchen already knows: **0 bits**.
- If four toppings were equally likely, the kitchen would need two questions ("one of the first two?", then "the first of those?"): **2 bits**.

The pattern: an outcome the model gave probability $\frac{1}{2}$ costs 1 bit, $\frac{1}{4}$ costs 2 bits, $\frac{1}{8}$ costs 3 bits, and probability $1$ costs nothing. That is Step C's **surprise** again, counted in yes-or-no answers.

Now send the whole line `pizza pineapple pizza pepperoni pizza`. Once the kitchen knows it starts with `pizza`, the other four words cost $1 + 0 + 1 + 0 = 2$ bits. Typed out as plain text, those four words take 32 bytes, which is 256 bits. The kitchen rebuilt 256 bits of text from 2 answers, and the only thing that made it possible was the tally's forecasts. Better forecasts leave fewer answers to send, and a perfect forecast leaves none. **That is why a prediction score can be read as a compression score.**

> **Note:** You have already built one compressor: Chapter 1's merges gave the most predictable pairs their own short names.

**From loss to bits.** Your loss was measured with the natural logarithm, and bits come from the base-2 logarithm. The two differ only by a fixed conversion factor, the way inches and centimeters do: $\log_2 x = \ln x \div \ln 2$. Here $\ln 2$ is just a number, $0.693$ (it is not a division by two), and dividing by it is a change of units and nothing more. Check it on the pizza line: the total NLL was $1.386$, and $1.386 \div 0.693 = 2$ bits, the same 2 the guessing game counted.

**Per byte.** Spread those bits over the size of the original file and you get **bits per byte**:

$$\text{bits per byte} = \frac{\text{totalNll}}{\ln(2) \cdot \text{originalByteCount}}$$

| Piece | Meaning |
| --- | --- |
| $\text{totalNll}$ | the summed surprise over every graded prediction, in natural-logarithm units |
| $\ln(2)$ | the conversion from those units to bits: $0.693$ |
| $\text{originalByteCount}$ | the size of the original text in bytes, before any tokenizing |

Bits per byte answers a startlingly physical question: *if this language model powered a file compressor, how many bits would it need to store each byte of the original text?* Uncompressed text costs exactly 8 bits per byte. If your bigram model achieves 3.5 bits per byte, it has found enough pattern in the text to store the file in less than half its size.

Bits per byte has one more job: it is the only fair way to compare models that use **different tokenizers**. Average loss *per token* changes meaning when the tokenizer changes what "one token" is; bits per original byte does not.

### <font color="#79c0ff">One measuring stick, three readouts</font>

There is one measurement: the **total NLL**, the summed surprise over every graded prediction. Everything else is that same number in other units, the way one distance can be read in miles or in kilometers.

| Readout | How it is computed | On the pizza line | What it tells you | In `EvaluationResult` |
| --- | --- | ---: | --- | --- |
| Total NLL | add $-\ln P$ for every prediction | 1.386 | the total surprise | `totalNll` (you accumulate this in `evaluate`) |
| **Average loss** | total NLL ÷ predictions | 0.347 | the surprise per next-token prediction | `averageLoss()` |
| Perplexity | $e^{\text{average loss}}$ | 1.41 | how many equally likely choices the model was choosing between | `perplexity()`: literally `Math.exp(averageLoss())` |
| Bits per byte | total NLL ÷ ($\ln 2$ × bytes in the original text) | 2 bits in all | how small a compressor built on the model could make the file | `bitsPerByte(originalByteCount)` |

When this course says "the measuring stick" or "the loss," it means the **average loss**. Perplexity and bits per byte never disagree with it about which of two models is better on the same tokens. They only make the number easier to read: one as a count of choices, the other as a file size.

**Worksheet:** to see if you understand why this loss was chosen and how to read it, do [questions 2.7 to 2.10](WORKSHEET.md).

## <font color="#388bfd">The Ladder of Three Models</font>

The measuring stick is built: average loss, read off text the model never counted. But a ruler with nothing to measure tells you nothing, and one loss on its own tells you almost as little. Is $0.8$ good? A loss only means something next to another loss.

So you will build **three** models and grade them with the same stick on the same text. Each one knows exactly one thing more than the one before it. That is why it is a ladder: every rung is one step up in knowledge, and the drop in loss from one rung to the next measures what that one piece of knowledge is worth.

| # | Model | What it knows | What it ignores | Its forecast for the next token | The question it answers |
| ---: | --- | --- | --- | --- | --- |
| 1 | **Uniform** | Only the vocabulary size $V$ | The corpus *and* the current token | Every token gets $\frac{1}{V}$ | What does a forecast cost when you know nothing? |
| 2 | **Unigram** | How often each token appears overall | The current token | Each token's share of all the tokens counted | What is it worth to know which tokens are common? |
| 3 | **Bigram** | What followed each token in training | Everything before the current token | Each token's share of what followed the current token | What is it worth to remember one token? |

Here are the three forecasts for the token after `pizza`, taken from the five-token line at the top of the chapter (`pineapple` twice, `pizza` twice, `pepperoni` once):

| # | Model | `pineapple` | `pizza` | `pepperoni` |
| ---: | --- | ---: | ---: | ---: |
| 1 | Uniform | $\frac{1}{3}$ | $\frac{1}{3}$ | $\frac{1}{3}$ |
| 2 | Unigram | $\frac{2}{5}$ | $\frac{2}{5}$ | $\frac{1}{5}$ |
| 3 | Bigram | $\frac{1}{2}$ | $0$ | $\frac{1}{2}$ |

Read the ladder as two subtractions:

- **Model 1's loss minus model 2's loss** is the value of knowing corpus frequencies.
- **Model 2's loss minus model 3's loss** is the value of remembering **one** token of context.

Later chapters add rungs to this same ladder, always judged by the same loss.

**Worksheet:** to see if you understand the ladder of three models, do [questions 2.11 and 2.12](WORKSHEET.md).

## <font color="#388bfd">From Counts to Probabilities</font>

Models 2 and 3 are built by counting, and counting is the familiar part. Your earlier Markov chain stopped there: it used the counts to pick a next word. The loss cannot grade a pick. It needs a **probability for every possible next token**, so each row of counts has to become a row of fractions that add up to 1. That conversion is the one new step on the modeling side, and it takes two moves: divide (this section) and repair the zeros (the next section, where this model stops matching your Markov chain).

The model never sees words. Chapter 1 turned text into token identifiers, so give the three tokens of the pizza line their numbers:

| Token | Identifier |
| --- | ---: |
| `pineapple` | 0 |
| `pizza` | 1 |
| `pepperoni` | 2 |

Here is the same five-token line as the model receives it, with a vocabulary of three tokens ($V = 3$):

```text
pineapple   pizza   pepperoni   pizza   pineapple
[   0,        1,        2,        1,        0   ]
```

Walk it once, recording each transition `current -> next`. The result is the tally from the top of the chapter, drawn as a grid: one row for every current token, one column for every next token.

| Current token | next is 0 `pineapple` | next is 1 `pizza` | next is 2 `pepperoni` | Row total |
| --- | ---: | ---: | ---: | ---: |
| 0 `pineapple` | 0 | 1 | 0 | 1 |
| 1 `pizza` | 1 | 0 | 1 | 2 |
| 2 `pepperoni` | 0 | 1 | 0 | 1 |

The row total for `pineapple` is 1, not 2. The line ends on `pineapple`, and a last token starts no transition.

Counts alone are not predictions. A prediction must answer: *given that I am looking at token 1 right now, how should I divide 100% of my belief among the possible next tokens?* That word "divide" is the reason we normalize: the numbers for each current token must sum to exactly 1, because exactly one of the options will happen.

So we divide each count by its **row total**. Row 1 (transitions leaving `pizza`) has total 2:

$$P(0 \mid 1) = \frac{1}{2} = 0.5 \qquad P(1 \mid 1) = \frac{0}{2} = 0.0 \qquad P(2 \mid 1) = \frac{1}{2} = 0.5$$

The vertical bar is read "given": $P(0 \mid 1)$ is the probability that token 0 comes next *given* that the current token is 1. This is a **conditional probability**, the load-bearing idea on the modeling side of this chapter.

A bigram model is not merely a table of frequent pairs. Each **row** of the table is a separate categorical distribution, conditioned on the current token.

> **Conceptual hinge:** Asking the model "what comes next?" means selecting one row and reading it as a forecast.

But look at what the calculation just claimed: $P(1 \mid 1) = 0$. After seeing `pizza` exactly twice, the model has concluded that `pizza` can **never** be followed by `pizza`: not "rarely," but *impossible*. You already know from Step C what that costs. The first customer who orders `pizza pizza` makes one term of the loss $-\ln 0 = \infty$, and one infinite term makes the whole evaluation infinite.

**Worksheet:** to see if you understand how a row of counts becomes a forecast, do [questions 2.13 to 2.15](WORKSHEET.md).

## <font color="#388bfd">Why Smoothing Exists</font>

To understand why smoothing is necessary (and what the `alpha` variable in your constructors is actually doing), look at the biggest flaw in basic probability models.

### <font color="#79c0ff">The zero probability problem</font>

Imagine you train a bigram model on a million books, but the phrase *"hilarious toaster"* never appears once. The entry `counts["hilarious"]["toaster"]` is 0. When your model is asked for the probability of "toaster" following "hilarious," it does the math:

$$\frac{0}{\text{rowTotal}} = 0.0$$

This is catastrophic, and you already know both reasons from the loss section. The probability of a whole sentence is the product of the probabilities of its parts. If even a single transition is exactly $0.0$, multiplying it by everything else instantly turns the entire sentence's probability to zero. The model is declaring, *"this sentence is mathematically impossible,"* merely because it never saw one specific word pairing. And on the measurement side, $-\ln 0 = \infty$: one unseen transition detonates the entire evaluation.

Your held-out text **will** contain such transitions. That is not bad luck; it is the nature of language. Real text keeps producing reasonable pairings that no finite training corpus happens to contain: that is precisely why "hilarious toaster" is a *sentence you just understood* and simultaneously a count of zero.

### <font color="#79c0ff">The solution: additive smoothing</font>

The fix must guarantee the numerator is never zero, and it does so by adding a small pretend count to every single count. Here is the raw, unsmoothed unigram formula:

$$P(w) = \frac{\text{count}(w)}{N}$$

and here is the additively smoothed version:

$$P(w) = \frac{\text{count}(w) + \alpha}{N + \alpha V}$$

The bigram model applies the same repair to each row separately:

$$P(\text{next}=j \mid \text{current}=i) = \frac{\text{count}(i,j)+\alpha}{\text{rowTotal}(i)+\alpha V}$$

Every term in those formulas, with its value on the pizza line and its name in the starter code:

| Term | Meaning | On the pizza line | In the starter code |
| --- | --- | --- | --- |
| $w$ | the token whose probability is being asked for | `pizza` | `nextToken` |
| $\text{count}(w)$ | how many times token $w$ appeared in training | 2 | `counts[nextToken]` in `UnigramModel` |
| $N$ | how many tokens were counted in all | 5 | `totalCount` |
| $V$ | the vocabulary size: how many different tokens exist | 3 | `vocabularySize` |
| $\alpha$ (alpha) | the pretend count added to every token | 1 in this example | `alpha` |
| $i$ and $j$ | the current token and the next token | `pizza` and `pepperoni` | `currentToken` and `nextToken` |
| $\text{count}(i,j)$ | how many times $j$ came right after $i$ | 1 | `counts[currentToken][nextToken]` in `BigramModel` |
| $\text{rowTotal}(i)$ | how many transitions started at $i$: the sum of row $i$ | 2 | `rowTotals[currentToken]` |

Exactly how the two new pieces work:

- **The numerator ($+\,\alpha$).** We pretend we saw every possible token $\alpha$ more times than we actually did. A token that appeared 0 times now has an effective count of $\alpha$. It is no longer impossible, just highly unlikely.
- **The denominator ($+\,\alpha V$).** The golden rule of probability is that all possible outcomes must sum to exactly $1.0$. We just added $\alpha$ to the numerator of *every one* of the $V$ tokens in the vocabulary, so the fractions became top-heavy. To rebalance the scales, we add $\alpha \times V$ to the denominator, exactly the total amount of fake count we handed out.

Redo the pizza grid with $\alpha = 1$ and $V = 3$. Every count gains 1 and every row total gains 3:

| Current token | next is 0 `pineapple` | next is 1 `pizza` | next is 2 `pepperoni` | Row sum |
| --- | ---: | ---: | ---: | ---: |
| 0 `pineapple` | $\frac{0+1}{1+3} = 0.25$ | $\frac{1+1}{1+3} = 0.50$ | $\frac{0+1}{1+3} = 0.25$ | 1 |
| 1 `pizza` | $\frac{1+1}{2+3} = 0.40$ | $\frac{0+1}{2+3} = 0.20$ | $\frac{1+1}{2+3} = 0.40$ | 1 |
| 2 `pepperoni` | $\frac{0+1}{1+3} = 0.25$ | $\frac{1+1}{1+3} = 0.50$ | $\frac{0+1}{1+3} = 0.25$ | 1 |

Every row still adds to 1, and $P(1 \mid 1)$ went from $0$ to $0.20$. The order `pizza pizza` now costs $-\ln 0.20 = 1.609$ instead of infinity. The impossible became merely unlikely, and normalization survived.

### <font color="#79c0ff">No longer the Markov chain you built</font>

Your Markov chain kept raw counts and added nothing to them. That was enough for its job: a chain that only writes text never needs a move it did not count. A model that is graded does, because held-out text will contain moves the table never saw. Adding $\alpha$ to every cell of every row is the point where the two models part ways:

| | Your Markov chain (raw counts) | This chapter's bigram model ($\alpha = 1$) |
| --- | --- | --- |
| Forecast after `pizza` | 0.50, 0, 0.50 | 0.40, 0.20, 0.40 |
| `pizza` then `pizza` in held-out text | Probability 0, so the loss is infinite | Probability 0.20, which costs 1.609 |
| What it can write | Only moves it counted | Any move, including ones it never counted |

- **It is still a Markov model.** The forecast still depends on the current token alone. The numbers in the table changed, not what the model remembers.
- **The counted moves paid for it.** `pineapple` after `pizza` fell from 0.50 to 0.40 so that `pizza` after `pizza` could have 0.20. Smoothing moves probability from one cell to another and never creates any.
- **A row with few counts changes the most.** The `pizza` row holds 2 real counts and 3 pretend ones, so more than half of it is pretend. A row with thousands of real counts barely moves.

### <font color="#79c0ff">The three models, graded</font>

Now there is something to measure and a stick to measure it with. Grade the line from Step A, `pizza pineapple pizza pepperoni pizza`, with all three rungs of the ladder (the unigram's smoothed forecast is $\frac{2+1}{5+3} = 0.375$ for `pineapple` and for `pizza`, and $\frac{1+1}{5+3} = 0.25$ for `pepperoni`):

| # | Model | Probability it gave each of the four real next tokens | Total NLL | Average loss | Perplexity |
| ---: | --- | --- | ---: | ---: | ---: |
| 1 | Uniform | 0.333, 0.333, 0.333, 0.333 | 4.394 | 1.099 | 3.00 |
| 2 | Unigram, $\alpha = 1$ | 0.375, 0.375, 0.250, 0.375 | 4.329 | 1.082 | 2.95 |
| 3 | Bigram, $\alpha = 1$ | 0.40, 0.50, 0.40, 0.50 | 3.219 | 0.805 | 2.24 |

- **The ladder holds.** Each rung has a lower loss than the one before it, and the two subtractions can now be read off: frequencies were worth $0.017$, and one token of memory was worth $0.277$.
- **The uniform model is the anchor.** Its average loss is exactly $\ln 3 = 1.099$ and its perplexity is exactly $3$, the vocabulary size.
- **Smoothing has a price.** With raw fractions the bigram's average loss on this line was $0.347$, and now it is $0.805$. The probability handed to moves like `pizza pizza` was taken from the moves the model had seen. What it bought is a model that no line of text can send to infinity.

### <font color="#79c0ff">Laplace versus additive smoothing</font>

You will hear these terms used interchangeably, but there is a distinction worth knowing:

- **Laplace smoothing** is the original technique, invented by Pierre-Simon Laplace in the 18th century. It specifically means $\alpha = 1$: you simply add one to every count. It is often called *add-one smoothing*.
- **Additive smoothing** (sometimes *Lidstone smoothing*) is the modern generalization, where $\alpha$ can be any number greater than zero.

Your starter code implements the general form: `alpha` is a constructor parameter, not a constant.

### <font color="#79c0ff">Why is alpha a variable?</font>

Because in natural language processing, adding a full 1 to everything is usually far too aggressive.

Run the arithmetic: if your vocabulary has 50,000 tokens, add-one smoothing pours $50{,}000$ fake observations into the denominator. If your training document contains only 10,000 real tokens, the fake data completely overwhelms the real data: the denominator becomes $10{,}000 + 50{,}000 = 60{,}000$, and five sixths of it is fabricated. Every row flattens, and your carefully trained model becomes practically the uniform model, washing away the actual patterns it learned from real text.

Making $\alpha$ a variable (often a tiny fraction like $0.1$ or $0.01$) gives zero-count tokens *just enough* probability to survive the math, without drowning the evidence.

Two things to understand about $\alpha$, not just memorize:

- **Smoothing does not invent evidence: it hedges.** The model still prefers what it saw; it just refuses to bet *everything* on a finite sample.
- **$\alpha$ is a dial between data and ignorance.** As $\alpha \to 0$ the model trusts raw counts completely (and courts the zero catastrophe); as $\alpha$ grows every row flattens toward uniform. Choosing $\alpha$ is your first *hyperparameter* decision, made by comparing validation losses, never test losses.

**Worksheet:** to see if you understand smoothing, do [questions 2.16 to 2.19](WORKSHEET.md).

## <font color="#388bfd">Prediction, Not Memorization: The Experiment Boundary</font>

One question is left: which text is the grade measured on?

Every model on the ladder is a table of counts, and a table of counts can *memorize*. Grade it on the same text it counted and you find out how well it remembers that text, not how well it predicts. It is the difference between a quiz made of the exact questions from the study guide and a quiz of new questions on the same material. Only the second one shows whether anything was learned.

So before any counting, part of every document is set aside where the model cannot count it:

```text
document: [------------------------------------------]
          [        80% train        ][10% val][10% test]
```

| Part | What the model does with it | What you use it for |
| --- | --- | --- |
| **Training set** (the first 80%) | Counts it | Building the tables |
| **Validation set** (the next 10%) | Never counts it. It is graded on it as often as you like | Choosing settings: try several values of $\alpha$ and keep the one with the lowest validation loss |
| **Test set** (the last 10%) | Never counts it. It is graded on it once, at the very end | The final report. Nothing may be changed after reading it |

Validation and test together are the **held-out text**. The walls between the three parts are the **experiment boundary**, and the rest of this section is about keeping anything from crossing it.

### <font color="#79c0ff">Why one cut and not a shuffle</font>

The provided `splitDocuments` cuts each document into **contiguous** parts: each part is one unbroken stretch, in the original order. The other way would be to chop the document into small pieces and deal them into the three piles at random, like cards.

Dealing fails because text repeats itself nearby. A recipe says "stir the sauce" on one line and "stir the sauce again" two lines later. Deal those two lines into different piles and the test pile now holds a near-copy of a line the model counted. The model gets that line right from memory, and the test score comes out better than the model deserves. One clean cut keeps neighbors on the same side, so only the few lines right at the cut have a twin across it.

### <font color="#79c0ff">Four rules for the boundary</font>

The required tests enforce every one of these:

1. **Only training data updates counts.** Validation and test data are scored, never counted.
2. **No pair straddles a cut.** The last training token and the first validation token were neighbors in the original document, but that pair is never counted and never graded. The split hands you three separate lists per document, and you only ever pair tokens inside one list.
3. **Validation chooses settings, and test only reports.** A setting is a number you pick by hand, such as $\alpha$. Try several, compare their validation losses, and keep the best. The test loss is read once, after every choice is frozen, and nothing is changed in response to it. If you adjusted $\alpha$ after seeing the test loss, the test text would have helped build the model, and it would stop being unseen.
4. **The tokenizer must not read held-out text either.** Chapter 1 chose its merges by counting pairs. If those pairs were counted over the whole file, the held-out text helped decide what a token is.

### <font color="#79c0ff">When the tokenizer reads the test</font>

Rule 4 is the easiest one to break without noticing, and it has a name. Any way that information from held-out text reaches the model before the model is graded on that text is called **data leakage**: the test was supposed to stay sealed, and something seeped out of it.

> **Warning:** Our own `Ch2_MarkovBaseline_Tester.java` learns its merges from the full files before splitting, which is data leakage.

It is a small, deliberate simplification for this week, and it is worth seeing exactly what it does. Take ten order tickets of 12 bytes each. The first eight are training, and the word `anchovies` appears only in the last two:

![Ten order tickets in a column, A pineapple through J anchovies. Tickets A to H are labeled training, ticket I validation and ticket J test. One bracket labeled Byte Pair Encoding counted pairs here runs down all ten tickets, including the two held-out ones, where the word anchovies is outlined in orange. On the right: 28 merge rules learned, 10 of them spelled only by the held-out tickets, and each held-out ticket drawn as 2 tokens, a letter and one orange token for the whole word anchovies. The result reads 1 prediction per ticket, 0.68 bits per byte.](assets/tokenizer-reads-the-test.svg)

Byte Pair Encoding counted `anchovies` twice, so it built a token for it, out of the very text the model is about to be graded on. Each held-out ticket shrinks to 2 tokens, which leaves 1 prediction to grade where there should be 11. The model's score on a word it has never counted comes out at $0.68$ bits per byte, as if it knew the word well.

When the course begins making **formal held-out comparisons**, the pipeline must change to the order that has no data leakage, and the pieces are already in place for it:

1. **Split first.** The provided `splitDocuments` already keeps each document's training, validation, and test regions contiguous: that separation must survive every later design change.
2. **Learn merge rules from the training text only**, then freeze them. This is exactly why your Chapter 1 tokenizer records an ordered `MergeRule` list instead of just mutating its documents.
3. **Encode validation and test text with the frozen rules:** the job of the `encode` stub waiting in your tokenizer. The held-out text gets *tokenized* by the learned vocabulary but never *shapes* it.

Run the same ten tickets in that order and `anchovies` stays nine separate bytes. The score is $7.42$ bits per byte, close to the 8 of plain storage, and that is the honest answer: the model has truly never seen the word.

[Split First, Then Merge](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/split-first-then-merge.html) ([source](demos/split-first-then-merge.html))

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Catch the Tokenizer Reading the Test</strong></summary>

*Concept: Run the same ten tickets through the tokenizer in two orders, and catch the order in which it reads the test.*

![The same ten order tickets. A cut is drawn first, and the bracket labeled Byte Pair Encoding counted pairs here now covers only tickets A to H. Tickets I and J sit inside a dashed frame marked sealed until grading. On the right: 18 merge rules learned, 0 from held-out text, the rules are frozen, and each held-out ticket is drawn as 12 tokens with anchovies left as nine separate letters. The result reads 11 predictions per ticket, 7.42 bits per byte.](assets/split-first-then-merge.svg)

## Task

1. Open [Split First, Then Merge](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/split-first-then-merge.html). Before you press anything, predict how many tokens the ticket `I anchovies` becomes when the merges are learned from all ten tickets, and how many when they are learned from the first eight.
2. With **Merge first, then split** selected, press **Play**. Record how many merge rules were learned, how many of them needed the held-out tickets, and the tokens that tickets I and J became.
3. Select **Split first, then merge** and press **Play**. Record the same three things.
4. Read the comparison table. Record the bits per byte for each run, and write one sentence on why the lower number is the wrong one.
5. Each guess costs about the same in both runs. Write one sentence saying what the data leakage changed instead.

*(Standalone file: [activities/01-catch-the-tokenizer-reading-the-test.md](activities/01-catch-the-tokenizer-reading-the-test.md))*

</details>

**Worksheet:** to see if you understand the experiment boundary, do [questions 2.20 to 2.22](WORKSHEET.md).

## <font color="#388bfd">What You Are Given</font>

The programming this week is reinforcement: familiar counting and lookup patterns, kept short so your effort goes to the measurement ideas above. The starter code is in [starter/](starter/): eight files. Three contain TODOs; the rest are complete infrastructure:

| File | Status | Role |
| --- | --- | --- |
| [LanguageModel.java](starter/LanguageModel.java) | Complete | The two-method interface every model implements: this contract survives to Chapter 11 |
| [UniformModel.java](starter/UniformModel.java) | Complete | A fully worked example of the interface: read it first |
| [UnigramModel.java](starter/UnigramModel.java) | **TODO 1–2** | Frequency counting and smoothed probability |
| [BigramModel.java](starter/BigramModel.java) | **TODO 3–4** | Transition counting and conditional probability |
| [MarkovRevisited.java](starter/MarkovRevisited.java) | **TODO 5–6** | Provided: splitting, generation loop, validators. You write: evaluation and sampling |
| [EvaluationResult.java](starter/EvaluationResult.java) | Complete | Turns accumulated loss into average loss, perplexity, bits per byte |
| [CorpusSplit.java](starter/CorpusSplit.java) | Complete | The train/validation/test record |
| [Ch2_MarkovBaseline_Tester.java](starter/Ch2_MarkovBaseline_Tester.java) | Complete | Runs your Chapter 1 tokenizer, then the first model check |

`Ch2_MarkovBaseline_Tester.java` needs your completed Chapter 1 `Tokenizer.java` in the same folder. The archive pipeline is now cumulative: **files → bytes → tokens → predictions**. Note how it sizes the models: it asks `t.vocabularySize()` rather than assuming 512, because `train(256)` only guarantees *up to* 256 merges. On a small corpus, merging stops early the moment no pair repeats.

Implement the TODOs in this order, testing after each one. The six methods fall into four stages, and it helps to know what each one reads and what it writes:

| TODO | Stage and method | Reads | Writes |
| ---: | --- | --- | --- |
| 1 | **Count.** `UnigramModel.train` counts how often each token appears, training data only. | the training tokens | `counts`, `totalCount` |
| 2 | **Forecast.** `UnigramModel.probability` turns one count into a smoothed probability. | `counts`, `totalCount`, `alpha` | nothing |
| 3 | **Count.** `BigramModel.train` counts each `current -> next` transition, never across a document boundary. | the training tokens, two at a time | `counts`, `rowTotals` |
| 4 | **Forecast.** `BigramModel.probability` turns one cell of one row into a smoothed probability. | one row of `counts`, `rowTotals`, `alpha` | nothing |
| 5 | **Grade.** `MarkovRevisited.evaluate` is the heart of the chapter: it adds up $-\ln P(\text{target} \mid \text{context})$ over positions $1$ through $n-1$ of each document. | the tokens being graded, and any model's `probability` | nothing in the model: it returns the total and the number of predictions |
| 6 | **Speak.** `MarkovRevisited.sampleNext` draws one token from a model's forecast. | one forecast and one random number | nothing in the model: it returns one token |

Two things in that table are easy to miss. Grading changes no count: `evaluate` only reads. And because `evaluate` starts at position $1$, all three models are scored on identical targets (uniform and unigram simply ignore the context argument).

The animation below runs all six methods on the pizza line, one beat at a time, with the same numbers as the worked examples above.

[Count, Forecast, Grade, Speak](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/count-forecast-grade-speak.html) ([source](demos/count-forecast-grade-speak.html))

### <font color="#79c0ff">Activity 2</font>
<details>
<summary><strong>Walk the Six Steps</strong></summary>

*Concept: Follow one order line through the six methods you write, and predict each number before the page shows it.*

![Six numbered boxes joined by arrows, in four colors for four stages. Count: box 1 turns the training line pineapple pizza pepperoni pizza pineapple into counts 2, 2, 1 with a total of 5, and box 3 turns the same line into a three by three grid of transition counts with row totals 1, 2, 1. The pizza row of that grid is purple, and a purple arrow carries it into box 4. Forecast: box 2 turns the counts into 0.375, 0.375, 0.25, and box 4 says the current token is pizza, takes the purple pizza row, and smooths it into the forecast 0.40, 0.20, 0.40 for the next token. Grade: box 5 shows a second, held-out line that steps 1 and 3 never read, pizza pineapple pizza pepperoni pizza, with the probability the bigram gave each token after the first written under it (0.40, 0.50, 0.40, 0.50), and reports average loss 1.099 for uniform, 1.082 for unigram and 0.805 for bigram. Speak: box 6 starts from the current token pizza, lays its forecast on a line from 0 to 1, draws the random number 0.73, and writes pepperoni.](assets/six-steps-one-line.svg)

## Task

1. Open [Count, Forecast, Grade, Speak](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/count-forecast-grade-speak.html). Press **Next** until Step 1 has read all five tokens. Write down the three counts and the total.
2. Before Step 2 runs, work out the unigram probability of `pepperoni` by hand with alpha 1. Press **Next** and check it.
3. Step through Steps 3 and 4. Record the forecast row for `pizza` and confirm it adds to 1.
4. Before Step 5 runs, predict which of the three models will have the lowest average loss. Step through it and record all three.
5. Set **Held-out line** to **B**, the line where `pizza` follows `pizza`, then set **Smoothing (alpha)** to **0 (raw counts)**. Record what happens to the bigram's loss and explain it in one sentence.
6. Set **Smoothing (alpha)** back to **1** and step through Step 6. Press **Reset**, then **Play**, and write down why the same six tokens came out.

*(Standalone file: [activities/02-walk-the-six-steps.md](activities/02-walk-the-six-steps.md))*

</details>

The dense `long[V][V]` table in `BigramModel` is a deliberate choice: each row is *visible* as a distribution, which makes the concept and the tests easy. With byte tokens the whole table is about half a megabyte. It does not stay cheap: see the optional extensions.

## <font color="#388bfd">Generation: Making the Model Speak</font>

Scoring is how models are judged; generation is how their limits become visible. The provided `generate` loop does exactly this, using your `sampleNext`:

1. Take the final token of the output so far: that token is the model's *entire state*.
2. Read the model's probability for every possible next token, one categorical distribution.
3. Draw one random number $r$ in $[0, 1)$.
4. Walk the distribution, accumulating probability, until the running total exceeds $r$; that token wins.
5. Append it and repeat.

Picture the cumulative walk for the smoothed `pizza` row $[0.40, 0.20, 0.40]$: the interval $[0, 0.40)$ belongs to token 0, $[0.40, 0.60)$ to token 1, and $[0.60, 1)$ to token 2. A draw of $r = 0.73$ passes the first two running totals ($0.40$, then $0.60$) and lands in token 2's territory: `pepperoni`. Over many draws, each token wins in exact proportion to its probability: that is all "sampling from a distribution" means.

One thing here differs from the Markov chain you built. Smoothing left no zero in any row, so this model can write a move it never counted: after `pizza` it writes `pizza` one time in five. On real text the effect is strongest after rare tokens. A token seen only twice in training, with $V = 256$ and $\alpha = 1$, has 2 real counts against 256 pretend ones, so nearly every draw after it is a move the table never counted. Look for this when you read your own output.

Use a **fixed seed** while debugging so every run reproduces the same text. Before you run the three models, write down your prediction: what should uniform output look like? Unigram? Bigram? (Expect: structureless noise; common characters with no local syntax; convincing local texture that loses the thread beyond one step.)

Generated output is a list of token identifiers. If you ran with raw bytes ($V = 256$, zero merges), each token *is* a byte: collect them into a `byte[]` and build a `String` to read your model's prose. If you trained BPE merges, token identifiers above 255 have no direct byte meaning: reading that output requires the decode stretch goal from Chapter 1.

> **Note:** Make your first run with raw bytes, so you can read what the model writes.

**Worksheet:** to see if you understand what each method reads and how the model writes a token, do [questions 2.23 and 2.24](WORKSHEET.md).

## <font color="#388bfd">Evidence Checkpoint</font>

Fill in this table from your own runs, and record $\alpha$, $V$, the tokenizer used, and the random seed beside it so the experiment can be reproduced:

| Model | Training loss | Validation loss | Test loss |
| --- | ---: | ---: | ---: |
| Uniform | | | |
| Unigram | | | |
| Bigram | | | |

Three things the numbers must show before you trust anything else:

- Uniform loss equals $\ln V$ to several decimal places, on all three splits, and its perplexity equals $V$ exactly.
- Every row of your bigram table sums to approximately 1.
- The ladder holds: bigram beats unigram beats uniform on validation data.

## <font color="#388bfd">Failure Analysis</font>

Find **two** generated bigram passages that expose the one-token memory limit. For each, identify the exact token where the output goes wrong, then explain at the level of *state*:

1. Write the current token: the only thing the model actually knew.
2. Describe the continuation it sampled.
3. Name the earlier information that would have prevented the failure, and that sat outside the one-token state.
4. Explain why the corpus statistics still made the sampled continuation *locally* plausible.

Good hunting grounds: punctuation that opens and never coherently closes; a continuation that is plausible byte-by-byte but drifts into a different topic mid-word; a token that appeared in several incompatible contexts in training, forcing the model to average them together.

## <font color="#388bfd">How Far Back Should It Read?</font>

If one token of memory is too little, the obvious fix is more: count what followed the last two tokens, or the last five. Two order tickets show why that is tempting.

```text
A pineapple B olive ? A        the next token should be: pineapple
A olive B pineapple ? A        the next token should be: olive
```

Both tickets end in `? A`. A reader that looks back one token, or four, sees the same thing on both and must give the same forecast. Only a reader that looks back five tokens reaches the topping that came after the first `A`.

So build seven count tables, each reading one token further back than the last. Train them on 120 tickets and grade them on 60 tickets they never read:

| Tokens read back | Rows in the table | Training loss | Validation loss | Validation contexts never seen in training |
| ---: | ---: | ---: | ---: | ---: |
| 0 | 1 | 2.066 | 2.082 | 0% |
| 1 (your bigram) | 9 | 1.334 | **1.351** | 0% |
| 2 | 32 | 1.268 | 1.380 | 0% |
| 3 | 130 | 1.014 | 1.418 | 1% |
| 4 | 317 | 0.768 | 1.688 | 9% |
| 5 | 527 | 0.618 | 1.752 | 37% |
| 6 | 640 | 0.622 | 1.991 | 58% |

- **Training loss keeps falling.** A longer memory always fits the tickets it counted better.
- **Validation loss is best at one token back and worse with every token after that.** The five-back table has 527 rows filled from 120 tickets, so most rows were seen once, and more than a third of the new contexts were never seen at all.
- **More memory needs more evidence.** With 2,000 training tickets the five-back table becomes the best of the seven, at 0.862. The lowest loss any reader could reach on these tickets is 0.684.

Every counting model hits this wall. Each extra token of context multiplies the number of rows, and no archive is large enough to fill them. The rest of this course is one long answer: a model that uses information from far back **without** keeping a separate row for every history.

[The Context Ladder](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/context-ladder.html) ([source](demos/context-ladder.html))

### <font color="#79c0ff">Activity 3</font>
<details>
<summary><strong>Climb the Context Ladder</strong></summary>

*Concept: Give a count table a longer memory one token at a time, and find where it stops predicting and starts memorizing.*

![Two order tickets stacked, A pineapple B olive question mark A and A olive B pineapple question mark A, with different answers on the right. A short bracket labeled reads 1 back covers only the final A on both tickets and is marked same view, same guess. A long bracket labeled reads 5 back reaches the first topping on both tickets and is marked different view.](assets/how-far-back.svg)

## Task

1. Open [The Context Ladder](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/context-ladder.html). In Step 1, leave the slider at 1 and compare the two forecasts. Write down why they are identical.
2. Move the slider to 5. Record what changed for each ticket, and why the table still cannot answer one of them.
3. In Step 2, predict which rung will have the lowest validation loss with 120 training tickets. Then press **Play**.
4. Record the training loss and the validation loss at rungs 1 and 5, and the share of never-seen contexts at rung 5.
5. Set **Tickets read in training** to 2000. Record which rung is best now, and write one sentence on what changed.

*(Standalone file: [activities/03-climb-the-context-ladder.md](activities/03-climb-the-context-ladder.md))*

</details>

**Worksheet:** to see if you understand why a longer memory is not a free fix, do [questions 2.25 to 2.27](WORKSHEET.md).

## <font color="#388bfd">Worksheet Answers - Part 1</font>

Check your work after you have tried each question. Part 2 of the worksheet has no answers here: it is collected.

**What is actually new here**

1. **2.1:** a review of the Markov chain you built; the current token only.
2. **2.2:** four moves. `pineapple` then `pizza` once, `pizza` then `pepperoni` once, `pizza` then `pineapple` once, and `pepperoni` then `pizza` once. After `pizza`: `pepperoni` half the time and `pineapple` half the time.
3. **2.3:** giving a probability to every possible next token; a score measured on text it never counted; it gets a small probability, so it is unlikely instead of impossible.

**Grading a forecast: Steps A, B, and C**

1. **2.4:** no, it is a new line the tally never counted. Four predictions are graded. The first token is not graded, because it has nothing before it.
2. **2.5:** probabilities $\frac{1}{2}, 1, \frac{1}{2}, 1$, and $-\ln$ of each is `0.6931, 0, 0.6931, 0`. Likelihood $\frac{1}{4}$. Total NLL 1.386. Average loss $1.386 \div 4 = 0.347$.
3. **2.6:** Step A: one prediction can be right by luck, so a fair grade has to cover every prediction in the document at once. Step B: arithmetic underflow, where a product of thousands of fractions rounds to exactly 0.0 in a `double`. Step C: a loss is something to minimize, and the sum of logarithms is a negative number, so it is flipped into a positive penalty where lower is better. The average: a longer document always has a larger total, so the total is divided by the number of predictions.

**Why this loss, and how to read it**

1. **2.7:** a probability for every possible next token; labels, so their difference means nothing; the average loss. The second answer rules out mean squared error.
2. **2.8:** accuracy gives both models 0. NLL charges Model A 0.713 and Model B 4.605. NLL tells them apart.
3. **2.9:** $e^{0.347} = 1.41$; 512; 1.
4. **2.10:** 0, 1, 2, and 3 bits. The line costs 2 bits, and $1.386 \div 0.693 = 2$. That is $2 \div 32 = 0.0625$ bits per byte, where plain text costs 8. Bits per byte is the fair readout across tokenizers.

**The ladder of three models**

1. **2.11:** Uniform: no, no, no. Unigram: yes, no, no. Bigram: yes, yes, no.
2. **2.12:** Uniform $\frac{1}{3}, \frac{1}{3}, \frac{1}{3}$. Unigram $\frac{2}{5}, \frac{2}{5}, \frac{1}{5}$. Bigram $\frac{1}{2}, 0, \frac{1}{2}$. The first subtraction is the value of knowing how often each token appears. The second is the value of remembering one token of context.

**From counts to probabilities**

1. **2.13:** `[0, 1, 2, 1, 0]`, and $V = 3$. Each row must become a probability for every possible next token: a row of fractions that add up to 1.
2. **2.14:** row 0: `0, 1, 0`, total 1. Row 1: `1, 0, 1`, total 2. Row 2: `0, 1, 0`, total 1. The line ends on `pineapple`, and a last token starts no transition.
3. **2.15:** 0.5, 0, and 0.5, which add up to 1. $P(0 \mid 1)$ is the probability that token 0, `pineapple`, comes next given that the current token is 1, `pizza`.

**Why smoothing exists**

1. **2.16:** infinity, and that one term makes the whole evaluation infinite. The value of $\alpha$ is chosen by the person running the experiment.
2. **2.17:** rows 0 and 2: $\frac{1}{4} = 0.25$, $\frac{2}{4} = 0.50$, $\frac{1}{4} = 0.25$. Row 1: $\frac{2}{5} = 0.40$, $\frac{1}{5} = 0.20$, $\frac{2}{5} = 0.40$. Every row sum is 1. $P(1 \mid 1)$ went from 0 to 0.20, which costs $-\ln 0.20 = 1.609$, and `pineapple` after `pizza` fell to 0.40. The denominator gains $\alpha V$ because $\alpha$ was added to each of the $V$ cells in the row, so the row still adds up to 1. Smoothing moved probability away from the counted moves. It never creates any.
3. **2.18:** Uniform: `0.333` four times, total 4.394, average 1.099, perplexity 3.00. Unigram: `0.375, 0.375, 0.250, 0.375`, total 4.329, average 1.082, perplexity 2.95. Bigram: `0.40, 0.50, 0.40, 0.50`, total 3.219, average 0.805, perplexity 2.24. Frequencies were worth $1.099 - 1.082 = 0.017$. One token of memory was worth $1.082 - 0.805 = 0.277$. The bigram's loss is now 0.805, and the extra loss bought a model that no line of text can send to infinity.
4. **2.19:** $10{,}000 + 50{,}000 = 60{,}000$, and five sixths of it is pretend. Every row flattens toward the uniform model. Laplace smoothing, also called add-one smoothing.

**The experiment boundary**

1. **2.20:** training: yes, it builds the tables. Validation: no, it is for choosing settings such as $\alpha$. Test: no, it is for the final report. Keep the $\alpha$ with the lowest validation loss. The test loss is the one read once.
2. **2.21:** text repeats itself nearby: "stir the sauce" on one line and "stir the sauce again" two lines later. Dealt into different piles, the test pile holds a near-copy of a line the model counted, and the model gets it right from memory. One clean cut keeps neighbors on the same side. The pair that straddles the cut is not counted and not graded.
3. **2.22:** all ten tickets: 2 tokens, 1 prediction, 0.68 bits per byte. Split first: 12 tokens, 11 predictions, 7.42 bits per byte. The split-first score is the honest one: the model has never seen `anchovies`, so its score should sit close to the 8 of plain storage. The other order is data leakage.

**The six methods, and making the model speak**

1. **2.23:** Count: yes. Forecast: no. Grade: no. Speak: no. Starting at position 1 means all three models are scored on identical targets.
2. **2.24:** `pineapple` owns 0 up to 0.40, `pizza` owns 0.40 up to 0.60, and `pepperoni` owns 0.60 up to 1. $r = 0.73$ picks `pepperoni`, $r = 0.10$ picks `pineapple`, and $r = 0.45$ picks `pizza`. The model writes `pizza` after `pizza` one time in five, and a chain that keeps raw counts never could. A fixed seed makes every run write the same text.

**How far back should it read?**

1. **2.25:** how many tokens back the table reads. The validation loss.
2. **2.26:** it sees `A` on both tickets, so it must give the same forecast for both. A reader has to look back five tokens to reach the topping after the first `A`.
3. **2.27:** one back: 9 rows, 1.334, 1.351, 0%. Five back: 527 rows, 0.618, 1.752, 37%. The training loss went down and the validation loss went up. The 527 rows were filled from only 120 tickets, so most rows were seen once and more than a third of the new contexts were never seen: the table remembers its tickets instead of predicting new ones. With 2,000 tickets the five-back table is the best, at 0.862, so more memory needs more evidence.

## <font color="#388bfd">Misconception Checkpoint</font>

> **Misconception:** A frequent continuation is not necessarily a true continuation.

The model estimates patterns in its training corpus. It does not check scientific, historical, or semantic truth.

More traps worth defusing now:

| If you catch yourself thinking… | Remember |
| --- | --- |
| "A model that guessed the wrong word deserves zero credit." | Accuracy thinks so; NLL correctly distinguishes a near-miss from an arrogant miss. |
| "Bigram means it remembers two previous tokens." | A bigram is *current and next*; the state holds exactly one token. |
| "Smoothing invents evidence." | Smoothing reserves probability mass so unseen events are not called impossible. |
| "Low training loss proves the better model." | Only held-out validation and test behavior counts in this course. |
| "Perplexity can compare any two models." | Across different tokenizers, use bits per original byte. |
| "Validation data can help the counts a little." | Validation chooses settings like $\alpha$; the moment it updates counts, it has become training data. |

## <font color="#388bfd">Optional Extensions</font>

1. **Longer memory:** a model that reads two tokens back (a trigram model), or one that chooses how far back to read.
2. **Interpolation:** a weighted blend of the unigram forecast, the bigram forecast, and a forecast that reads two tokens back.
3. **Backoff:** use a shorter context whenever the longer one has inadequate evidence.
4. **Dense versus sparse memory:** the $256 \times 256$ `long` table costs about 0.5 MB, but a 30,000-token vocabulary would need roughly 7.2 GB. Rebuild the counts as a sparse `HashMap` and measure the difference.
5. **Fast categorical sampling:** precompute a cumulative or alias table instead of walking the row every draw.
6. **Corpus comparison:** train on local-history, science, and literary corpora and compare what each bigram model absorbs.
7. **Compression demonstration:** use your bits-per-byte number to predict how small your corpus could compress, then compare against an actual zip of the same file.

---

The Markov reader can imitate local texture, but it forgets almost everything. The next question is no longer whether counts help: they do. The question is how a model can carry forward useful information from farther back *without* enumerating every possible history. The answer begins with selective memory.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Build a bigram count table from a short list of tokens and turn one row into smoothed probabilities.
- [ ] Compute a model's average loss and perplexity on held-out text, and explain why accuracy cannot replace them.
- [ ] Explain why reading further back lowers training loss and can raise validation loss.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Build a model that reads two tokens back (a trigram model), measure its training and validation loss beside your bigram's, and explain the gap.

---

[Assignment](ASSIGNMENT.md)

← [Patterns Become Tokens](../Tokenizer/) | Next: [The Hand-Built Spotlight](../FixedAttention/)
