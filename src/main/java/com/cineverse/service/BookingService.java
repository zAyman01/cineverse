package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingBuilder;
import com.cineverse.pattern.builder.BookingStatus;
import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.pattern.decorator.PopcornAddon;
import com.cineverse.pattern.decorator.PremiumSeatAddon;
import com.cineverse.pattern.decorator.SnackAddon;
import com.cineverse.pattern.decorator.ThreeDAddon;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.pattern.decorator.VipAddon;

import java.util.function.UnaryOperator;

/**
 * Coordinates booking creation, ticket add-on customization, and lifecycle transitions.
 */
public class BookingService {

    private final BookingLifecycle lifecycle;

    /**
     * Creates a booking service with a default {@link BookingLifecycle}.
     */
    public BookingService() {
        this.lifecycle = new BookingLifecycle();
    }

    /**
     * Creates a new {@link BookingStatus#PENDING} booking with a base movie ticket.
     *
     * @param customerName  customer name
     * @param movieName     movie title
     * @param seatNumber    seat label
     * @param basePrice     base ticket price
     * @param paymentMethod payment method label
     * @return constructed booking
     */
    public Booking createBooking(
            String customerName,
            String movieName,
            String seatNumber,
            double basePrice,
            String paymentMethod) {
        TicketComponent ticket = new BaseMovieTicket(movieName, seatNumber, basePrice);
        return new BookingBuilder()
                .customerName(customerName)
                .ticket(ticket)
                .paymentMethod(paymentMethod)
                .build();
    }

    /**
     * Wraps the booking's ticket with {@link PopcornAddon}.
     *
     * @param booking target booking
     * @return updated booking
     */
    public Booking addPopcorn(Booking booking) {
        return withAddon(booking, PopcornAddon::new);
    }

    /**
     * Wraps the booking's ticket with {@link ThreeDAddon}.
     *
     * @param booking target booking
     * @return updated booking
     */
    public Booking addThreeD(Booking booking) {
        return withAddon(booking, ThreeDAddon::new);
    }

    /**
     * Wraps the booking's ticket with {@link VipAddon}.
     *
     * @param booking target booking
     * @return updated booking
     */
    public Booking addVip(Booking booking) {
        return withAddon(booking, VipAddon::new);
    }

    /**
     * Wraps the booking's ticket with {@link PremiumSeatAddon}.
     *
     * @param booking target booking
     * @return updated booking
     */
    public Booking addPremiumSeat(Booking booking) {
        return withAddon(booking, PremiumSeatAddon::new);
    }

    /**
     * Wraps the booking's ticket with {@link SnackAddon}.
     *
     * @param booking target booking
     * @return updated booking
     */
    public Booking addSnack(Booking booking) {
        return withAddon(booking, SnackAddon::new);
    }

    /**
     * Confirms a booking via {@link BookingLifecycle}.
     *
     * @param booking target booking
     * @return confirmed booking
     */
    public Booking confirmBooking(Booking booking) {
        return lifecycle.confirm(booking);
    }

    /**
     * Cancels a booking via {@link BookingLifecycle}.
     *
     * @param booking target booking
     * @return cancelled booking
     */
    public Booking cancelBooking(Booking booking) {
        return lifecycle.cancel(booking);
    }

    private Booking withAddon(Booking booking, UnaryOperator<TicketComponent> decorator) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Cannot add add-ons to a cancelled booking");
        }
        TicketComponent updatedTicket = decorator.apply(booking.getTicket());
        return new BookingBuilder()
                .bookingId(booking.getBookingId())
                .customerName(booking.getCustomerName())
                .ticket(updatedTicket)
                .paymentMethod(booking.getPaymentMethod())
                .status(booking.getStatus())
                .build();
    }
}
