# Activity - Three Starts

*Concept: Train the same network from three different sets of starting dials and find out why the starting numbers are random on purpose.*

![Three panels, one for each start. In the random panel four hidden neurons are drawn in four different colors and the loss line falls to the bottom. In the all the same panel the four neurons are the same color, labeled still one neuron, and the loss line stops partway down. In the all zero panel the four neurons are dark, labeled 3 of 49 dials blamed, and the loss line stays flat near the top.](../assets/three-starts.svg)

## Task

1. Open [Three Starts](https://harvard-westlake.github.io/Topics/MiniGPT/ScalarAutograd/demos/three-starts.html). Before you press anything, predict which of the three starts ends with the lowest loss and which one never moves.
2. Press **Play**. Record the final loss for each of the three starts.
3. In Step 2, compare the four hidden neurons inside each start. Record how many different neurons each start ended with, and how many of the 49 dials received blame on the last step.
4. Press **New random start** until you find a random start that stalls. Record its final loss next to the loss of a random start that did not stall.
5. Switch the history to **The order history** and press **Play**. Write one sentence on why the all-the-same start loses so little here and so much on the alternating kitchen.
