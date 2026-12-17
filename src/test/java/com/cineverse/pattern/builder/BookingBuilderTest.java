package com.cineverse.pattern.builder;

import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.pattern.decorator.PopcornAddon;
import com.cineverse.pattern.decorator.TicketComponent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link BookingBuilder} and {@link Booking}.
 */
class BookingBuilderTest {

    @Test
    @DisplayName("BookingBuilder constructs an immutable PENDING booking with generated ID")
    void buildsValidBookingWithDefaults() {
        TicketComponent ticket = new PopcornAddon(new BaseMovieTicket("Orbital Horizon", "C5", 150.0));

        Booking booking = new BookingBuilder()
                .customerName("  Fatma Rashedy  ")
                .ticket(ticket)
                .paymentMethod("  Credit Card  ")
                .build();

        assertNotNull(booking.getBookingId());
        assertFalse(booking.getBookingId().isBlank());
        assertEquals("Fatma Rashedy", booking.getCustomerName());
        assertEquals("Credit Card", booking.getPaymentMethod());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertEquals(200.0, booking.getTotalPrice(), 0.001);
    }

    @Test
    @DisplayName("Explicit bookingId and status are preserved")
    void buildsWithExplicitIdAndStatus() {
        TicketComponent ticket = new BaseMovieTicket("Neon Pursuit", "D2", 130.0);

        Booking booking = new BookingBuilder()
                .bookingId("BK-101")
                .customerName("Ali")
                .ticket(ticket)
                .paymentMethod("Mobile Wallet")
                .status(BookingStatus.CONFIRMED)
                .build();

        assertEquals("BK-101", booking.getBookingId());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    @Test
    @DisplayName("Confirming and cancelling return a new booking and follow the allowed order")
    void statusChangesAreImmutableAndOrdered() {
        Booking pending = new BookingBuilder()
                .bookingId("BK-202")
                .customerName("Sara")
                .ticket(new BaseMovieTicket("Sky Pirates", "A3", 75.0))
                .paymentMethod("Cash")
                .build();

        Booking confirmed = pending.confirm();

        assertNotSame(pending, confirmed);
        assertEquals(BookingStatus.PENDING, pending.getStatus());
        assertEquals(BookingStatus.CONFIRMED, confirmed.getStatus());
        assertThrows(IllegalStateException.class, confirmed::confirm);

        Booking cancelled = confirmed.cancel();
        assertEquals(BookingStatus.CANCELLED, cancelled.getStatus());
        assertEquals("BK-202", cancelled.getBookingId());
        assertThrows(IllegalStateException.class, cancelled::confirm);
        assertThrows(IllegalStateException.class, cancelled::cancel);
        assertThrows(IllegalStateException.class, () -> cancelled.withTicket(cancelled.getTicket()));
    }

    @Test
    @DisplayName("Missing required fields fail fast on build")
    void validatesRequiredFields() {
        TicketComponent ticket = new BaseMovieTicket("Dune", "B1", 100.0);

        assertThrows(IllegalStateException.class, () -> new BookingBuilder()
                .ticket(ticket)
                .paymentMethod("Cash")
                .build());

        assertThrows(IllegalStateException.class, () -> new BookingBuilder()
                .customerName("Ali")
                .paymentMethod("Cash")
                .build());

        assertThrows(IllegalStateException.class, () -> new BookingBuilder()
                .customerName("Ali")
                .ticket(ticket)
                .build());

        assertThrows(IllegalArgumentException.class, () -> new BookingBuilder().status(null));
    }
}
