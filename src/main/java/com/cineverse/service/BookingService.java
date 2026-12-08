package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingBuilder;
import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.pattern.state.BookingStateManager;

public class BookingService {

    private final BookingStateManager stateManager;

    public BookingService() {
        this.stateManager = new BookingStateManager();
    }

    public Booking createBooking(
            String customerName,
            String movieName,
            String seatNumber,
            double basePrice,
            String paymentMethod) {

        TicketComponent ticket =
                new BaseMovieTicket(movieName, seatNumber, basePrice);

        return new BookingBuilder()
                .customerName(customerName)
                .ticket(ticket)
                .paymentMethod(paymentMethod)
                .build();
    }

    public Booking confirmBooking(Booking booking) {
        return stateManager.confirm(booking);
    }

    public Booking cancelBooking(Booking booking) {
        return stateManager.cancel(booking);
    }
}
