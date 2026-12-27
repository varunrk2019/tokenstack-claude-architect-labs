# Lab 1: first run

**Goal:** run the project, then see the difference between a finished reply and a cut-off one.

**You need:** Java 21 or newer. Internet once, for the first download. No API key.
**Cost:** nothing offline. The live step needs an API key with at least $5 of credit; each run costs about 2 cents or less (2,000 output tokens at most, $10 per million, Claude Sonnet 5.6, price read 26 Dec 2026).

1. In the project folder, run `./lab 1`. You should see `stop reason: end_turn`.
2. Run `./lab 1 --short`. You should see half a sentence and `stop reason: max_tokens`.
3. Open `Lab01.java`. Find `cutShort ? 10L : 2000L`. Change 10 to 100 and run step 2 again. Offline, the reply doesn't change, because the stand-in's replies are fixed.
4. Optional, live: `export ANTHROPIC_API_KEY=your-key`, then `./lab 1 --live` and `./lab 1 --short --live`.

**Real output, recorded 26 Dec 2026 on Java 21, offline mode:**

```text
OFFLINE: replies below were written in advance. This is not Claude.

reply:       Goa in February is warm and dry, and busy at weekends.
stop reason: end_turn
```

```text
OFFLINE: replies below were written in advance. This is not Claude.

reply:       Goa in February is warm and
stop reason: max_tokens
```

**Not run:** step 4. We had no API key. With `--short --live` you may see no text at all, because the model's thinking counts toward the limit.
