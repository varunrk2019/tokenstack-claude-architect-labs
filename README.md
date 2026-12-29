# TripDesk: 11 labs for building with Claude

TripDesk is a made-up travel company. In these labs you build its assistant, step by step, on the topics in the public Claude Certified Architect – Foundations exam guide.

Unofficial. Not affiliated with or endorsed by Anthropic. All practice questions are our own.

## What you need

- Java 21 or newer. Labs 5 to 8 also need Python 3.10 or newer.
- Internet for the first download.
- No API key. Every lab runs offline, with replies we wrote in advance. The output says so.
- To use Claude itself, set `ANTHROPIC_API_KEY` and add `--live` where the lab offers it. You pay for what you use.

- On Windows, use WSL or Git Bash. The commands are small shell scripts.

If you open this folder in Claude Code, it will ask whether you trust it. The folder has two permission rules and one hook, a script that compiles the project after each edit. You can read them in `.claude/` first. They are part of lab 7.

## How it works

```
./start 2    puts the starting code in place, with something broken or missing
./lab 2      runs the lab
./check 2    tells you what still fails
./finish 2   puts the finished code in place
```

`./start` and `./finish` overwrite the files of that lab. Save your own work first. Labs 1 and 11 have no starting code.

| Lab | You build | Language |
|---|---|---|
| 1 | A first run: finished reply or cut-off reply | Java |
| 2 | The loop that knows when to stop | Java |
| 3 | Tool descriptions and errors Claude can use | Java |
| 4 | An MCP server for Claude Code | Java, Spring Boot |
| 5 | One coordinator, three helpers | Python |
| 6 | A refund desk with a real limit | Python |
| 7 | A Claude Code setup for a team | Claude Code |
| 8 | A pull request reviewer that can't fake a pass | Claude Code, Python |
| 9 | Invoices you can trust | Java |
| 10 | Facts that survive a long chat | Java |
| 11 | A quiz with 30 questions | Java |

The steps for each lab are in `labs/NN/LAB.md`.

## Before you use this for real

- **Lab 4, the MCP server:** it refuses other websites and other machines, but it has no sign-in. Add one before anyone else can reach it, or before it returns anything private.
- **Lab 8, the reviewer:** its rules and its gate come from `main`, so a pull request can't edit them for itself. But text in a change can try to sway the reviewer, so keep a person in the decision.

## What we checked

All checks pass offline on Linux with Java 21 and Python 3.13. The `--live` steps, and lab 8's workflow on GitHub, have not been run, so we show no results for them. People, bookings and prices in the labs are made up.

## License

MIT, see [LICENSE](LICENSE). You can reuse the code if you keep the copyright notice.

`mvnw` and `mvnw.cmd` come from Apache Maven Wrapper and stay under the Apache License 2.0.
