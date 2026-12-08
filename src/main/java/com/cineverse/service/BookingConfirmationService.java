package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.state.BookingStateManager;

public class BookingConfirmationService {

    private final BookingStateManager stateManager;
    private final BookingRepository repository;

    public BookingConfirmationService(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }

        this.repository = repository;
        this.stateManager = new BookingStateManager();
    }

    public Booking confirmBooking(String bookingId) {

        Booking booking = repository.findById(bookingId);

        if (booking == null) {
            throw new IllegalArgumentException("Booking not found");
        }

        Booking confirmedBooking =
                stateManager.confirm(booking);

        repository.save(confirmedBooking);

        return confirmedBooking;
    }
}
