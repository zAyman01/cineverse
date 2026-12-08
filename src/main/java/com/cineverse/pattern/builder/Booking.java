package com.cineverse.pattern.builder;

import com.cineverse.pattern.decorator.TicketComponent;

/**
 * Immutable Booking object created by BookingBuilder.
 */
public final class Booking {

    private final String bookingId;
    private final String customerName;
    private final TicketComponent ticket;
    private final String paymentMethod;

    Booking(
            String bookingId,
            String customerName,
            TicketComponent ticket,
            String paymentMethod) {

        this.bookingId = bookingId;
        this.customerName = customerName;
        this.ticket = ticket;
        this.paymentMethod = paymentMethod;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public TicketComponent getTicket() {
        return ticket;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public double getTotalPrice() {
        return ticket.getPrice();
    }
}
