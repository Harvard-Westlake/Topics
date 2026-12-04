# Activity - Race the Two Engines

*Concept: Run one layer both ways and check that every number matches while only the time changes.*

![Two panels side by side. On the left, labeled glass box, a layer is drawn as 28 small separate boxes, one per receipt. On the right, labeled engine, the same layer is drawn as two solid strips, one array of values and one array of blame. An equals sign between the panels is labeled same scores, same blame, and a time bar under each panel is long on the left and short on the right.](../assets/receipts-become-arrays.svg)

## Task

1. Open [Glass Box and Engine](https://harvard-westlake.github.io/Topics/MiniGPT/DenseEngine/demos/glass-box-and-engine.html). Before you press anything, count on paper how many receipts the three-input, two-neuron layer needs.
2. Press **One operation** until both sides finish. Record the receipt total and the largest difference between the two versions.
3. The square layers of width 8 and 32 need 231 and 3,231 receipts. Predict the count for width 128, then press **128** and check.
4. Run the race at widths 8, 32, and 128. Record the "engine is faster by" number for each on your machine.
5. Write one sentence naming the column that changed between the two engines and the columns that did not.
