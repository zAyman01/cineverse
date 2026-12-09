package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.service.BookingRepository;
import com.cineverse.service.MyBookingsService;

import java.util.List;

/**
 * Controller exposing queries and deletion for stored user bookings.
 */
public class MyBookingsController {

    private final MyBookingsService myBookingsService;

    /**
     * Creates a controller backed by the given {@link BookingRepository}.
     *
     * @param repository booking repository, must not be {@code null}
     * @throws IllegalArgumentException if {@code repository} is {@code null}
     */
    public MyBookingsController(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }
        this.myBookingsService = new MyBookingsService(repository);
    }

    /**
     * Returns all stored bookings.
     *
     * @return immutable list of bookings
     */
    public List<Booking> getAllBookings() {
        return myBookingsService.getAllBookings();
    }

    /**
     * Looks up a booking by identifier.
     *
     * @param bookingId booking identifier
     * @return matching booking, or {@code null}
     */
    public Booking getBooking(String bookingId) {
        return myBookingsService.getBooking(bookingId);
    }

    /**
     * Removes a booking by identifier.
     *
     * @param bookingId booking identifier
     * @return {@code true} if removed
     */
    public boolean removeBooking(String bookingId) {
        return myBookingsService.removeBooking(bookingId);
    }
}
