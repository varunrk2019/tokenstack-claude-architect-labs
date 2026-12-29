# Lab 10: what does Claude still know after 40 messages?

**You need:** Java 21. **Cost:** free. No model is called: we look at what our code would send.

1. `./start 10`, then `./lab 10`, then `./check 10`. Seven of eight checks fail.
2. `SlidingWindow.java`: cut only after a finished answer, start at a typed question, and leave the old thinking out.
3. `Trim.java`: keep only the fields that are asked for.
4. `ReviewPlan.java`: accuracy for each type, trust for each type, the same sample size for each type.
5. `Findings.java`: keep every value with its source and date. Tell a conflict from a change.
6. `./check 10`. All pass.

`./finish 10` puts the finished code back.
