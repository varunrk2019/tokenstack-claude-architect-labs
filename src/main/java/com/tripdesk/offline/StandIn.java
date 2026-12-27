package com.tripdesk.offline;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * NOT Claude. A small local server that hands back replies we wrote in advance, in the shape the Claude API uses.
 * It lets you run every lab for free, and it lets the tests check our code without a network.
 */
public class StandIn implements AutoCloseable {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpServer server;
    private final Deque<String> replies = new ArrayDeque<>();
    private final List<JsonNode> requests = new ArrayList<>();
    private String batchResults = "";

    public StandIn() {
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        server.createContext("/v1/messages", this::message);
        server.createContext("/v1/messages/batches", this::batch);
        server.start();
    }

    public String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    /** What our code sent, in order. */
    public List<JsonNode> requests() {
        return requests;
    }

    public StandIn thenText(String text) {
        return then("end_turn", "{\"type\":\"text\",\"text\":" + quote(text) + "}");
    }

    /** One reply that asks for one or more tools. Each call is: name, then its input as JSON. */
    public StandIn thenTools(String... nameAndInput) {
        List<String> blocks = new ArrayList<>();
        for (int i = 0; i < nameAndInput.length; i += 2) {
            blocks.add("{\"type\":\"tool_use\",\"id\":\"toolu_%d_%d\",\"name\":\"%s\",\"input\":%s}"
                .formatted(replies.size() + 1, i / 2 + 1, nameAndInput[i], nameAndInput[i + 1]));
        }
        return then("tool_use", String.join(",", blocks));
    }

    public StandIn then(String stopReason, String contentBlocks) {
        replies.add("""
            {"id":"msg_standin_%d","type":"message","role":"assistant","model":"stand-in",
             "content":[%s],"stop_reason":"%s","stop_sequence":null,
             "usage":{"input_tokens":0,"output_tokens":0}}"""
            .formatted(replies.size() + 1, contentBlocks, stopReason));
        return this;
    }

    public StandIn batchResults(String jsonLines) {
        this.batchResults = jsonLines;
        return this;
    }

    private void message(HttpExchange x) throws IOException {
        requests.add(JSON.readTree(x.getRequestBody()));
        String reply = replies.poll();
        if (reply == null) {
            send(x, 500, "{\"type\":\"error\",\"error\":{\"type\":\"api_error\",\"message\":\"Stand-in has no reply left\"}}");
        } else {
            send(x, 200, reply);
        }
    }

    private void batch(HttpExchange x) throws IOException {
        if (x.getRequestURI().getPath().endsWith("/results")) {
            send(x, 200, batchResults);
            return;
        }
        boolean created = x.getRequestMethod().equals("POST");
        if (created) requests.add(JSON.readTree(x.getRequestBody()));
        send(x, 200, """
            {"id":"msgbatch_standin","type":"message_batch","processing_status":"%s",
             "request_counts":{"processing":0,"succeeded":0,"errored":0,"canceled":0,"expired":0},
             "created_at":"2026-12-26T00:00:00Z","expires_at":"2026-12-27T00:00:00Z","ended_at":null,
             "archived_at":null,"cancel_initiated_at":null,"results_url":"%s/v1/messages/batches/msgbatch_standin/results"}"""
            .formatted(created ? "in_progress" : "ended", url()));
    }

    private static void send(HttpExchange x, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("content-type", "application/json");
        x.sendResponseHeaders(status, bytes.length);
        x.getResponseBody().write(bytes);
        x.close();
    }

    public static String quote(String s) {
        try {
            return JSON.writeValueAsString(s);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
