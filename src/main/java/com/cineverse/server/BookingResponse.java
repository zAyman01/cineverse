package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;

public class BookingResponse {

    private final String bookingId;
    private final String customerName;
    private final String ticketDescription;
    private final double totalPrice;
    private final String paymentMethod;
    private final String status;

    public BookingResponse(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        this.bookingId = booking.getBookingId();
        this.customerName = booking.getCustomerName();
        this.ticketDescription = booking.getTicket().getDescription();
        this.totalPrice = booking.getTotalPrice();
        this.paymentMethod = booking.getPaymentMethod();
        this.status = booking.getStatus().name();
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getTicketDescription() {
        return ticketDescription;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getStatus() {
        return status;
    }
}
