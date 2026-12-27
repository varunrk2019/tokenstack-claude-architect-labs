# TripDesk

Java 21, Spring Boot 4.2, Spring AI 2.1. Python only in `python/`, for the Agent SDK labs.

- Build: `./mvnw -q compile`. All tests: `./mvnw -q test`. One lab: `./check 3`.
- Data lives in `trips/TripStore.java`. Tools call it, never the other way round.
- Amounts are whole rupees, and the name says so: `paidRupees`, not `amount`.
- Use constructor injection, not `@Autowired` fields.
- Keep a change small enough to review in ten minutes. If it needs more, propose steps first.
