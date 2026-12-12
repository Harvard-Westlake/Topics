# Chapter 3 Java starter

Keep these five Java files together. Start with [FixedAttention.java](FixedAttention.java). Replace its six marked TODOs. Keep the provided methods and validation checks.

| File | What to look for |
| --- | --- |
| [FixedAttention.java](FixedAttention.java) | Your methods for making and using attention weights, plus the supplied forecast |
| [AttentionFixtures.java](AttentionFixtures.java) | Separate arrays for the tags and the messages |
| [ScoreRule.java](ScoreRule.java) | The method that scores one permitted pair |
| [Ch3_FixedAttention_Tester.java](Ch3_FixedAttention_Tester.java) | Checks and printed traces for both days |
| [Tester.java](Tester.java) | Short command for running those same checks |

Open your terminal in this folder. Compile after each change. Choose the test run you need.

```bash
javac *.java
java Tester day1
java Tester day2
java Tester
```

There are eight checks on Day 1 and ten on Day 2. The untouched files report 18 TODOs in the combined run. When a check passes, read its output and identify which numbers refer to sources and which refer to possible answers.

[Assignment](../ASSIGNMENT.md) | [Chapter overview](../README.md)
