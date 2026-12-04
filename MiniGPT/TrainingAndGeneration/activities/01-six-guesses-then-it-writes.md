# Activity - Six Guesses, Then It Writes

*Concept: See why a trained machine's loss stops above zero, then watch it write a ticket by reading its own picks.*

![A ticket of seven tokens in a row with an arrow from each of the first six tokens to the token after it. Under the arrows a bar shows the best possible loss at each position: tall bars of 1.792, 1.609 and 0.693 where the next token cannot be known, and no bar where it can. Below, a loop arrow labeled fed back in as context runs from the newest token of a half-written ticket back to its start.](../assets/shift-and-write.svg)

## Task

1. Open [The Machine Writes](https://harvard-westlake.github.io/Topics/MiniGPT/TrainingAndGeneration/demos/the-machine-writes.html). In Step 1, before reading the table, mark each of the six positions as "can know" or "cannot know".
2. Press **Another ticket** three times. Record which positions always have a loss near 0 and which never do.
3. Add up the three floors $\ln 6$, $\ln 5$, and $\ln 2$, divide by 6, and compare with the average loss the page reports.
4. In Step 2, set the temperature to 1 and press **Write one token** until the ticket is finished. Record whether the last token answers the question the machine asked itself.
5. Press **Write 200 tickets at this temperature** at temperatures 1, 2, and 3. Record how many are well formed and how many answer correctly at each.
