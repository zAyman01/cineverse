package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;

/**
 * JSON-friendly DTO representing a {@link Booking} without exposing nested decorator internals.
 */
public class BookingResponse {

    private final String bookingId;
    private final String customerName;
    private final String ticketDescription;
    private final double totalPrice;
    private final String paymentMethod;
    private final String status;
    private final boolean paid;

    /**
     * Creates a response DTO from a domain {@link Booking}.
     *
     * @param booking domain booking, must not be {@code null}
     * @param paid    whether the booking was paid at checkout
     * @throws IllegalArgumentException if {@code booking} is {@code null}
     */
    public BookingResponse(Booking booking, boolean paid) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }
        this.bookingId = booking.getBookingId();
        this.customerName = booking.getCustomerName();
        this.ticketDescription = booking.getTicket().getDescription();
        this.totalPrice = Math.round(booking.getTotalPrice() * 100.0) / 100.0;
        this.paymentMethod = booking.getPaymentMethod();
        this.status = booking.getStatus().name();
        this.paid = paid;
    }

    /**
     * Returns the booking identifier.
     *
     * @return booking ID
     */
    public String getBookingId() {
        return bookingId;
    }

    /**
     * Returns the customer name.
     *
     * @return customer name
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Returns the full decorated ticket description.
     *
     * @return ticket description
     */
    public String getTicketDescription() {
        return ticketDescription;
    }

    /**
     * Returns the total price rounded to two decimal places.
     *
     * @return total price
     */
    public double getTotalPrice() {
        return totalPrice;
    }

    /**
     * Returns the chosen payment method.
     *
     * @return payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Returns the booking status name.
     *
     * @return status string
     */
    public String getStatus() {
        return status;
    }

    /**
     * Returns whether the booking was paid at checkout, so it can no longer be changed.
     *
     * @return {@code true} for a paid booking
     */
    public boolean isPaid() {
        return paid;
    }
}
