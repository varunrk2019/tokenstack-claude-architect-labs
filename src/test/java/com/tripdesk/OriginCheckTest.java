package com.tripdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.env.Environment;

/** Lab 4, step 8. A web page open in your browser must not be able to use the server on your machine. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class OriginCheckTest {

    private static final String HELLO = """
        {"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18",\
        "capabilities":{},"clientInfo":{"name":"test","version":"1"}}}""";

    @LocalServerPort
    int port;

    @Test
    void anotherWebsiteIsRefused() throws IOException {
        assertThat(post(Map.of("Origin", "https://evil.example"))).isEqualTo(403);
    }

    @Test
    void aNameThatOnlyStartsLikeLocalhostIsRefused() throws IOException {
        assertThat(post(Map.of("Origin", "http://localhost.evil.example"))).isEqualTo(403);
        assertThat(post(Map.of("Origin", "http://localhost.evil.example:8080"))).isEqualTo(403);
    }

    @Test
    void aStrangeNameThatPointsToThisMachineIsRefused() throws IOException {   // DNS rebinding
        assertThat(post(Map.of("Host", "evil.example:" + port))).isEqualTo(421);
    }

    @Test
    void aLocalPageIsAccepted() throws IOException {
        assertThat(post(Map.of("Origin", "http://localhost:" + port))).isEqualTo(200);
        assertThat(post(Map.of("Origin", "http://127.0.0.1:" + port))).isEqualTo(200);
    }

    @Test
    void aProgramSendsNoOriginAndIsAccepted() throws IOException {   // Claude Code, for example
        assertThat(post(Map.of())).isEqualTo(200);
    }

    @Test
    void onlyThisMachineCanConnect(@Autowired Environment settings) {
        assertThat(settings.getProperty("server.address")).isEqualTo("127.0.0.1");
    }

    /** Java's own HTTP client doesn't let us set Host, so we write the request by hand. Returns the status. */
    private int post(Map<String, String> extra) throws IOException {
        var headers = new LinkedHashMap<>(Map.of(
            "Host", "localhost:" + port, "Content-Type", "application/json",
            "Accept", "application/json, text/event-stream", "Connection", "close",
            "Content-Length", "" + HELLO.length()));
        headers.putAll(extra);
        var request = new StringBuilder("POST /mcp HTTP/1.1\r\n");
        headers.forEach((name, value) -> request.append(name).append(": ").append(value).append("\r\n"));
        try (var socket = new Socket("127.0.0.1", port)) {
            socket.getOutputStream().write((request + "\r\n" + HELLO).getBytes(StandardCharsets.UTF_8));
            var answer = new String(socket.getInputStream().readNBytes(12), StandardCharsets.UTF_8);
            return Integer.parseInt(answer.substring(9, 12));
        }
    }
}
