package com.cineverse.pattern.decorator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Unit tests for {@link AddOn}. */
class AddOnTest {

    @Test
    @DisplayName("Every add-on is found by its own key, ignoring case and spaces")
    void findsByKey() {
        for (AddOn addOn : AddOn.values()) {
            assertSame(addOn, AddOn.fromKey(" " + addOn.getKey().toUpperCase() + " "));
        }
    }

    @Test
    @DisplayName("Unknown and blank keys are rejected")
    void rejectsUnknownKeys() {
        assertThrows(IllegalArgumentException.class, () -> AddOn.fromKey("nachos"));
        assertThrows(IllegalArgumentException.class, () -> AddOn.fromKey(" "));
        assertThrows(IllegalArgumentException.class, () -> AddOn.fromKey(null));
    }

    @Test
    @DisplayName("An add-on wraps the ticket in its decorator")
    void wrapsTicket() {
        TicketComponent ticket = AddOn.PREMIUM_SEAT.addTo(new BaseMovieTicket("Sky Pirates", "A3", 75.0));

        assertInstanceOf(PremiumSeatAddon.class, ticket);
        assertEquals(150.0, ticket.getPrice(), 0.001);
    }
}
