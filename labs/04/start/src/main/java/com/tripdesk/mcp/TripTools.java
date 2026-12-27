package com.tripdesk.mcp;

import com.tripdesk.trips.TripStore;
import com.tripdesk.trips.TripStore.Booking;
import com.tripdesk.trips.TripStore.Trip;
import java.util.List;
import org.springframework.stereotype.Component;

/** Video 4, starting point: two ordinary Java methods. */
@Component
public class TripTools {

    private final TripStore store;

    public TripTools(TripStore store) {
        this.store = store;
    }

    // LAB 4: make this a tool. Give it a name, a description and readOnlyHint.
    public List<Trip> searchTrips(String destination) {
        return store.search(destination);
    }

    public record BookingAnswer(boolean found, Booking booking) {}

    // LAB 4: make this a tool. Give it a name, a description and readOnlyHint.
    public BookingAnswer getBooking(String bookingId) {
        if (!bookingId.matches("BK-\\d{4}")) {
            throw new IllegalArgumentException("'" + bookingId
                + "' is not a booking ID. Ask for the ID on the confirmation. It looks like BK-1042.");
        }
        return store.booking(bookingId)
            .map(b -> new BookingAnswer(true, b))
            .orElse(new BookingAnswer(false, null));
    }
}
