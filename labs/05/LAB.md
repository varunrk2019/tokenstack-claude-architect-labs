# Lab 5: one coordinator, three subagents

**You need:** Python 3.10 or newer. **Cost:** free offline. With `--live` it uses your own API credit.

1. `./start 5` puts the starting code in place. The first Python run downloads the Claude Agent SDK.
2. `./check 5`. Four checks fail.
3. In `python/lab05.py`, fix the three agents: a description that says what to pass, `FORMAT` added to the prompt, and one tool each.
4. In `python/desk_tools.py`, replace "Search unavailable." with a call to `failed(...)`.
5. `./check 5` again. All pass.
6. Compare the two runs: `./lab 5` and `./lab 5 --one-by-one`. Run each one twice, because the very first run also starts everything up.
7. `./lab 5 --vague` shows what an agent receives when the coordinator forgets the facts.

**Try next:** make PartnerB answer (add it to `TRIPS`). Which line of the report is now wrong, and why does the offline run still print it?

`./finish 5` puts the finished code back.
