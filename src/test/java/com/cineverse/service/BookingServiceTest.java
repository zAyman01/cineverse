package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingStatus;
import com.cineverse.pattern.decorator.AddOn;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for unpaid bookings in {@link BookingService} and for {@link PrintableTicket}.
 * Paid bookings are covered by {@code BookingApiHandlerTest}.
 */
class BookingServiceTest {

    private final BookingService service = new BookingService(TicketBookingSystem.getInstance());

    @Test
    @DisplayName("A created booking is stored and the booking list is read-only")
    void storesBookings() {
        Booking booking = service.createBooking("Mona", "Orbital Horizon", "C4", 150.0, "Credit Card");

        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertSame(booking, service.requireBooking(booking.getBookingId()));
        assertFalse(service.isPaid(booking.getBookingId()));
        List<Booking> bookings = service.getBookings();
        assertTrue(bookings.contains(booking));
        assertThrows(UnsupportedOperationException.class, () -> bookings.add(booking));
    }

    @Test
    @DisplayName("All add-ons can be combined and the ticket can be printed")
    void addsAddOnsAndPrintsTicket() {
        String bookingId = service.createBooking("Omar", "Neon Pursuit", "B2", 130.0, "Mobile Wallet")
                .getBookingId();
        for (AddOn addOn : AddOn.values()) {
            service.addAddOn(bookingId, addOn);
        }

        Booking booking = service.requireBooking(bookingId);
        assertEquals(130.0 + 50.0 + 30.0 + 100.0 + 75.0 + 40.0, booking.getTotalPrice(), 0.001);
        String ticket = PrintableTicket.print(booking);
        assertTrue(ticket.contains("CINEVERSE TICKET"));
        assertTrue(ticket.contains("Omar"));
        assertTrue(ticket.contains("Total Price: 425.00 EGP"));
    }

    @Test
    @DisplayName("A booking goes from PENDING to CONFIRMED to CANCELLED and never back")
    void enforcesStatusOrder() {
        String bookingId = service.createBooking("Nour", "Sky Pirates", "A5", 75.0, "Gift Card").getBookingId();

        assertEquals(BookingStatus.CONFIRMED, service.confirmBooking(bookingId).getStatus());
        assertThrows(IllegalStateException.class, () -> service.confirmBooking(bookingId));

        assertEquals(BookingStatus.CANCELLED, service.cancelBooking(bookingId).getStatus());
        assertThrows(IllegalStateException.class, () -> service.cancelBooking(bookingId));
        assertThrows(IllegalStateException.class, () -> service.confirmBooking(bookingId));
        assertThrows(IllegalStateException.class, () -> service.addAddOn(bookingId, AddOn.POPCORN));
    }

    @Test
    @DisplayName("Unknown and blank booking IDs are rejected")
    void rejectsUnknownIds() {
        assertThrows(NoSuchElementException.class, () -> service.confirmBooking("BK-404"));
        assertThrows(NoSuchElementException.class, () -> service.cancelBooking("BK-404"));
        assertThrows(IllegalArgumentException.class, () -> service.confirmBooking(" "));
        assertThrows(IllegalArgumentException.class, () -> service.cancelBooking(null));
    }
}
