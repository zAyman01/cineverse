package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;

import java.util.List;

/**
 * Service exposing customer booking queries and removal operations.
 */
public class MyBookingsService {

    private final BookingRepository repository;

    /**
     * Creates a query service backed by the given repository.
     *
     * @param repository booking repository, must not be {@code null}
     * @throws IllegalArgumentException if {@code repository} is {@code null}
     */
    public MyBookingsService(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }
        this.repository = repository;
    }

    /**
     * Stores or updates a booking in the repository.
     *
     * @param booking booking to store
     */
    public void addBooking(Booking booking) {
        repository.save(booking);
    }

    /**
     * Retrieves a booking by identifier.
     *
     * @param bookingId booking identifier
     * @return matching booking, or {@code null} if not found
     */
    public Booking getBooking(String bookingId) {
        return repository.findById(bookingId);
    }

    /**
     * Returns all stored bookings.
     *
     * @return immutable list of bookings
     */
    public List<Booking> getAllBookings() {
        return repository.findAll();
    }

    /**
     * Removes a booking by identifier.
     *
     * @param bookingId booking identifier
     * @return {@code true} if removed
     */
    public boolean removeBooking(String bookingId) {
        return repository.delete(bookingId);
    }
}
