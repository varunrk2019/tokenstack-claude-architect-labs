---
paths:
  - "src/main/java/com/tripdesk/tools/**"
  - "src/main/java/com/tripdesk/mcp/**"
---
# Tools that Claude calls

- A description says what it does, when to use it, when not to, and what it leaves out.
- Never return an empty list for a failure. Return a `ToolError` that names the next step.
- Leave out fields that the model doesn't need, personal details first.
