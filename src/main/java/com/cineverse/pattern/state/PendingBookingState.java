package com.cineverse.pattern.state;

import com.cineverse.pattern.builder.Booking;

public class PendingBookingState implements BookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.PENDING;
    }

    @Override
    public Booking confirm(Booking booking) {
        return booking.withStatus(BookingStatus.CONFIRMED);
    }

    @Override
    public Booking cancel(Booking booking) {
        return booking.withStatus(BookingStatus.CANCELLED);
    }
}
