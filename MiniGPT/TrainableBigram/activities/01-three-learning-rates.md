# Activity - Three Learning Rates

*Concept: Train the same nearly empty table three times and watch what the size of each step does to the loss.*

![Three small charts of loss over the first 100 steps, each with the same dashed floor line at 0.3156. In the first, labeled 0.01 too small, the curve creeps down and ends far above the floor. In the second, labeled 0.5 about right, the curve drops quickly and levels off just above the floor. In the third, labeled 20 too large, the curve jumps up and down on every step and never settles.](../assets/three-learning-rates.svg)

## Task

1. Open [The Downhill Table](https://harvard-westlake.github.io/Topics/MiniGPT/TrainableBigram/demos/downhill-table.html). Before you press anything, compare the two tables and write down what every row of the learned table says.
2. Leave the learning rate at 0.5 and press **Play**. Record the final loss and compare it with the floor of 0.3156.
3. Press **Reset**, choose 0.01, and run it again. Then do the same with 20. Record the final loss each time and describe each curve in a few words.
4. In Step 2, slide pineapple's score up slowly from 0.1. Record the score at which right-or-wrong flips, and what the loss was doing the whole time.
5. Write one sentence explaining why the training loop can follow the loss but could not follow the count of right answers.
