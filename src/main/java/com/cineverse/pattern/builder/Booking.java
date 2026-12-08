package com.cineverse.pattern.builder;

import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.pattern.state.BookingStatus;

/**
 * Immutable Booking object created by BookingBuilder.
 */
public final class Booking {

    private final String bookingId;
    private final String customerName;
    private final TicketComponent ticket;
    private final String paymentMethod;
    private final BookingStatus status;

    Booking(
            String bookingId,
            String customerName,
            TicketComponent ticket,
            String paymentMethod,
            BookingStatus status) {

        this.bookingId = bookingId;
        this.customerName = customerName;
        this.ticket = ticket;
        this.paymentMethod = paymentMethod;
        this.status = status;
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

    public BookingStatus getStatus() {
        return status;
    }
    public Booking withStatus(BookingStatus newStatus) {
    return new Booking(
            this.bookingId,
            this.customerName,
            this.ticket,
            this.paymentMethod,
            newStatus
    );
}

    public double getTotalPrice() {
        return ticket.getPrice();
    }
}
