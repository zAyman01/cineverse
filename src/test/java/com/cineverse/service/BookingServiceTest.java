package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for booking repository, lifecycle transitions, add-on service, and printable tickets.
 */
class BookingServiceTest {

    private BookingRepository repository;
    private BookingService bookingService;
    private BookingConfirmationService confirmationService;
    private CancellationService cancellationService;
    private PrintableTicket printableTicket;

    @BeforeEach
    void setUp() {
        repository = new BookingRepository();
        bookingService = new BookingService();
        confirmationService = new BookingConfirmationService(repository);
        cancellationService = new CancellationService(repository);
        printableTicket = new PrintableTicket();
    }

    @Test
    @DisplayName("BookingRepository supports CRUD and returns an immutable snapshot")
    void repositoryCrudAndImmutability() {
        Booking booking = bookingService.createBooking("Mona", "Orbital Horizon", "C4", 150.0, "Credit Card");
        repository.save(booking);

        assertEquals(booking, repository.findById(booking.getBookingId()));
        assertNull(repository.findById(" "));

        List<Booking> snapshot = repository.findAll();
        assertEquals(1, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(booking));

        assertTrue(repository.delete(booking.getBookingId()));
        assertFalse(repository.delete(booking.getBookingId()));
        assertNull(repository.findById(booking.getBookingId()));
    }

    @Test
    @DisplayName("BookingService applies all five add-ons and formats printable ticket")
    void appliesAddonsAndPrintsTicket() {
        Booking booking = bookingService.createBooking("Omar", "Neon Pursuit", "B2", 130.0, "Mobile Wallet");
        booking = bookingService.addPopcorn(booking);
        booking = bookingService.addThreeD(booking);
        booking = bookingService.addVip(booking);
        booking = bookingService.addPremiumSeat(booking);
        booking = bookingService.addSnack(booking);

        assertEquals(130.0 + 50.0 + 30.0 + 100.0 + 75.0 + 40.0, booking.getTotalPrice(), 0.001);

        String receipt = printableTicket.print(booking);
        assertTrue(receipt.contains("CINEVERSE TICKET"));
        assertTrue(receipt.contains("Omar"));
        assertTrue(receipt.contains("Total Price: 425.00 EGP"));
    }

    @Test
    @DisplayName("Lifecycle enforces valid PENDING -> CONFIRMED -> CANCELLED transitions")
    void enforcesLifecycleTransitions() {
        Booking booking = bookingService.createBooking("Nour", "Sky Pirates", "A5", 75.0, "Gift Card");
        repository.save(booking);

        Booking confirmed = confirmationService.confirmBooking(booking.getBookingId());
        assertEquals(BookingStatus.CONFIRMED, confirmed.getStatus());

        assertThrows(IllegalStateException.class,
                () -> confirmationService.confirmBooking(booking.getBookingId()));

        Booking cancelled = cancellationService.cancelBooking(booking.getBookingId());
        assertEquals(BookingStatus.CANCELLED, cancelled.getStatus());

        assertThrows(IllegalStateException.class,
                () -> cancellationService.cancelBooking(booking.getBookingId()));
        assertThrows(IllegalStateException.class,
                () -> confirmationService.confirmBooking(booking.getBookingId()));
        assertThrows(IllegalStateException.class,
                () -> bookingService.addPopcorn(cancelled));
    }

    @Test
    @DisplayName("Missing booking IDs throw NoSuchElementException or IllegalArgumentException")
    void rejectsMissingOrBlankIds() {
        assertThrows(NoSuchElementException.class, () -> confirmationService.confirmBooking("BK-404"));
        assertThrows(NoSuchElementException.class, () -> cancellationService.cancelBooking("BK-404"));
        assertThrows(IllegalArgumentException.class, () -> confirmationService.confirmBooking(" "));
        assertThrows(IllegalArgumentException.class, () -> cancellationService.cancelBooking(null));
    }
}
