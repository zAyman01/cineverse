package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BookingRepository {

    private final List<Booking> bookings = new ArrayList<>();

    public void save(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        bookings.removeIf(
                existing -> existing.getBookingId().equals(booking.getBookingId())
        );

        bookings.add(booking);
    }

    public Booking findById(String bookingId) {
        return bookings.stream()
                .filter(booking -> booking.getBookingId().equals(bookingId))
                .findFirst()
                .orElse(null);
    }

    public List<Booking> findAll() {
        return Collections.unmodifiableList(bookings);
    }

    public boolean delete(String bookingId) {
        return bookings.removeIf(
                booking -> booking.getBookingId().equals(bookingId)
        );
    }
}
