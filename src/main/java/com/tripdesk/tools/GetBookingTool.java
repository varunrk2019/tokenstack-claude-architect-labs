package com.tripdesk.tools;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;
import com.tripdesk.agent.AgentTool;
import com.tripdesk.agent.ToolOutcome;
import com.tripdesk.trips.TripStore;
import com.tripdesk.trips.TripStore.Booking;
import com.tripdesk.trips.TripStore.NoAnswer;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Video 3. A tool with a clear job, a clear input and clear limits. */
public class GetBookingTool implements AgentTool {

    private static final int ATTEMPTS = 3;

    private final TripStore store;

    public GetBookingTool(TripStore store) {
        this.store = store;
    }

    @Override
    public Tool definition() {
        return Tool.builder()
            .name("get_booking")
            .description("""
                Returns one existing booking: its status, trip ID and amount paid.
                Use it when the customer asks about a booking they already have.
                Do not use it to find trips to buy; use search_trips for that.
                It does not return passport or card details.""")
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
        if (!id.matches("BK-\\d{4}")) {
            return ToolError.badInput(
                "'" + id + "' is not a booking ID.",
                "Ask the customer for the ID on their confirmation. It looks like BK-1042.").toOutcome();
        }
        Optional<Booking> booking;
        try {
            booking = lookUp(id);
        } catch (NoAnswer e) {
            return ToolError.tryAgain(
                "The booking system did not answer. Tried " + ATTEMPTS + " times for " + id + ".",
                "Tell the customer the lookup failed and offer to try again. Don't say there is no booking.").toOutcome();
        }
        return booking
            .map(b -> ToolOutcome.ok("""
                {"found":true,"booking_id":"%s","trip_id":"%s","status":"%s","paid_rupees":%d}"""
                .formatted(b.bookingId(), b.tripId(), b.status(), b.paidRupees())))
            .orElse(ToolOutcome.ok("{\"found\":false,\"booking_id\":\"" + id + "\"}"));   // worked, no match
    }

    /** Short outages are ours to handle. Claude only hears about the ones we couldn't fix. */
    private Optional<Booking> lookUp(String id) {
        for (int attempt = 1; ; attempt++) {
            try {
                return store.booking(id);
            } catch (NoAnswer e) {
                if (attempt == ATTEMPTS) throw e;
            }
        }
    }
}
