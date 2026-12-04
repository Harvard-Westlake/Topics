# Activity - Dial or Switch

*Concept: Slide the asking card and compare a lookup that jumps with a lookup that shifts.*

![Two panels showing the same three cards: PINEAPPLE at position 0, PEPPERONI at position 1, and the asking card itself at position 2. On the left, labeled HashMap.get, one arrow reaches PINEAPPLE, marked 100 percent, and the other two cards are marked 0, with the caption a switch. On the right, labeled the spotlight, three arrows of different thickness reach all three cards with weights 0.384, 0.233 and 0.384, with the caption a dial.](../assets/hard-and-soft-lookup.svg)

## Task

1. Open [The Soft Lookup](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/soft-lookup.html). Press **The lesson's row** and confirm the spotlight's weights read 0.384, 0.233, 0.384.
2. Slide the asking card slowly from sweet to savory. Record where `HashMap.get` changes its answer, and what the spotlight's weights did at that same moment.
3. In Step 2, describe each of the two curves in one sentence. Write which one is the dial and which one is the switch.
4. Set the sharpness to 0, then to 8. Record the weights each time, and name the filling that sharpness 0 reproduces.
5. In Step 3, press **Swap positions 0 and 1**. Record what changed and what did not.
