package com.cineverse.pattern.observer;

import com.cineverse.util.PatternTraceLogger;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Concrete observer that keeps live counts of holds, bookings and cancellations,
 * plus running revenue.
 */
// [Pattern: Observer - ConcreteObserver] Aggregates live hold, booking, cancellation, and revenue metrics.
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

        /**
         * Validates the totals.
         *
         * @throws NullPointerException if {@code revenue} is {@code null}
         */
        public Snapshot {
            Objects.requireNonNull(revenue, "Revenue is required");
        }
    }

    private int holds;
    private int bookings;
    private int cancellations;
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
     * Adds a finite double amount to the revenue total. Use a negative amount for refunds.
     *
     * @param amount finite amount to add
     */
    public synchronized void recordRevenue(double amount) {
        if (!Double.isFinite(amount)) {
            throw new IllegalArgumentException("Amount must be finite");
        }
        recordRevenue(BigDecimal.valueOf(amount));
    }

    /**
     * Returns the current counters.
     *
     * @return snapshot of the analytics
     */
    public synchronized Snapshot snapshot() {
        return new Snapshot(holds, bookings, cancellations, revenue);
    }

    @Override
    public synchronized void onBookingEvent(BookingEvent event) {
        Objects.requireNonNull(event, "Event is required");
        switch (event.type()) {
            case SEAT_HELD -> holds++;
            case BOOKING_CONFIRMED -> bookings++;
            case BOOKING_CANCELLED -> cancellations++;
            default -> {
                return;
            }
        }
        PatternTraceLogger.getInstance().record("Observer", "AnalyticsAuditObserver",
                "Counted " + event.type() + " for showtime " + event.showtimeId());
    }
}
