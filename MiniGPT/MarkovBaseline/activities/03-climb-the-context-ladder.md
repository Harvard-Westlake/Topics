# Activity - Climb the Context Ladder

*Concept: Give a count table a longer memory one token at a time, and find where it stops predicting and starts memorizing.*

![Two order tickets stacked, A pineapple B olive question mark A and A olive B pineapple question mark A, with different answers on the right. A short bracket labeled reads 1 back covers only the final A on both tickets and is marked same view, same guess. A long bracket labeled reads 5 back reaches the first topping on both tickets and is marked different view.](../assets/how-far-back.svg)

## Task

1. Open [The Context Ladder](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/context-ladder.html). In Step 1, leave the slider at 1 and compare the two forecasts. Write down why they are identical.
2. Move the slider to 5. Record what changed for each ticket, and why the table still cannot answer one of them.
3. In Step 2, predict which rung will have the lowest validation loss with 120 training tickets. Then press **Play**.
4. Record the training loss and the validation loss at rungs 1 and 5, and the share of never-seen contexts at rung 5.
5. Set **Tickets read in training** to 2000. Record which rung is best now, and write one sentence on what changed.
