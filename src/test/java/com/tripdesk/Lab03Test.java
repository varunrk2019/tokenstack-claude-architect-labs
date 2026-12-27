package com.tripdesk;

import static org.assertj.core.api.Assertions.assertThat;

import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tripdesk.agent.ToolOutcome;
import com.tripdesk.offline.StandIn;
import com.tripdesk.tools.GetBookingTool;
import com.tripdesk.tools.RefundTool;
import com.tripdesk.tools.SearchTripsTool;
import com.tripdesk.tools.ToolChoiceEval;
import com.tripdesk.trips.TripStore;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class Lab03Test {

    private final TripStore store = new TripStore();
    private final GetBookingTool tool = new GetBookingTool(store);

    private static JsonNode json(ToolOutcome out) throws Exception {
        return new ObjectMapper().readTree(out.content());
    }

    @Test
    void noMatchIsAnAnswerNotAnError() throws Exception {
        ToolOutcome out = tool.run(Map.of("booking_id", "BK-9999"));
        assertThat(out.isError()).isFalse();
        assertThat(json(out).get("found").asBoolean()).isFalse();
    }

    @Test
    void aLongOutageIsATransientErrorThatSaysWhatWasTried() throws Exception {
        store.failNext(9);
        ToolOutcome out = tool.run(Map.of("booking_id", "BK-1042"));
        assertThat(out.isError()).isTrue();
        assertThat(json(out).get("errorCategory").asText()).isEqualTo("TRANSIENT");
        assertThat(json(out).get("isRetryable").asBoolean()).isTrue();
        assertThat(json(out).get("message").asText()).contains("3 times");
    }

    @Test
    void aShortOutageNeverReachesClaude() throws Exception {
        store.failNext(2);
        ToolOutcome out = tool.run(Map.of("booking_id", "BK-1042"));
        assertThat(out.isError()).isFalse();
        assertThat(json(out).get("status").asText()).isEqualTo("CONFIRMED");
    }

    @Test
    void aBadIdSaysHowToFixIt() throws Exception {
        JsonNode e = json(tool.run(Map.of("booking_id", "1042")));
        assertThat(e.get("errorCategory").asText()).isEqualTo("VALIDATION");
        assertThat(e.get("nextStep").asText()).contains("BK-1042");
    }

    @Test
    void aBusinessRuleIsNeverRetryable() throws Exception {
        JsonNode e = json(new RefundTool().run(Map.of("booking_id", "BK-1042", "amount_rupees", 18_500)));
        assertThat(e.get("errorCategory").asText()).isEqualTo("BUSINESS");
        assertThat(e.get("isRetryable").asBoolean()).isFalse();
    }

    @Test
    void eachDescriptionPointsToItsNeighbour() {
        assertThat(tool.definition().description().orElseThrow()).contains("search_trips");
        assertThat(new SearchTripsTool(store).definition().description().orElseThrow()).contains("get_booking");
    }

    @Test
    void theScorerCountsRightAndWrong() {
        try (StandIn s = new StandIn()) {
            for (int i = 0; i < 10; i++) s.thenTools("get_booking", "{\"booking_id\":\"BK-1042\"}");
            int score = ToolChoiceEval.score(
                AnthropicOkHttpClient.builder().apiKey("offline").baseUrl(s.url()).build(), "claude-sonnet-5-6",
                List.of(tool.definition()), Map.of("booking", "get_booking", "search", "search_trips"));
            assertThat(score).isEqualTo(5);   // the stand-in always says get_booking; half the cases need it
        }
    }
}
