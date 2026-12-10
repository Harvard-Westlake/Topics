# Activity - Catch the Tokenizer Reading the Test

*Concept: Run the same ten tickets through the tokenizer in two orders, and catch the order in which it reads the test.*

![The same ten order tickets. A cut is drawn first, and the bracket labeled Byte Pair Encoding counted pairs here now covers only tickets A to H. Tickets I and J sit inside a dashed frame marked sealed until grading. On the right: 18 merge rules learned, 0 from held-out text, the rules are frozen, and each held-out ticket is drawn as 12 tokens with anchovies left as nine separate letters. The result reads 11 predictions per ticket, 7.42 bits per byte.](../assets/split-first-then-merge.svg)

## Task

1. Open [Split First, Then Merge](https://harvard-westlake.github.io/Topics/MiniGPT/MarkovBaseline/demos/split-first-then-merge.html). Before you press anything, predict how many tokens the ticket `I anchovies` becomes when the merges are learned from all ten tickets, and how many when they are learned from the first eight.
2. With **Merge first, then split** selected, press **Play**. Record how many merge rules were learned, how many of them needed the held-out tickets, and the tokens that tickets I and J became.
3. Select **Split first, then merge** and press **Play**. Record the same three things.
4. Read the comparison table. Record the bits per byte for each run, and write one sentence on why the lower number is the wrong one.
5. Each guess costs about the same in both runs. Write one sentence saying what the data leakage changed instead.
