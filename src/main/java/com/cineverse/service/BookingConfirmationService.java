package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;

import java.util.NoSuchElementException;

/**
 * Application service that confirms stored bookings atomically.
 */
public class BookingConfirmationService {

    private final BookingLifecycle lifecycle;
    private final BookingRepository repository;

    /**
     * Creates a confirmation service backed by the given repository.
     *
     * @param repository booking repository, must not be {@code null}
     * @throws IllegalArgumentException if {@code repository} is {@code null}
     */
    public BookingConfirmationService(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }
        this.repository = repository;
        this.lifecycle = new BookingLifecycle();
    }

    /**
     * Confirms the booking with the given identifier and persists the updated status.
     *
     * @param bookingId booking identifier, must not be blank
     * @return confirmed booking
     * @throws IllegalArgumentException if {@code bookingId} is null or blank
     * @throws NoSuchElementException   if no booking exists for {@code bookingId}
     * @throws IllegalStateException    if the booking cannot transition to confirmed
     */
    public Booking confirmBooking(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID is required");
        }
        synchronized (repository) {
            Booking booking = repository.findById(bookingId);
            if (booking == null) {
                throw new NoSuchElementException("Booking not found: " + bookingId);
            }
            Booking confirmedBooking = lifecycle.confirm(booking);
            repository.save(confirmedBooking);
            return confirmedBooking;
        }
    }
}
