package com.cineverse.pattern.decorator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link BaseMovieTicket} and the five {@link TicketDecorator} add-ons.
 */
class TicketDecoratorTest {

    @Test
    @DisplayName("BaseMovieTicket exposes movie, seat, and base price")
    void baseTicketProperties() {
        BaseMovieTicket ticket = new BaseMovieTicket("Orbital Horizon", "C5", 150.0);

        assertEquals("Orbital Horizon", ticket.getMovieName());
        assertEquals("C5", ticket.getSeatNumber());
        assertEquals("Movie: Orbital Horizon, Seat: C5", ticket.getDescription());
        assertEquals(150.0, ticket.getPrice(), 0.001);
    }

    @Test
    @DisplayName("Each add-on adds its exact surcharge and label")
    void individualAddons() {
        TicketComponent base = new BaseMovieTicket("Neon Pursuit", "A1", 100.0);

        TicketComponent popcorn = new PopcornAddon(base);
        assertEquals(150.0, popcorn.getPrice(), 0.001);
        assertTrue(popcorn.getDescription().endsWith("+ Popcorn"));

        TicketComponent threeD = new ThreeDAddon(base);
        assertEquals(130.0, threeD.getPrice(), 0.001);
        assertTrue(threeD.getDescription().endsWith("+ 3D"));

        TicketComponent vip = new VipAddon(base);
        assertEquals(200.0, vip.getPrice(), 0.001);
        assertTrue(vip.getDescription().endsWith("+ VIP"));

        TicketComponent premiumSeat = new PremiumSeatAddon(base);
        assertEquals(175.0, premiumSeat.getPrice(), 0.001);
        assertTrue(premiumSeat.getDescription().endsWith("+ Premium Seat"));

        TicketComponent snack = new SnackAddon(base);
        assertEquals(140.0, snack.getPrice(), 0.001);
        assertTrue(snack.getDescription().endsWith("+ Snack"));
    }

    @Test
    @DisplayName("Multiple add-ons stack cumulatively")
    void stackedAddons() {
        TicketComponent ticket = new BaseMovieTicket("Sky Pirates", "B4", 75.0);
        ticket = new PopcornAddon(ticket);
        ticket = new ThreeDAddon(ticket);
        ticket = new VipAddon(ticket);
        ticket = new PremiumSeatAddon(ticket);
        ticket = new SnackAddon(ticket);

        assertEquals(75.0 + 50.0 + 30.0 + 100.0 + 75.0 + 40.0, ticket.getPrice(), 0.001);
        assertEquals(
                "Movie: Sky Pirates, Seat: B4 + Popcorn + 3D + VIP + Premium Seat + Snack",
                ticket.getDescription()
        );
    }

    @Test
    @DisplayName("Null wrapped tickets and invalid base ticket arguments are rejected")
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> new PopcornAddon(null));
        assertThrows(IllegalArgumentException.class, () -> new ThreeDAddon(null));
        assertThrows(IllegalArgumentException.class, () -> new BaseMovieTicket(" ", "A1", 100.0));
        assertThrows(IllegalArgumentException.class, () -> new BaseMovieTicket("Dune", " ", 100.0));
        assertThrows(IllegalArgumentException.class, () -> new BaseMovieTicket("Dune", "A1", -10.0));
        assertThrows(IllegalArgumentException.class, () -> new BaseMovieTicket("Dune", "A1", Double.NaN));
    }
}
