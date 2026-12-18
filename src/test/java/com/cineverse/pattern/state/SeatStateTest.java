package com.cineverse.pattern.state;

import com.cineverse.model.Seat;
import com.cineverse.model.SeatTier;
import com.cineverse.model.Showtime;
import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieDetails;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests verifying {@link SeatState} transitions, TTL expiration, and {@link Showtime} seat grids.
 */
class SeatStateTest {

    private static final class MutableClock extends Clock {
        private Instant current;

        private MutableClock(Instant initial) {
            this.current = initial;
        }

        private void advanceSeconds(long seconds) {
            this.current = this.current.plusSeconds(seconds);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }

    @Test
    @DisplayName("Valid lifecycle transitions: AVAILABLE -> HELD -> BOOKED -> AVAILABLE")
    void fullLifecycleTransitions() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-09T12:00:00Z"));
        Seat seat = new Seat("C5", "C", 5, SeatTier.STANDARD, clock);

        assertEquals("AVAILABLE", seat.getStateName());
        assertThrows(IllegalStateException.class, () -> seat.release("sess-1"));
        assertThrows(IllegalStateException.class, () -> seat.confirmBooking("sess-1"));
        assertThrows(IllegalStateException.class, seat::cancelBooking);

        seat.hold("sess-1", 300);
        assertEquals("HELD", seat.getStateName());
        assertEquals("sess-1", seat.getHeldBySessionId());
        assertEquals(Instant.parse("2026-12-09T12:05:00Z"), seat.getHoldExpiresAt());

        // Same session can refresh hold TTL
        clock.advanceSeconds(100);
        seat.hold("sess-1", 300);
        assertEquals(Instant.parse("2026-12-09T12:06:40Z"), seat.getHoldExpiresAt());

        // Cannot cancel booking while merely held
        assertThrows(IllegalStateException.class, seat::cancelBooking);

        seat.confirmBooking("sess-1");
        assertEquals("BOOKED", seat.getStateName());
        assertNull(seat.getHeldBySessionId());
        assertNull(seat.getHoldExpiresAt());
        assertEquals("sess-1", seat.getBookedBySessionId());

        assertThrows(IllegalStateException.class, () -> seat.hold("sess-2", 60));
        assertThrows(IllegalStateException.class, () -> seat.release("sess-1"));
        assertThrows(IllegalStateException.class, () -> seat.confirmBooking("sess-1"));

        seat.cancelBooking();
        assertEquals("AVAILABLE", seat.getStateName());
        assertNull(seat.getBookedBySessionId());
    }

    @Test
    @DisplayName("Other sessions cannot steal, release, or confirm an active hold")
    void preventsOtherSessionInterference() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-09T12:00:00Z"));
        Seat seat = new Seat("B2", "B", 2, SeatTier.VIP_RECLINER, clock);

        seat.hold("sess-A", 120);
        assertThrows(IllegalStateException.class, () -> seat.hold("sess-B", 120));
        assertThrows(IllegalStateException.class, () -> seat.release("sess-B"));
        assertThrows(IllegalStateException.class, () -> seat.confirmBooking("sess-B"));

        seat.release("sess-A");
        assertEquals("AVAILABLE", seat.getStateName());
        assertNull(seat.getHeldBySessionId());
    }

    @Test
    @DisplayName("Expired holds automatically revert to AVAILABLE and allow another session to hold")
    void expiredHoldRevertsToAvailable() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-09T12:00:00Z"));
        Seat seat = new Seat("A3", "A", 3, SeatTier.STANDARD, clock);

        seat.hold("sess-A", 60);
        assertEquals("HELD", seat.getStateName());

        clock.advanceSeconds(60);
        assertEquals("AVAILABLE", seat.getStateName());
        assertNull(seat.getHeldBySessionId());

        // Direct confirmation on an expired hold fails cleanly
        seat.hold("sess-A", 60);
        clock.advanceSeconds(61);
        assertThrows(IllegalStateException.class, () -> seat.confirmBooking("sess-A"));
        assertEquals("AVAILABLE", seat.getStateName());

        // Another session can now hold it
        seat.hold("sess-B", 90);
        assertEquals("HELD", seat.getStateName());
        assertEquals("sess-B", seat.getHeldBySessionId());
    }

    @Test
    @DisplayName("Showtime builds full seat grid matching TheaterHall dimensions and tiers")
    void showtimeGeneratesHallSeatGrid() {
        Movie sciFi = MovieFactory.createMovie("MV-005",
                new MovieDetails(MovieGenre.SCI_FI, "Orbital Horizon", 141, null), 150.0);

        for (TheaterType type : TheaterFactory.supportedTypes()) {
            TheaterHall hall = TheaterFactory.createTheater(type, "TH-" + type.name(), type.getDisplayName(), "Cairo");
            Showtime showtime = new Showtime("ST-" + type.name(), sciFi, hall, LocalDateTime.of(2026, 12, 10, 20, 0));

            assertEquals(hall.getCapacity(), showtime.getSeats().size());
            assertEquals(hall.getCapacity(), showtime.getAvailableSeatCount());
            assertEquals(SeatTier.ACCESSIBLE, showtime.requireSeat("A1").getTier());
            assertEquals(SeatTier.ACCESSIBLE, showtime.requireSeat("a2").getTier());

            if (type == TheaterType.VIP) {
                assertEquals(SeatTier.VIP_RECLINER, showtime.requireSeat("B1").getTier());
            } else {
                String lastRow = Character.toString((char) ('A' + hall.getRowCount() - 1));
                assertEquals(SeatTier.COUPLE, showtime.requireSeat(lastRow + "1").getTier());
            }
        }
    }
}
