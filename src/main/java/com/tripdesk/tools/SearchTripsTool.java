package com.tripdesk.tools;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;
import com.tripdesk.agent.AgentTool;
import com.tripdesk.agent.ToolOutcome;
import com.tripdesk.trips.TripStore;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Video 3. The neighbour of get_booking: its description says where its job ends. */
public class SearchTripsTool implements AgentTool {

    private final TripStore store;

    public SearchTripsTool(TripStore store) {
        this.store = store;
    }

    @Override
    public Tool definition() {
        return Tool.builder()
            .name("search_trips")
            .description("""
                Finds trips that TripDesk sells to one destination, with date, price and seats left.
                Use it when the customer wants something new to book.
                Do not use it for a booking they already have; use get_booking for that.
                Zero seats means sold out.""")
            .inputSchema(Tool.InputSchema.builder()
                .properties(Tool.InputSchema.Properties.builder()
                    .putAdditionalProperty("destination", JsonValue.from(Map.of(
                        "type", "string",
                        "description", "One city or region, for example Goa")))
                    .build())
                .required(List.of("destination"))
                .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                .build())
            .strict(true)
            .build();
    }

    @Override
    public ToolOutcome run(Map<String, Object> input) {
        String trips = store.search(String.valueOf(input.get("destination"))).stream()
            .map(t -> "{\"trip_id\":\"%s\",\"departs\":\"%s\",\"nights\":%d,\"price_rupees\":%d,\"seats_left\":%d}"
                .formatted(t.tripId(), t.departs(), t.nights(), t.priceRupees(), t.seatsLeft()))
            .collect(Collectors.joining(",", "[", "]"));
        return ToolOutcome.ok("{\"trips\":" + trips + "}");
    }
}
