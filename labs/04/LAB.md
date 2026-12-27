# Lab 4: your own MCP server

**You need:** Java 21. For steps 6 and 7, Claude Code with a paid Claude plan or an API key. **Cost:** steps 1 to 5 are free.

1. `./start 4` puts the starting code in place: plain methods, and no protocol line.
2. In `mcp/TripTools.java`, add `@McpTool` (name, description, `readOnlyHint = true`) to both methods and `@McpToolParam` to their inputs. In `mcp/PolicyResources.java`, add `@McpResource`.
3. `./check 4`. Five failures, all `404` at `/mcp`.
4. In `src/main/resources/application.properties`, add `spring.ai.mcp.server.protocol=STREAMABLE`.
5. `./check 4` again. Five passes.
6. `./mvnw spring-boot:run`. In a second terminal, in the same folder: `claude mcp add --transport http --scope project tripdesk http://localhost:8080/mcp`, then `claude mcp list`.
7. Start `claude`, approve the server, and ask: "Is booking BK-1042 confirmed?"

**Homework:** stop sending the customer number to the model. Run `./check 4` again.

The server has no sign-in. Keep it on your own machine.
`./finish 4` puts the finished code back.
