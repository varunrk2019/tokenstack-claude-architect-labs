# Lab 3: words and errors

**You need:** Java 21. **Cost:** part 1 is free. Part 2 calls the real model 20 times, about 8 US cents by our estimate.

**Part 1**
1. `./start 3` puts the starting code in place.
2. `./lab 3`. Find the outage that looks like an empty list.
3. In `src/main/java/com/tripdesk/tools/GetBookingTool.java`: write a description that says what, when, when not and what's left out; check the ID format first; return `{"found":false,...}` when there's no match; return a TRANSIENT error, after three tries, when the system doesn't answer. `ToolError` has a helper for each kind.
4. `./lab 3` again, then `./check 3`. Seven checks. Before the fix, five fail.

**Part 2, optional**
5. `export ANTHROPIC_API_KEY=your-key`, then `./lab 3 --live`. Write down both scores.

`./finish 3` puts the finished code back.
