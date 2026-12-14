package com.cineverse.pattern.observer;

import com.cineverse.util.PatternTraceLogger;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Concrete observer that keeps live counts of holds, bookings and cancellations,
 * plus running revenue.
 */
public class AnalyticsAuditObserver implements BookingObserver {

    /**
     * Immutable point-in-time view of the counters.
     *
     * @param holds         seats held
     * @param bookings      bookings confirmed
     * @param cancellations bookings cancelled
     * @param revenue       net revenue recorded so far
     */
    public record Snapshot(int holds, int bookings, int cancellations, BigDecimal revenue) {
    }

    private final AtomicInteger holds = new AtomicInteger();
    private final AtomicInteger bookings = new AtomicInteger();
    private final AtomicInteger cancellations = new AtomicInteger();
    private BigDecimal revenue = BigDecimal.ZERO;

    /**
     * Adds an amount to the revenue total. Use a negative amount for refunds.
     *
     * @param amount amount to add, must not be null
     */
    public synchronized void recordRevenue(BigDecimal amount) {
        Objects.requireNonNull(amount, "Amount is required");
        revenue = revenue.add(amount);
    }

    /**
     * Returns the current counters.
     *
     * @return snapshot of the analytics
     */
    public synchronized Snapshot snapshot() {
        return new Snapshot(holds.get(), bookings.get(), cancellations.get(), revenue);
    }

    @Override
    public void onBookingEvent(BookingEvent event) {
        switch (event.type()) {
            case SEAT_HELD -> holds.incrementAndGet();
            case BOOKING_CONFIRMED -> bookings.incrementAndGet();
            case BOOKING_CANCELLED -> cancellations.incrementAndGet();
            default -> {
                return;
            }
        }
        PatternTraceLogger.getInstance().record("Observer", "AnalyticsAuditObserver",
                "Counted " + event.type() + " for showtime " + event.showtimeId());
    }
}