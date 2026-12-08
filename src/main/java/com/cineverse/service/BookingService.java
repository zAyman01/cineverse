package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingBuilder;
import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.pattern.decorator.PremiumSeatAddon;
import com.cineverse.pattern.decorator.PopcornAddon;
import com.cineverse.pattern.decorator.SnackAddon;
import com.cineverse.pattern.decorator.ThreeDAddon;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.pattern.decorator.VipAddon;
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

    public Booking addPopcorn(Booking booking) {
        TicketComponent ticket =
                new PopcornAddon(booking.getTicket());

        return rebuildBooking(booking, ticket);
    }

    public Booking addThreeD(Booking booking) {
        TicketComponent ticket =
                new ThreeDAddon(booking.getTicket());

        return rebuildBooking(booking, ticket);
    }

    public Booking addVip(Booking booking) {
        TicketComponent ticket =
                new VipAddon(booking.getTicket());

        return rebuildBooking(booking, ticket);
    }

    public Booking addPremiumSeat(Booking booking) {
        TicketComponent ticket =
                new PremiumSeatAddon(booking.getTicket());

        return rebuildBooking(booking, ticket);
    }

    public Booking addSnack(Booking booking) {
        TicketComponent ticket =
                new SnackAddon(booking.getTicket());

        return rebuildBooking(booking, ticket);
    }

    private Booking rebuildBooking(
            Booking booking,
            TicketComponent ticket) {

        return new BookingBuilder()
                .bookingId(booking.getBookingId())
                .customerName(booking.getCustomerName())
                .ticket(ticket)
                .paymentMethod(booking.getPaymentMethod())
                .status(booking.getStatus())
                .build();
    }

    public Booking confirmBooking(Booking booking) {
        return stateManager.confirm(booking);
    }

    public Booking cancelBooking(Booking booking) {
        return stateManager.cancel(booking);
    }
}
