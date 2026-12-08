package com.cineverse.pattern.state;

import com.cineverse.pattern.builder.Booking;

public class ConfirmedBookingState implements BookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CONFIRMED;
    }

    @Override
    public Booking confirm(Booking booking) {
        return booking;
    }

    @Override
    public Booking cancel(Booking booking) {
        return booking.withStatus(BookingStatus.CANCELLED);
    }
}
