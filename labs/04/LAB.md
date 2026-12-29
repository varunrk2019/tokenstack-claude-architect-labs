# Lab 4: your own MCP server

**You need:** Java 21. For steps 6 and 7, Claude Code with a paid Claude plan or an API key. **Cost:** steps 1 to 5 are free.

1. `./start 4` puts the starting code in place: plain methods, and no protocol line.
2. In `mcp/TripTools.java`, add `@McpTool` (name, description, `readOnlyHint = true`) to both methods and `@McpToolParam` to their inputs. In `mcp/PolicyResources.java`, add `@McpResource`.
3. `./check 4`. Five failures, all `404` at `/mcp`.
4. In `src/main/resources/application.properties`, add `spring.ai.mcp.server.protocol=STREAMABLE`.
5. `./check 4` again. Five passes.
6. `./mvnw spring-boot:run`. In a second terminal, in the same folder: `claude mcp add --transport http --scope project tripdesk http://localhost:8080/mcp`, then `claude mcp list`.
7. Start `claude`, approve the server, and ask: "Is booking BK-1042 confirmed?"
8. Read `mcp/LocalOnly.java`. It is already in place. Then `./mvnw -q test -Dtest=OriginCheckTest && echo "All six pass."`

**Homework:** stop sending the customer number to the model. Run `./check 4` again.

**Why step 8 matters:** a server on your own machine isn't out of reach. Any web page open in your browser can send requests to `localhost`, and Spring AI doesn't check where they come from by default. `LocalOnly.java` refuses other websites, and `server.address=127.0.0.1` refuses other machines.

There is still no sign-in: any program on your machine can use the server. Before you use one for real, add a sign-in, for example with Spring Security.
`./finish 4` puts the finished code back.
