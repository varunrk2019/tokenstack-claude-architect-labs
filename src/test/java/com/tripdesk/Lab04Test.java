package com.tripdesk;

import static org.assertj.core.api.Assertions.assertThat;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Talks to our server the way any MCP client would, over HTTP. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class Lab04Test {

    @LocalServerPort
    int port;

    McpSyncClient client;

    @BeforeEach
    void connect() {
        client = McpClient.sync(HttpClientStreamableHttpTransport.builder("http://localhost:" + port).endpoint("/mcp").build()).build();
        client.initialize();
    }

    @AfterEach
    void close() {
        client.close();
    }

    @Test
    void offersBothToolsAndSaysTheyOnlyRead() {
        var tools = client.listTools().tools();
        assertThat(tools).extracting(McpSchema.Tool::name).containsExactlyInAnyOrder("search_trips", "get_booking");
        assertThat(tools).allSatisfy(t -> assertThat(t.annotations().readOnlyHint()).isTrue());
    }

    @Test
    void findsABooking() {
        var out = call("get_booking", Map.of("bookingId", "BK-1042"));
        assertThat(out.isError()).isNotEqualTo(true);
        assertThat(out.content().toString()).contains("CONFIRMED");
    }

    @Test
    void noMatchIsNotAnError() {
        var out = call("get_booking", Map.of("bookingId", "BK-9999"));
        assertThat(out.isError()).isNotEqualTo(true);
        assertThat(out.content().toString()).contains("\"found\":false");
    }

    @Test
    void aBadIdIsAnErrorThatSaysWhatToDo() {
        var out = call("get_booking", Map.of("bookingId", "1042"));
        assertThat(out.isError()).isTrue();
        assertThat(out.content().toString()).contains("It looks like BK-1042");
    }

    @Test
    void offersTheRefundRulesAsAResource() {
        assertThat(client.listResources().resources()).extracting(McpSchema.Resource::uri)
            .containsExactly("tripdesk://policies/refunds");
    }

    private McpSchema.CallToolResult call(String tool, Map<String, Object> args) {
        return client.callTool(McpSchema.CallToolRequest.builder(tool).arguments(args).build());
    }
}
