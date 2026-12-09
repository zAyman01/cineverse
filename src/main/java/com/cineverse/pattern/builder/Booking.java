package com.cineverse.pattern.builder;

import com.cineverse.pattern.decorator.TicketComponent;

/**
 * Immutable reservation record assembled by {@link BookingBuilder}.
 */
// [Pattern: Builder - Product] Immutable Booking constructed and validated by BookingBuilder.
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

    /**
     * Returns the unique booking identifier.
     *
     * @return booking ID
     */
    public String getBookingId() {
        return bookingId;
    }

    /**
     * Returns the customer's full name.
     *
     * @return customer name
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Returns the decorated ticket component for this booking.
     *
     * @return ticket component
     */
    public TicketComponent getTicket() {
        return ticket;
    }

    /**
     * Returns the chosen payment method label.
     *
     * @return payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Returns the current booking status.
     *
     * @return current status
     */
    public BookingStatus getStatus() {
        return status;
    }

    /**
     * Returns a copy of this booking with an updated status.
     *
     * @param newStatus target status, must not be {@code null}
     * @return new immutable {@link Booking} instance
     * @throws IllegalArgumentException if {@code newStatus} is {@code null}
     */
    public Booking withStatus(BookingStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Booking status cannot be null");
        }
        return new Booking(
                this.bookingId,
                this.customerName,
                this.ticket,
                this.paymentMethod,
                newStatus
        );
    }

    /**
     * Returns the total price computed from the underlying decorated ticket.
     *
     * @return total booking price
     */
    public double getTotalPrice() {
        return ticket.getPrice();
    }
}
