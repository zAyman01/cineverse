package com.cineverse.pattern.state;

import com.cineverse.pattern.builder.Booking;

public class CancelledBookingState implements BookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CANCELLED;
    }

    @Override
    public Booking confirm(Booking booking) {
        return booking;
    }

    @Override
    public Booking cancel(Booking booking) {
        return booking;
    }
}
