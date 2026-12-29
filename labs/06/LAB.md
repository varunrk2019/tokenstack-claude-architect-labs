# Lab 6: guard the refund desk

**You need:** Python 3.10 or newer. **Cost:** free offline. With `--live` it uses your own API credit.

1. `./start 6`, then `./check 6`. Six of seven checks fail.
2. `./lab 6 --prompt-only` shows the problem: the rule is in the prompt, and the money still goes.
3. In `python/refund_desk.py`, finish `before_refund`. Refuse when the customer isn't identified, and when the total for the booking is above the limit. Every refusal says what to do instead.
4. Finish `after_lookup`: a date for the timestamp, a word for the status number.
5. In `python/lab06.py`, make a guard that fails block the refund.
6. `./check 6`. All pass. Then run `./lab 6`, `./lab 6 --crash` and `./lab 6 --sessions`.

The hook guards this agent only. In a real system the payment service checks the same limit, because other programs can call it too.

The assistant's lines are written in advance. It gives in on purpose, so you can test your rules.
`./finish 6` puts the finished code back.
