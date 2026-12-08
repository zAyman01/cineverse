package com.cineverse.pattern.builder;

import com.cineverse.pattern.decorator.TicketComponent;

import java.util.UUID;

/**
 * Builder Pattern for constructing immutable Booking objects.
 */
public class BookingBuilder {

    private String bookingId;
    private String customerName;
    private TicketComponent ticket;
    private String paymentMethod;

    public BookingBuilder bookingId(String bookingId) {
        this.bookingId = bookingId;
        return this;
    }

    public BookingBuilder customerName(String customerName) {
        this.customerName = customerName;
        return this;
    }

    public BookingBuilder ticket(TicketComponent ticket) {
        this.ticket = ticket;
        return this;
    }

    public BookingBuilder paymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
        return this;
    }

    public Booking build() {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalStateException("Customer name is required");
        }

        if (ticket == null) {
            throw new IllegalStateException("Ticket is required");
        }

        String finalBookingId =
                (bookingId == null || bookingId.isBlank())
                        ? UUID.randomUUID().toString()
                        : bookingId;

        return new Booking(
                finalBookingId,
                customerName,
                ticket,
                paymentMethod
        );
    }
}
