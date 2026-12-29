package com.tripdesk.trips;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** TripDesk's data, kept in memory so the examples run anywhere. All of it is invented. */
@Component
public class TripStore {

    public record Trip(String tripId, String destination, LocalDate departs, int nights, int priceRupees, int seatsLeft) {}

    public record Booking(String bookingId, String customerId, String tripId, String status, int paidRupees) {}

    private final List<Trip> trips = List.of(
        new Trip("TRIP-GOA-01", "Goa", LocalDate.of(2027, 2, 12), 4, 18_500, 6),
        new Trip("TRIP-GOA-02", "Goa", LocalDate.of(2027, 3, 5), 3, 14_200, 0),
        new Trip("TRIP-LEH-01", "Leh", LocalDate.of(2027, 6, 18), 7, 42_000, 9));

    private final List<Booking> bookings = List.of(
        new Booking("BK-1042", "CUST-7", "TRIP-GOA-01", "CONFIRMED", 18_500),
        new Booking("BK-1043", "CUST-9", "TRIP-LEH-01", "PENDING", 10_000),
        new Booking("BK-1044", "CUST-12", "TRIP-LEH-01", "CONFIRMED", 42_000));

    public List<Trip> search(String destination) {
        return trips.stream().filter(t -> t.destination().equalsIgnoreCase(destination)).toList();
    }

    /** Thrown when the booking system doesn't answer. */
    public static class NoAnswer extends RuntimeException {
        public NoAnswer() {
            super("The booking system did not answer in time");
        }
    }

    private int outages = 0;

    /** For the labs: make the next few lookups time out. */
    public TripStore failNext(int calls) {
        outages = calls;
        return this;
    }

    public Optional<Booking> booking(String id) {
        if (outages > 0) {
            outages--;
            throw new NoAnswer();
        }
        return bookings.stream().filter(b -> b.bookingId().equals(id)).findFirst();
    }

    public List<String> destinations() {
        return trips.stream().map(Trip::destination).distinct().toList();
    }
}
