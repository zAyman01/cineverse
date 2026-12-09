package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thread-safe in-memory repository for storing and retrieving {@link Booking} records.
 */
public class BookingRepository {

    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    /**
     * Saves or replaces a booking keyed by its {@link Booking#getBookingId()}.
     *
     * @param booking booking to store, must not be {@code null}
     * @throws IllegalArgumentException if {@code booking} is {@code null}
     */
    public synchronized void save(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }
        bookings.put(booking.getBookingId(), booking);
    }

    /**
     * Finds a booking by identifier.
     *
     * @param bookingId booking identifier
     * @return matching booking, or {@code null} if absent or blank
     */
    public synchronized Booking findById(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            return null;
        }
        return bookings.get(bookingId.trim());
    }

    /**
     * Returns an immutable snapshot of all stored bookings in insertion order.
     *
     * @return immutable list of bookings
     */
    public synchronized List<Booking> findAll() {
        return List.copyOf(bookings.values());
    }

    /**
     * Deletes a booking by identifier.
     *
     * @param bookingId booking identifier
     * @return {@code true} if a booking was removed
     */
    public synchronized boolean delete(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            return false;
        }
        return bookings.remove(bookingId.trim()) != null;
    }
}
