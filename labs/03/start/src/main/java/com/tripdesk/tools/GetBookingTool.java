package com.tripdesk.tools;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;
import com.tripdesk.agent.AgentTool;
import com.tripdesk.agent.ToolOutcome;
import com.tripdesk.trips.TripStore;
import com.tripdesk.trips.TripStore.NoAnswer;
import java.util.List;
import java.util.Map;

/** Video 3, starting point: a vague description, and errors nobody can act on. */
public class GetBookingTool implements AgentTool {

    private final TripStore store;

    public GetBookingTool(TripStore store) {
        this.store = store;
    }

    @Override
    public Tool definition() {
        return Tool.builder()
            .name("get_booking")
            .description("Gets booking data.")
            .inputSchema(Tool.InputSchema.builder()
                .properties(Tool.InputSchema.Properties.builder()
                    .putAdditionalProperty("booking_id", JsonValue.from(Map.of(
                        "type", "string",
                        "description", "BK- and four digits, for example BK-1042")))
                    .build())
                .required(List.of("booking_id"))
                .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                .build())
            .strict(true)
            .build();
    }

    @Override
    public ToolOutcome run(Map<String, Object> input) {
        String id = String.valueOf(input.get("booking_id"));
        // LAB 3: three different problems, and Claude can't tell them apart. Fix it.
        try {
            return store.booking(id)
                .map(b -> ToolOutcome.ok("""
                    {"found":true,"booking_id":"%s","trip_id":"%s","status":"%s","paid_rupees":%d}"""
                    .formatted(b.bookingId(), b.tripId(), b.status(), b.paidRupees())))
                .orElse(ToolOutcome.error("Operation failed"));
        } catch (NoAnswer e) {
            return ToolOutcome.ok("[]");
        }
    }
}
