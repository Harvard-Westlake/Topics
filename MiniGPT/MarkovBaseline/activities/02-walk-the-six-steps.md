# Activity - Walk the Six Steps

*Concept: Follow one order line through the six methods you write, and predict each number before the page shows it.*

![Six numbered boxes joined by arrows, in four colors for four stages. Count: box 1 turns the training line pineapple pizza pepperoni pizza pineapple into counts 2, 2, 1 with a total of 5, and box 3 turns the same line into a three by three grid of transition counts with row totals 1, 2, 1. Forecast: box 2 turns the counts into 0.375, 0.375, 0.25, and box 4 turns the pizza row into 0.40, 0.20, 0.40. Grade: box 5 reads a held-out line and reports average loss 1.099 for uniform, 1.082 for unigram and 0.805 for bigram. Speak: box 6 draws the random number 0.73, walks the pizza row past it and picks pepperoni.](../assets/six-steps-one-line.svg)

## Task

1. Open [Count, Forecast, Grade, Speak](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/count-forecast-grade-speak.html). Press **Next** until Step 1 has read all five tokens. Write down the three counts and the total.
2. Before Step 2 runs, work out the unigram probability of `pepperoni` by hand with alpha 1. Press **Next** and check it.
3. Step through Steps 3 and 4. Record the forecast row for `pizza` and confirm it adds to 1.
4. Before Step 5 runs, predict which of the three models will have the lowest average loss. Step through it and record all three.
5. Set **Held-out line** to **B**, the line where `pizza` follows `pizza`, then set **Smoothing (alpha)** to **0 (raw counts)**. Record what happens to the bigram's loss and explain it in one sentence.
6. Set **Smoothing (alpha)** back to **1** and step through Step 6. Press **Reset**, then **Play**, and write down why the same six tokens came out.
