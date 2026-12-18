package com.cineverse.pattern.builder;

import com.cineverse.pattern.decorator.TicketComponent;

/**
 * A customer's booking. It never changes: confirming, cancelling or extending a booking returns a
 * new object with the same booking ID.
 */
// [Pattern: Builder - Product] Created and checked by BookingBuilder.
public final class Booking {

    private final String bookingId;
    private final String customerName;
    private final TicketComponent ticket;
    private final String paymentMethod;
    private final BookingStatus status;

    /** Package-private, so only {@link BookingBuilder} can create a new booking. */
    Booking(String bookingId, String customerName, TicketComponent ticket,
            String paymentMethod, BookingStatus status) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.ticket = ticket;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    /**
     * Confirms a pending booking.
     *
     * @return the booking with status {@link BookingStatus#CONFIRMED}
     * @throws IllegalStateException if the booking is already confirmed or cancelled
     */
    public Booking confirm() {
        if (status != BookingStatus.PENDING) {
            throw new IllegalStateException("Only a pending booking can be confirmed; this one is " + status);
        }
        return copy(ticket, BookingStatus.CONFIRMED);
    }

    /**
     * Cancels a pending or confirmed booking.
     *
     * @return the booking with status {@link BookingStatus#CANCELLED}
     * @throws IllegalStateException if the booking is already cancelled
     */
    public Booking cancel() {
        if (status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled");
        }
        return copy(ticket, BookingStatus.CANCELLED);
    }

    /**
     * Replaces the ticket, for example with one that has another add-on.
     *
     * @param newTicket ticket to use
     * @return the booking with the new ticket
     * @throws IllegalStateException if the booking is cancelled
     */
    public Booking withTicket(TicketComponent newTicket) {
        if (status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("A cancelled booking cannot be changed");
        }
        return copy(newTicket, status);
    }

    private Booking copy(TicketComponent newTicket, BookingStatus newStatus) {
        return new Booking(bookingId, customerName, newTicket, paymentMethod, newStatus);
    }

    /**
     * Returns the booking identifier.
     *
     * @return unique booking ID
     */
    public String getBookingId() {
        return bookingId;
    }

    /**
     * Returns the name of the customer.
     *
     * @return customer name
     */
    public String getCustomerName() {
        return customerName;
    }

    /**
     * Returns the ticket, including its add-ons.
     *
     * @return booked ticket
     */
    public TicketComponent getTicket() {
        return ticket;
    }

    /**
     * Returns the name of the payment method.
     *
     * @return payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Returns the booking status.
     *
     * @return current status
     */
    public BookingStatus getStatus() {
        return status;
    }

    /**
     * Returns the price of the ticket with its add-ons.
     *
     * @return total price in EGP
     */
    public double getTotalPrice() {
        return ticket.getPrice();
    }
}
