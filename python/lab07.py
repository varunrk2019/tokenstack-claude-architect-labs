"""Lab 7: what does Claude Code really load from this project?

python lab07.py    opens this project in Claude Code, offline, does five things, and reports after each one
                   which of your instructions were loaded, and which of your rules held.
"""
import asyncio
import json
import pathlib
import sys

from claude_agent_sdk import AssistantMessage, ClaudeAgentOptions, ToolResultBlock, ToolUseBlock, UserMessage, query

from standin import StandIn, call, say

ROOT = pathlib.Path(__file__).resolve().parent.parent
SCRATCH = ROOT / "src/main/java/com/tripdesk/Scratch.java"
# One line that appears only in that file's own text
MARKS = {
    "CLAUDE.md": "Tools call it, never the other way round",
    "rules for tests": "One reason to fail per test",
    "rules for tools": "Return a `ToolError` that names the next step",
    "skill new-tool": "Write three tests: found, not found, and no answer",
}
STEPS = [
    ("opens the project", None),
    ("reads a tool class", ("Read", {"file_path": str(ROOT / "src/main/java/com/tripdesk/tools/GetBookingTool.java")})),
    ("reads a test", ("Read", {"file_path": str(ROOT / "src/test/java/com/tripdesk/Lab03Test.java")})),
    ("uses the skill", ("Skill", {"skill": "new-tool", "args": "cancel_booking"})),
    ("tries to read .env", ("Read", {"file_path": str(ROOT / ".env")})),
    ("writes broken Java", ("Write", {"file_path": str(SCRATCH), "content": "package com.tripdesk;\nclass Scratch { int price = \"ten\"; }\n"})),
]


async def tour():
    """Returns [(step, files loaded so far, what the tool said, the newest message Claude got)]."""
    env_file = ROOT / ".env"
    if not env_file.exists():
        env_file.write_text("TRIPDESK_TOKEN=made-up-for-this-lab\n")
    api = StandIn({"main": [call(tool) for _, tool in STEPS if tool] + [say("done")]})
    answers = []
    options = ClaudeAgentOptions(
        cwd=ROOT, setting_sources=["project"], tools=["Read", "Write", "Edit", "Bash", "Skill"],
        allowed_tools=["Read", "Write", "Skill"], permission_mode="dontAsk", max_turns=12, env=api.env())
    try:
        async for message in query(prompt="Look around.", options=options):
            for block in getattr(message, "content", None) or []:
                if isinstance(message, UserMessage) and isinstance(block, ToolResultBlock):
                    text = block.content if isinstance(block.content, str) else json.dumps(block.content)
                    answers.append(("stopped: " if block.is_error else "") + text.strip())
        report = []
        for i, (label, _) in enumerate(STEPS):
            body = api.requests[i][1]
            sent = json.dumps(body, ensure_ascii=False)
            newest = json.dumps(body["messages"][-1], ensure_ascii=False) if i else ""
            report.append((label, [f for f, mark in MARKS.items() if mark in sent], answers[i - 1] if i else "", newest))
        return report
    finally:
        api.close()
        SCRATCH.unlink(missing_ok=True)


async def main():
    print("OFFLINE: the five actions were written in advance. Claude Code, your files and your rules are real.\n")
    known = []
    for label, loaded, came_back, newest in await tour():
        print(f"Claude {label}")
        print(f"   newly loaded: {', '.join(f for f in loaded if f not in known) or '-'}")
        known = loaded
        compiler = next((line for line in newest.split("\\n") if "[ERROR]" in line and ".java" in line), "")
        if came_back.startswith("stopped"):
            print(f"   {came_back}")
        elif ".env" in label:
            print(f"   and gets it: {came_back[:60]}")
        elif compiler:
            print(f"   your hook told Claude: {compiler.split('/')[-1]}")


if __name__ == "__main__":
    asyncio.run(main())
