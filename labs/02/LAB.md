# Lab 2: fix the loop

**You need:** Java 21. No API key. **Cost:** nothing offline.

1. `./start 2` puts the starting code in place.
2. `./lab 2`. It stops after one turn with "Let me check that for you."
3. Open `src/main/java/com/tripdesk/agent/AgentLoop.java`. Replace the text check: return on `END_TURN`; on anything other than `TOOL_USE`, return the stop reason's name.
4. `./lab 2` again. It should stop after two turns, because of `end_turn`.
5. `./lab 2 --stuck`. It should stop after six turns, because of `turn_limit`, with no answer.
6. `./check 2`. Four checks. Before the fix, two fail.

`./finish 2` puts the finished code back. `./lab 2 --live` uses the real model and your API credit.
