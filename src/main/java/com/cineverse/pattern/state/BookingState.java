package com.cineverse.pattern.state;

import com.cineverse.pattern.builder.Booking;

public interface BookingState {

    BookingStatus getStatus();

    Booking confirm(Booking booking);

    Booking cancel(Booking booking);
}
