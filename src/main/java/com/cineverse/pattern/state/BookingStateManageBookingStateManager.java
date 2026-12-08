package com.cineverse.pattern.state;

import com.cineverse.pattern.builder.Booking;

public class BookingStateManager {

    public Booking confirm(Booking booking) {
        BookingState state = getState(booking);
        return state.confirm(booking);
    }

    public Booking cancel(Booking booking) {
        BookingState state = getState(booking);
        return state.cancel(booking);
    }

    private BookingState getState(Booking booking) {
        return switch (booking.getStatus()) {
            case PENDING -> new PendingBookingState();
            case CONFIRMED -> new ConfirmedBookingState();
            case CANCELLED -> new CancelledBookingState();
        };
    }
}
