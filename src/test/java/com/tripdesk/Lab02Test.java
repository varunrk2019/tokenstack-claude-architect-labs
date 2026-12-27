package com.tripdesk;

import static org.assertj.core.api.Assertions.assertThat;

import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.tripdesk.agent.AgentLoop;
import com.tripdesk.offline.StandIn;
import com.tripdesk.tools.GetBookingTool;
import com.tripdesk.tools.SearchTripsTool;
import com.tripdesk.trips.TripStore;
import java.util.List;
import org.junit.jupiter.api.Test;

class Lab02Test {

    private final TripStore store = new TripStore();

    private AgentLoop loop(StandIn standIn, int maxTurns) {
        return new AgentLoop(AnthropicOkHttpClient.builder().apiKey("offline").baseUrl(standIn.url()).build(),
            "claude-sonnet-5-6", List.of(new GetBookingTool(store), new SearchTripsTool(store)), maxTurns);
    }

    @Test
    void textBesideAToolCallDoesNotEndTheLoop() {
        try (StandIn s = new StandIn()
                .then("tool_use", """
                    {"type":"text","text":"Let me check."},
                    {"type":"tool_use","id":"toolu_1","name":"get_booking","input":{"booking_id":"BK-1042"}}""")
                .thenText("It's confirmed.")) {
            AgentLoop.Result r = loop(s, 5).run("s", "q");
            assertThat(r.text()).isEqualTo("It's confirmed.");
            assertThat(r.stoppedBecause()).isEqualTo("end_turn");
        }
    }

    @Test
    void everyToolCallGetsItsResultInOneMessage() {
        try (StandIn s = new StandIn()
                .thenTools("get_booking", "{\"booking_id\":\"BK-1042\"}", "search_trips", "{\"destination\":\"Goa\"}")
                .thenText("done")) {
            loop(s, 5).run("s", "q");
            var second = s.requests().get(1).get("messages");
            assertThat(second).hasSize(3);                                  // question, Claude's calls, our results
            assertThat(second.get(2).get("role").asText()).isEqualTo("user");
            assertThat(second.get(2).get("content")).hasSize(2);
            assertThat(second.get(2).get("content").get(0).get("tool_use_id").asText()).isEqualTo("toolu_1_1");
        }
    }

    @Test
    void aCutOffReplyIsNotReportedAsFinished() {
        try (StandIn s = new StandIn().then("max_tokens", "{\"type\":\"text\",\"text\":\"Your boo\"}")) {
            assertThat(loop(s, 5).run("s", "q").stoppedBecause()).isEqualTo("max_tokens");
        }
    }

    @Test
    void theTurnLimitIsABackstopAndSaysSo() {
        try (StandIn s = new StandIn()) {
            for (int i = 0; i < 9; i++) s.thenTools("search_trips", "{\"destination\":\"Goa\"}");
            AgentLoop.Result r = loop(s, 3).run("s", "q");
            assertThat(r.stoppedBecause()).isEqualTo("turn_limit");
            assertThat(s.requests()).hasSize(3);
        }
    }
}
