package com.tripdesk.mcp;

import com.tripdesk.trips.TripStore;
import com.tripdesk.trips.TripStore.Booking;
import com.tripdesk.trips.TripStore.Trip;
import java.util.List;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/** Video 4. Two tools any MCP client can call. */
@Component
public class TripTools {

    private final TripStore store;

    public TripTools(TripStore store) {
        this.store = store;
    }

    @McpTool(name = "search_trips", description = """
        Finds trips that TripDesk sells to one destination, with date, price and seats left.
        Use it when someone wants something new to book. Zero seats means sold out.
        For a booking that already exists, use get_booking.""",
        annotations = @McpTool.McpAnnotations(readOnlyHint = true))
    public List<Trip> searchTrips(
            @McpToolParam(description = "One city or region, for example Goa") String destination) {
        return store.search(destination);
    }

    public record BookingAnswer(boolean found, Booking booking) {}

    @McpTool(name = "get_booking", description = """
        Returns one existing booking: its status, trip ID and amount paid in rupees.
        Use it when someone asks about a booking they already have. For new trips, use search_trips.
        It does not return passport or card details.""",
        annotations = @McpTool.McpAnnotations(readOnlyHint = true))
    public BookingAnswer getBooking(
            @McpToolParam(description = "BK- and four digits, for example BK-1042") String bookingId) {
        if (!bookingId.matches("BK-\\d{4}")) {
            throw new IllegalArgumentException("'" + bookingId
                + "' is not a booking ID. Ask for the ID on the confirmation. It looks like BK-1042.");
        }
        return store.booking(bookingId)
            .map(b -> new BookingAnswer(true, b))
            .orElse(new BookingAnswer(false, null));
    }
}
