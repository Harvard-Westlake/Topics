<div align="center">

# The Learning Widget Project
*<font color="#8b949e">The widget is a small interactive web page built for one real person: it teaches them a hard idea or does a job they need done.</font>*

</div>

---

![The Learning Widget path, four steps always in this order: 1 Idea, verified by a user and approved by your teacher; 2 PLAN.md, in your own words and committed first; 3 Build, on a branch, one piece at a time; 4 Ship, live on Firebase with a pull request open. Underneath, the Git history the project must show: a PLAN.md commit first, then several small widget-code commits, then the pull request. The plan comes before the first line of code, which is the proof the thinking is yours.](assets/widget-phases.svg)

This is where everything in the unit comes together:

- **You pick the idea:** something to teach, or a job someone needs done.
- **You verify it:** a real person, not only you, says it would leave them better off.
- **You plan it yourself** before any AI touches it.
- **You build it like a manager,** with the AI doing the typing, and ship it on your own website.

## <font color="#388bfd">Table of Contents</font>

1. [Choosing an idea and verifying it with a real user](#a-verified-idea)
2. [Planning the widget before writing code](#plan-before-code)
3. [Building and shipping it](#building-and-shipping)
4. [What a strong widget looks like](#what-a-strong-widget-looks-like)

## <font color="#388bfd">A Verified Idea</font>

Every widget has a **user**: the one real person it is for. Your widget is one of two kinds, and either kind is your Learning Widget for the rest of the unit.

| Kind | What it does for its user | A proposal sounds like |
|---|---|---|
| **A teaching widget** | Teaches one hard idea better than it was taught to you. | *"I never really understood ______ until I saw it as ______."* |
| **A useful tool** | Does one job the user keeps doing the slow way. | *"Every week ______ has to ______ by hand. This does it in seconds."* |

Give it real time. Think back over the last year: which ideas were explained badly, or never shown in a way you could see? Which chores do you watch a friend, a team, or your family repeat?

An idea you like is still a guess. It is **verified** when someone other than you gives you evidence that it would leave them better off than what they have now:

| Evidence | What counts | What does not |
|---|---|---|
| **A real user** | One person you can name, other than you, who finds the idea hard or has the job to do. | "Students" or "everyone". |
| **Their words** | What they said when you asked, written down word for word. | Your guess at what they think. |
| **What exists** | The closest thing you found by searching, and what yours does differently. | "Nothing like this exists", with no search. |

- **Ask about today, not about your idea:** "What part of ______ never made sense to you?" or "How do you do ______ now, and what is annoying about it?"
- **A teaching widget needs a source:** name where you will check that what it teaches is true.
- **A no is useful:** an idea nobody needs just saved you two days of building it. Change the idea and ask again.

Your teacher checks the evidence and approves the idea before you plan.

> **Tip:** "Would you use this?" always gets a polite yes, so ask what they do today instead.

### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>Verify an Idea in Five Minutes</strong></summary>

*Concept: Ask a classmate about their day instead of pitching your idea, and let their exact words decide whether the idea is verified.*

![Two ways to check the same idea, a page that splits the team's snack order. On the left, pitching it: you ask "Would you use a snack order splitter?", the answer is "Sure, sounds cool", and the result is a polite yes that verifies nothing. On the right, asking about today: you ask "How do you split the snack order now?", the answer is "I redo the math in my notes every Friday and someone always gets missed", and the result is evidence: a real user, in their exact words. Below, the third piece is a search for what already exists, here a general bill splitter, and what yours does differently, which is remembering the team from week to week. A caption says a real user, their words, and what exists together mean verified, and a missing piece means change the idea and ask again.](assets/verify-an-idea.svg)

## Task

1. Write one idea as a single sentence: who it is for, and what it does for them.
2. Turn to a classmate. Do not tell them your idea.
3. Ask about today. For a teaching widget: "What part of ______ never made sense to you?" For a tool: "How do you do ______ now, and what is annoying about it?"
4. Write down their answer word for word.
5. Search for two minutes for something that already does this. Write its name and one thing yours would do differently.
6. Decide: verified, or change the idea. Tell your classmate which of their words decided it.

*(Standalone file: [activities/01-verify-an-idea-in-five-minutes.md](activities/01-verify-an-idea-in-five-minutes.md))*

</details>

## <font color="#388bfd">Plan Before Code</font>

Your plan is a `PLAN.md` file in your fork of the class project repository. Write it yourself and **commit it before any AI rewrites or formats it**. That first commit is the evidence that the thinking is yours.

A strong plan opens with the verified idea, then answers the rest:

| Question | Teaching widget example | Useful tool example |
|---|---|---|
| Who is it for, and what did they say? | My brother: "I never get why you flip the second fraction." | Maya, team captain: "I redo the snack math in my notes every Friday." |
| What does the user see first? | One question and a "Try it" button. | A box for each order, with the total already adding up. |
| What can the user do? | Drag a slider that cuts a bar into pieces, then answer a three-question check. | Type what each person ordered and see who owes what. |
| How do the parts connect? | Each section unlocks after the check before it is passed. | Every share updates the moment an order changes. |
| What does it remember? | Progress survives a reload. | The team and this week's orders survive a reload. |
| Why is it better than what the user has now? | It shows the idea moving instead of describing it. | One screen replaces the weekly math, and nobody gets missed. |

## <font color="#388bfd">Building and Shipping</font>

- **Branch first.** All widget code goes on a branch in your fork, never straight onto the default branch.
- **Use the manager's loop** from [Intro to AI Coding](../../WebProgramming/InterfacingWithAI/): Ask, Plan, then Agent one piece at a time in Codex CLI, and test each piece in the browser with the [console open](../../WebProgramming/DebuggingJavaScript/).
- **Make it remember.** Use what you learned about [persistence](../../WebProgramming/PersistenceAndIntermediateWeb/) and [Firestore](../../WebProgramming/DatabasesAndCollections/): what the user did should survive a reload.
- **Match the house style.** The look must match the styles at [learnhw.web.app/admin](https://learnhw.web.app/admin) exactly.
- **Ship it.** Deploy to your Firebase site, link to it from a button on your main page, and open a pull request.

## <font color="#388bfd">What a Strong Widget Looks Like</font>

The widget is not done when it deploys. It goes through [feedback](../../WebProgramming/Playtesting/), [iteration](../WidgetIteration/), a [peer review](../PeerReview/), and a presentation. Build toward that from day one:

- It does what the verified idea promised, for the user it named.
- Every flow works as described, with nothing that blocks the user.
- What it teaches or tells the user is correct.
- The console shows zero errors on load and during use.
- It is good at its own purpose, works on a phone, and is easy to navigate.
- It looks like it belongs on learnhw.

## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Say who your widget is for, and whether it teaches them an idea or does a job for them.
- [ ] Verify an idea with a real user's exact words and a search for what already exists.
- [ ] Describe the path from plan to pull request: `PLAN.md` first, then a branch, small tested pieces, and a deploy.

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] Write a plan detailed enough that a classmate could build your widget from it without asking you a question.

---

[Assignment](ASSIGNMENT.md)

← Back to [The Learning Widget](../) | Next: [Widget Iteration from Feedback](../WidgetIteration/)
