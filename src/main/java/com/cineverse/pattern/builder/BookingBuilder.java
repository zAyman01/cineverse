package com.cineverse.pattern.builder;

import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.util.PatternTraceLogger;

import java.util.UUID;

/**
 * Fluent builder for constructing validated, immutable {@link Booking} instances.
 */
// [Pattern: Builder - ConcreteBuilder] Assembles and validates Booking parts before construction.
public class BookingBuilder {

    private String bookingId;
    private String customerName;
    private TicketComponent ticket;
    private String paymentMethod;
    private BookingStatus status = BookingStatus.PENDING;

    /**
     * Sets an explicit booking identifier; if omitted, a random UUID is generated on {@link #build()}.
     *
     * @param bookingId booking identifier
     * @return this builder
     */
    public BookingBuilder bookingId(String bookingId) {
        this.bookingId = bookingId;
        return this;
    }

    /**
     * Sets the customer name for the reservation.
     *
     * @param customerName customer name
     * @return this builder
     */
    public BookingBuilder customerName(String customerName) {
        this.customerName = customerName;
        return this;
    }

    /**
     * Attaches the decorated {@link TicketComponent} to the reservation.
     *
     * @param ticket ticket component
     * @return this builder
     */
    public BookingBuilder ticket(TicketComponent ticket) {
        this.ticket = ticket;
        return this;
    }

    /**
     * Sets the payment method label for the reservation.
     *
     * @param paymentMethod payment method label
     * @return this builder
     */
    public BookingBuilder paymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
        return this;
    }

    /**
     * Sets the booking status (defaults to {@link BookingStatus#PENDING}).
     *
     * @param status booking status, must not be {@code null}
     * @return this builder
     * @throws IllegalArgumentException if {@code status} is {@code null}
     */
    public BookingBuilder status(BookingStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Booking status cannot be null");
        }
        this.status = status;
        return this;
    }

    /**
     * Validates all required fields and builds an immutable {@link Booking}.
     *
     * @return constructed booking
     * @throws IllegalStateException if customer name, ticket, or payment method is missing
     */
    public Booking build() {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalStateException("Customer name is required");
        }
        if (ticket == null) {
            throw new IllegalStateException("Ticket is required");
        }
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalStateException("Payment method is required");
        }

        String finalBookingId = (bookingId == null || bookingId.isBlank())
                ? UUID.randomUUID().toString()
                : bookingId.trim();

        Booking booking = new Booking(
                finalBookingId,
                customerName.trim(),
                ticket,
                paymentMethod.trim(),
                status
        );
        PatternTraceLogger.getInstance().record("Builder", "BookingBuilder",
                "Built " + status + " booking " + finalBookingId);
        return booking;
    }
}
