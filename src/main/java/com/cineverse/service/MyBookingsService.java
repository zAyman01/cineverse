package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;

import java.util.List;

public class MyBookingsService {

    private final BookingRepository repository;

    public MyBookingsService(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }

        this.repository = repository;
    }

    public void addBooking(Booking booking) {
        repository.save(booking);
    }

    public Booking getBooking(String bookingId) {
        return repository.findById(bookingId);
    }

    public List<Booking> getAllBookings() {
        return repository.findAll();
    }

    public boolean removeBooking(String bookingId) {
        return repository.delete(bookingId);
    }
}
