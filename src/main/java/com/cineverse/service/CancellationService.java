package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;

import java.util.NoSuchElementException;

/**
 * Application service that cancels stored bookings atomically.
 */
public class CancellationService {

    private final BookingLifecycle lifecycle;
    private final BookingRepository repository;

    /**
     * Creates a cancellation service backed by the given repository.
     *
     * @param repository booking repository, must not be {@code null}
     * @throws IllegalArgumentException if {@code repository} is {@code null}
     */
    public CancellationService(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }
        this.repository = repository;
        this.lifecycle = new BookingLifecycle();
    }

    /**
     * Cancels the booking with the given identifier and persists the updated status.
     *
     * @param bookingId booking identifier, must not be blank
     * @return cancelled booking
     * @throws IllegalArgumentException if {@code bookingId} is null or blank
     * @throws NoSuchElementException   if no booking exists for {@code bookingId}
     * @throws IllegalStateException    if the booking is already cancelled
     */
    public Booking cancelBooking(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID is required");
        }
        synchronized (repository) {
            Booking booking = repository.findById(bookingId);
            if (booking == null) {
                throw new NoSuchElementException("Booking not found: " + bookingId);
            }
            Booking cancelledBooking = lifecycle.cancel(booking);
            repository.save(cancelledBooking);
            return cancelledBooking;
        }
    }
}
