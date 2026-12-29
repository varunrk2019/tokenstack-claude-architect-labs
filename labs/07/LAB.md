# Lab 7: sort the wall of text

**You need:** Java 21 and Python 3.10 or newer. **Cost:** free. The lab uses the Claude Code that comes with the Claude Agent SDK, offline, with prepared actions.

1. `./start 7` puts one long `CLAUDE.md` in place, and removes this project's `.claude` rules, skills, hooks and settings.
2. `./lab 7`. See what loads at the start, and what gets through.
3. Write `.claude/settings.json`: deny reading `.env` and `git push`, and run `.claude/hooks/compile.sh` after every Edit or Write.
4. Write the script. It exits with 2 when the build fails. Then `chmod +x .claude/hooks/compile.sh`.
5. Move the test rules to `.claude/rules/tests.md` and the tool rules to `.claude/rules/tools.md`, each with `paths`.
6. Move the recipe to `.claude/skills/new-tool/SKILL.md`.
7. `./check 7`. All pass.

The deny rule stops Claude's own file tools, and commands like `cat .env`. A script, or a search through the whole folder, can still read the file. To cover those too, turn on Claude Code's sandbox.

`./finish 7` puts the finished setup back.
