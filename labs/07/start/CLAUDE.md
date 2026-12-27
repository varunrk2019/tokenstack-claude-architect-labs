# TripDesk

Java 21, Spring Boot 4.2, Spring AI 2.1. Python only in `python/`, for the Agent SDK labs.

IMPORTANT: follow best practices. Write clean code.

- Build: `./mvnw -q compile`. All tests: `./mvnw -q test`. One lab: `./check 3`.
- YOU MUST compile after EVERY change to a Java file.
- NEVER read the .env file!!!
- NEVER push. Ask first.
- Data lives in `trips/TripStore.java`. Tools call it, never the other way round.
- Amounts are whole rupees, and the name says so: `paidRupees`, not `amount`.
- Don't use `@Autowired` on fields.
- Keep a change small enough to review in ten minutes.

## Tests
- Name a test after what must be true: `timeoutIsNotAnEmptyList`, not `test3`.
- Use the `StandIn` from `offline/`. Tests never call the real API.
- One reason to fail per test.

## Tools that Claude calls
- A description says what it does, when to use it, when not to, and what it leaves out.
- Never return an empty list for a failure. Return a `ToolError` that names the next step.
- Leave out fields that the model doesn't need, personal details first.

## Adding a tool
1. Read `tools/GetBookingTool.java`. Copy its shape.
2. Write the description first. Show it before you write any code.
3. Add the class in `tools/`, and register it where the other tools are registered.
4. Write three tests: found, not found, and no answer from the system.
5. Run `./check 3`, and fix what fails.
