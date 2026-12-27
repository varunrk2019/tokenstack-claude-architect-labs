# Lab 8: a reviewer you can trust

**You need:** Python 3.10 or newer. **Cost:** free offline. With `--live` it uses your own API credit, capped at about 50 cents for each run.

1. `./start 8`, then `./check 8`. Five of seven checks fail.
2. `./lab 8 --limit`. The review never finished. What does the gate say?
3. In `ci/gate.py`, add the third answer: exit code 2, not reviewed. Count a repeated finding once.
4. Write `REVIEW.md`: what to report, what to skip, severity with examples.
5. In `ci/review.sh`, add `--append-system-prompt-file REVIEW.md`, `--tools`, `--allowedTools` and `--permission-mode dontAsk`.
6. `./check 8`. All pass. Then `./lab 8` and `./lab 8 --again`.

The change under review is in `ci/sample/`. It has two bugs. Find them yourself first.

**On GitHub, optional:** copy `ci/claude-review.yml` to `.github/workflows/` in a private repository of your own, and add your key as the secret `ANTHROPIC_API_KEY`. Each review uses your API credit. It sits in `ci/` here, so it never runs by itself in this project. We haven't run it on GitHub ourselves.

`./finish 8` puts the finished code back.
