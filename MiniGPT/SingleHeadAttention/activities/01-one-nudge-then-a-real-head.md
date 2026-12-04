# Activity - One Nudge, Then a Real Head

*Concept: Watch one wrong guess teach a spotlight where to look, with nobody telling it where.*

![A chain of four boxes. The loss on the right sends blame leftward through the forecast and the look to a single dial, with the three local sensitivities minus 0.5, 2 and 0.25 written on the arrows and their product, minus 0.25, on the dial. A second row shows the dial moving from 0 to 0.25 and the look at position 1 moving from 50 percent to 56.2 percent.](../assets/blame-reaches-the-look.svg)

## Task

1. Open [Learning Where to Look](https://harvard-westlake.github.io/Topics/MiniGPT/SingleHeadAttention/demos/learning-where-to-look.html). In Step 1, before you press anything, multiply the three sensitivities by hand and write down where the dial will be after one step.
2. Press **Take one step** once. Record the look at position 1 and the chance of `pineapple`. They should read 56.2% and 53.1%.
3. Set **The next token really was** to `pepperoni` and take one step. Write which way the dial moved and why.
4. In Step 2, press **Play**. Record the step where the never-seen pairings pass 90%, and the final share of the look on the right topping.
5. In Step 3, press each of the three probes. For **Write order B first**, write one sentence saying what the head learned instead of the rule.
