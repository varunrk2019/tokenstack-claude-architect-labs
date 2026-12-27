---
name: new-tool
description: Adds a new tool to TripDesk, with its description, errors and tests. Use when someone asks for a new tool or a new lookup that Claude can call.
argument-hint: "[tool_name] [what it should do]"
allowed-tools: Read Grep Bash(./check *)
---
# Add a tool

1. Read `tools/GetBookingTool.java`. Copy its shape.
2. Write the description first. Show it before you write any code.
3. Add the class in `tools/`, and register it where the other tools are registered.
4. Write three tests: found, not found, and no answer from the system.
5. Run `./check 3`, and fix what fails.
