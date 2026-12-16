package com.cineverse.service;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.model.Seat;
import com.cineverse.model.SeatView;
import com.cineverse.model.Showtime;
import com.cineverse.pattern.builder.BookingStatus;
import com.cineverse.pattern.observer.BookingEvent;
import com.cineverse.pattern.observer.BookingEventType;
import com.cineverse.pattern.observer.BookingObserver;
import com.cineverse.pattern.strategy.GiftCardPayment;
import com.cineverse.pattern.strategy.PaymentStrategy;
import com.cineverse.pattern.strategy.PricingStrategy;
import com.cineverse.pattern.strategy.StandardPricingStrategy;
import com.cineverse.pattern.strategy.StudentDiscountStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Covers the seat, pricing, payment and cancellation rules of {@link TicketBookingSystem}. Each test
 * schedules its own showtime, because the Singleton keeps its state for the whole test run.
 */
class TicketBookingSystemTest {

    private static final PricingStrategy STANDARD = new StandardPricingStrategy();

    private final TicketBookingSystem system = TicketBookingSystem.getInstance();
    private final List<BookingEvent> events = new CopyOnWriteArrayList<>();
    private final BookingObserver recorder = events::add;
    private final String alice = "alice-" + UUID.randomUUID();
    private final String bob = "bob-" + UUID.randomUUID();
    private String showtimeId;

    @BeforeEach
    void scheduleShowtime() {
        showtimeId = system.getCatalog().scheduleShowtime("MV-001", "TH-01", "2030-01-01T18:00").id();
        system.getEventManager().subscribe(recorder);
    }

    @AfterEach
    void unsubscribe() {
        system.getEventManager().unsubscribe(recorder);
    }

    @Test
    @DisplayName("getInstance returns one instance to every thread")
    void singletonIdentity() throws Exception {
        for (TicketBookingSystem seen : runTogether(16, i -> TicketBookingSystem.getInstance())) {
            assertSame(system, seen);
        }
    }

    @Test
    @DisplayName("Live showtimes come from the catalog and keep their identity")
    void showtimesFollowCatalog() {
        Showtime showtime = system.requireShowtime(showtimeId);

        assertSame(showtime, system.requireShowtime(" " + showtimeId + " "));
        assertTrue(system.getShowtimes().contains(showtime));
        assertEquals(system.getCatalog().getShowtimeCount(), system.getShowtimes().size());
        assertThrows(NoSuchElementException.class, () -> system.requireShowtime("ST-NONE"));
        assertThrows(IllegalArgumentException.class, () -> system.requireShowtime(" "));
    }

    @Test
    @DisplayName("Holding seats records the owner, expiry and one event per new seat")
    void holdsSeats() {
        Instant before = Instant.now();
        List<SeatView> held = system.holdSeats(showtimeId, alice, List.of("C1", "c1", "C2"));

        assertEquals(List.of("C1", "C2"), held.stream().map(SeatView::seatId).toList());
        for (SeatView seat : held) {
            assertEquals("HELD", seat.state());
            assertEquals(alice, seat.heldBySessionId());
            assertFalse(seat.holdExpiresAt().isBefore(before.plusSeconds(TicketBookingSystem.HOLD_SECONDS)));
        }
        assertEquals(2, countEvents(BookingEventType.SEAT_HELD));

        system.holdSeats(showtimeId, alice, List.of("C1", "C2"));
        assertEquals(2, countEvents(BookingEventType.SEAT_HELD), "renewing a hold is not a new hold");
    }

    @Test
    @DisplayName("A multi-seat hold with one conflict or unknown seat holds nothing")
    void holdIsAllOrNothing() {
        system.holdSeats(showtimeId, alice, List.of("C2"));

        assertThrows(IllegalStateException.class,
                () -> system.holdSeats(showtimeId, bob, List.of("C1", "C2", "C3")));
        assertThrows(NoSuchElementException.class,
                () -> system.holdSeats(showtimeId, bob, List.of("C1", "Z99")));

        assertEquals("AVAILABLE", state("C1"));
        assertEquals("AVAILABLE", state("C3"));
        assertEquals(alice, seat("C2").getHeldBySessionId());
        assertEquals(1, countEvents(BookingEventType.SEAT_HELD));
    }

    @Test
    @DisplayName("Missing input is rejected")
    void rejectsMissingInput() {
        assertThrows(IllegalArgumentException.class, () -> system.holdSeats(showtimeId, " ", List.of("C1")));
        assertThrows(IllegalArgumentException.class, () -> system.holdSeats(showtimeId, alice, List.of()));
        assertThrows(IllegalArgumentException.class, () -> system.holdSeats(showtimeId, alice, null));
        assertThrows(IllegalArgumentException.class,
                () -> system.previewPrice(showtimeId, List.of("C1"), null, List.of()));

        system.holdSeats(showtimeId, alice, List.of("C1"));
        RecordingPayment payment = new RecordingPayment();
        assertThrows(IllegalArgumentException.class, () -> system.confirmBooking(
                showtimeId, alice, " ", List.of("C1"), STANDARD, List.of(), payment));
        assertThrows(IllegalArgumentException.class, () -> system.confirmBooking(
                showtimeId, alice, "Alice", List.of("C1"), STANDARD, List.of(), null));
        assertThrows(IllegalArgumentException.class, () -> system.confirmBooking(
                showtimeId, alice, "Alice", List.of("C1"), STANDARD, List.of("unknown"), payment));
        assertTrue(payment.charges.isEmpty());
        assertEquals("HELD", state("C1"));
    }

    @Test
    @DisplayName("Concurrent holds on overlapping seats have exactly one winner")
    void concurrentHoldsHaveOneWinner() throws Exception {
        for (int round = 1; round <= 10; round++) {
            List<String> forward = List.of("C" + round, "D" + round);
            List<String> backward = List.of("D" + round, "C" + round);
            List<Boolean> results = runTogether(12, i -> succeeds(() -> system.holdSeats(
                    showtimeId, "racer-" + i, i % 2 == 0 ? forward : backward)));

            assertEquals(1, results.stream().filter(Boolean::booleanValue).count());
            assertEquals(seat("C" + round).getHeldBySessionId(), seat("D" + round).getHeldBySessionId());
        }
    }

    @Test
    @DisplayName("Concurrent checkouts of the same seats charge and book once")
    void concurrentConfirmationsChargeOnce() throws Exception {
        system.holdSeats(showtimeId, alice, List.of("C1", "C2"));
        RecordingPayment payment = new RecordingPayment();

        List<Boolean> results = runTogether(12, i -> succeeds(() -> confirm(
                i % 3 == 0 ? bob : alice, List.of("C1", "C2"), payment)));

        assertEquals(1, results.stream().filter(Boolean::booleanValue).count());
        assertEquals(1, payment.charges.size());
        assertEquals(alice, seat("C1").getBookedBySessionId());
    }

    @Test
    @DisplayName("Only the holder can release, and a partial release changes nothing")
    void releaseRequiresOwnership() {
        system.holdSeats(showtimeId, alice, List.of("C1", "C2"));

        assertThrows(IllegalStateException.class, () -> system.releaseSeats(showtimeId, bob, List.of("C1")));
        assertThrows(IllegalStateException.class,
                () -> system.releaseSeats(showtimeId, alice, List.of("C1", "C3")));
        assertEquals("HELD", state("C1"));
        assertEquals(0, countEvents(BookingEventType.SEAT_RELEASED));

        List<SeatView> released = system.releaseSeats(showtimeId, alice, List.of("C1", "C2"));
        assertTrue(released.stream().allMatch(s -> "AVAILABLE".equals(s.state()) && s.heldBySessionId() == null));
        assertEquals(1, countEvents(BookingEventType.SEAT_RELEASED));
        system.holdSeats(showtimeId, bob, List.of("C1", "C2"));
    }

    @Test
    @DisplayName("Preview itemizes strategy price and add-ons without touching seats")
    void previewsPrice() {
        PriceQuote quote = system.previewPrice(
                showtimeId, List.of("C1", "C2"), new StudentDiscountStrategy(0.2), List.of("popcorn", "3D"));

        double seatPrice = new PricingService(new StudentDiscountStrategy(0.2))
                .calculateShowtimeSeatPrice(system.requireShowtime(showtimeId), seat("C1"));
        PriceQuote.TicketLine line = quote.tickets().get(0);
        assertEquals(2, quote.tickets().size());
        assertEquals(seatPrice, line.seatPrice(), 0.001);
        assertEquals(List.of(new PriceQuote.AddOnLine("popcorn", 50.0), new PriceQuote.AddOnLine("3d", 30.0)),
                line.addOns());
        assertEquals(seatPrice + 80.0, line.total(), 0.001);
        assertEquals(2 * (seatPrice + 80.0), quote.total(), 0.001);
        assertEquals("AVAILABLE", state("C1"));
        assertThrows(IllegalArgumentException.class,
                () -> system.previewPrice(showtimeId, List.of("C1"), STANDARD, List.of("caviar")));
    }

    @Test
    @DisplayName("Confirming charges the previewed total once and books every seat")
    void confirmsBooking() {
        List<String> seats = List.of("C1", "C2");
        system.holdSeats(showtimeId, alice, seats);
        double expected = system.previewPrice(showtimeId, seats, STANDARD, List.of("snack")).total();
        BigDecimal revenueBefore = system.getAnalytics().snapshot().revenue();
        RecordingPayment payment = new RecordingPayment();

        // A repeated seat label must not be charged twice.
        BookingConfirmation confirmation = system.confirmBooking(showtimeId, alice, "Alice",
                List.of("C1", "C2", "c1"), STANDARD, List.of("snack"), payment);

        assertEquals(List.of(expected), payment.charges);
        assertEquals(expected, confirmation.receipt().getAmount());
        assertEquals(expected, confirmation.booking().getTotalPrice());
        assertEquals(BookingStatus.CONFIRMED, confirmation.booking().getStatus());
        assertEquals(seats, confirmation.seatIds());
        assertEquals(confirmation, system.findBooking(confirmation.booking().getBookingId()).orElseThrow());
        assertTrue(seats.stream().allMatch(id -> "BOOKED".equals(state(id))));
        assertEquals(1, countEvents(BookingEventType.BOOKING_CONFIRMED));
        assertEquals(0, system.getAnalytics().snapshot().revenue().subtract(revenueBefore)
                .compareTo(BigDecimal.valueOf(expected)));
        assertThrows(IllegalStateException.class, () -> system.holdSeats(showtimeId, bob, List.of("C1")));
    }

    @Test
    @DisplayName("Nobody is charged for seats their session does not hold")
    void neverChargesWithoutValidHold() {
        RecordingPayment payment = new RecordingPayment();
        system.holdSeats(showtimeId, alice, List.of("C1", "C2"));

        assertThrows(IllegalStateException.class, () -> confirm(bob, List.of("C1"), payment));
        assertThrows(IllegalStateException.class, () -> confirm(alice, List.of("C1", "C3"), payment));

        expireHold("C2");
        assertThrows(IllegalStateException.class, () -> confirm(alice, List.of("C1", "C2"), payment));

        assertTrue(payment.charges.isEmpty());
        assertEquals("HELD", state("C1"));
        assertEquals("AVAILABLE", state("C2"));
        assertEquals("AVAILABLE", state("C3"));
    }

    @Test
    @DisplayName("A rejected payment returns the seats to the session's hold")
    void failedPaymentBooksNothing() {
        system.holdSeats(showtimeId, alice, List.of("C1", "C2"));
        Instant expiry = seat("C1").getHoldExpiresAt();
        GiftCardPayment emptyCard = new GiftCardPayment("GIFT12345", 1.0);

        assertThrows(IllegalArgumentException.class, () -> confirm(alice, List.of("C1", "C2"), emptyCard));

        assertEquals(1.0, emptyCard.getBalance());
        for (String id : List.of("C1", "C2")) {
            assertEquals(alice, seat(id).getHeldBySessionId());
            assertNull(seat(id).getBookedBySessionId());
        }
        Instant restored = seat("C1").getHoldExpiresAt();
        assertFalse(restored.isAfter(expiry), "a failed payment must not extend the hold");
        assertTrue(Duration.between(restored, expiry).toSeconds() <= 2);
        assertEquals(0, countEvents(BookingEventType.BOOKING_CONFIRMED));

        confirm(alice, List.of("C1", "C2"), new RecordingPayment());
        assertEquals("BOOKED", state("C1"));
    }

    @Test
    @DisplayName("A payment that returns no receipt books nothing")
    void missingReceiptBooksNothing() {
        system.holdSeats(showtimeId, alice, List.of("C1"));
        PaymentStrategy broken = new RecordingPayment() {
            @Override
            public PaymentReceipt pay(double amount, String customerName) {
                return null;
            }
        };

        assertThrows(IllegalStateException.class, () -> confirm(alice, List.of("C1"), broken));
        assertEquals("HELD", state("C1"));
    }

    @Test
    @DisplayName("Seats are already secured while the payment runs")
    void seatsAreBookedBeforeCharging() {
        system.holdSeats(showtimeId, alice, List.of("C1"));
        List<String> statesDuringPayment = new ArrayList<>();
        PaymentStrategy payment = new RecordingPayment() {
            @Override
            public PaymentReceipt pay(double amount, String customerName) {
                statesDuringPayment.add(state("C1"));
                return super.pay(amount, customerName);
            }
        };

        confirm(alice, List.of("C1"), payment);
        assertEquals(List.of("BOOKED"), statesDuringPayment);
    }

    @Test
    @DisplayName("Cancelling frees the seats and alerts the waitlist")
    void cancelsBooking() {
        system.holdSeats(showtimeId, alice, List.of("C1", "C2"));
        String bookingId = confirm(alice, List.of("C1", "C2"), new RecordingPayment()).booking().getBookingId();
        assertTrue(system.joinWaitlist(showtimeId, bob));
        assertFalse(system.joinWaitlist(showtimeId, bob));
        events.clear();

        BookingConfirmation cancelled = system.cancelBooking(bookingId);

        assertEquals(BookingStatus.CANCELLED, cancelled.booking().getStatus());
        assertEquals("AVAILABLE", state("C1"));
        assertEquals("AVAILABLE", state("C2"));
        assertEquals(List.of(BookingEventType.BOOKING_CANCELLED, BookingEventType.WAITLIST_ALERT),
                ownEvents().stream().map(BookingEvent::type).toList());
        assertEquals(1, system.getWaitlist().drainAlerts(bob).size());

        // A second cancel must not free seats that now belong to somebody else.
        system.holdSeats(showtimeId, bob, List.of("C1"));
        confirm(bob, List.of("C1"), new RecordingPayment());
        assertThrows(IllegalStateException.class, () -> system.cancelBooking(bookingId));
        assertEquals(bob, seat("C1").getBookedBySessionId());
    }

    @Test
    @DisplayName("Cancelling without a waitlist sends no alert, and unknown bookings are rejected")
    void cancelWithoutWaitlist() {
        system.holdSeats(showtimeId, alice, List.of("C1"));
        String bookingId = confirm(alice, List.of("C1"), new RecordingPayment()).booking().getBookingId();

        system.cancelBooking(bookingId);

        assertEquals(1, countEvents(BookingEventType.BOOKING_CANCELLED));
        assertEquals(0, countEvents(BookingEventType.WAITLIST_ALERT));
        assertThrows(NoSuchElementException.class, () -> system.cancelBooking("missing"));
        assertThrows(NoSuchElementException.class, () -> system.joinWaitlist("ST-NONE", bob));
    }

    private BookingConfirmation confirm(String sessionId, List<String> seatIds, PaymentStrategy payment) {
        return system.confirmBooking(showtimeId, sessionId, "Test Customer", seatIds, STANDARD, List.of(), payment);
    }

    private Seat seat(String seatId) {
        return system.requireShowtime(showtimeId).requireSeat(seatId);
    }

    private String state(String seatId) {
        return seat(seatId).getStateName();
    }

    private void expireHold(String seatId) {
        seat(seatId).assignHold(alice, Instant.now().minusSeconds(1));
    }

    private List<BookingEvent> ownEvents() {
        return events.stream().filter(event -> event.showtimeId().equals(showtimeId)).toList();
    }

    private long countEvents(BookingEventType type) {
        return ownEvents().stream().filter(event -> event.type() == type).count();
    }

    private static boolean succeeds(Runnable action) {
        try {
            action.run();
            return true;
        } catch (IllegalStateException ex) {
            return false;
        }
    }

    private static <T> List<T> runTogether(int threads, IntFunction<T> task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            CyclicBarrier start = new CyclicBarrier(threads);
            List<Callable<T>> calls = IntStream.range(0, threads).<Callable<T>>mapToObj(i -> () -> {
                start.await(10, TimeUnit.SECONDS);
                return task.apply(i);
            }).toList();
            List<T> results = new ArrayList<>();
            for (Future<T> future : pool.invokeAll(calls, 30, TimeUnit.SECONDS)) {
                results.add(future.get());
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }

    /** Accepts every payment and remembers the charged amounts. */
    private static class RecordingPayment implements PaymentStrategy {

        final List<Double> charges = new CopyOnWriteArrayList<>();

        @Override
        public String getMethodName() {
            return "Test Payment";
        }

        @Override
        public PaymentReceipt pay(double amount, String customerName) {
            charges.add(amount);
            return new PaymentReceipt(UUID.randomUUID().toString(), getMethodName(), amount, "****0000",
                    Instant.now(), "SUCCESS");
        }
    }
}
