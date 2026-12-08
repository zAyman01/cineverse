package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.service.BookingRepository;
import com.cineverse.service.MyBookingsService;

import java.util.List;

public class MyBookingsController {

    private final MyBookingsService myBookingsService;

    public MyBookingsController(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }

        myBookingsService = new MyBookingsService(repository);
    }

    public List<Booking> getAllBookings() {
        return myBookingsService.getAllBookings();
    }

    public Booking getBooking(String bookingId) {
        return myBookingsService.getBooking(bookingId);
    }

    public boolean removeBooking(String bookingId) {
        return myBookingsService.removeBooking(bookingId);
    }
}
