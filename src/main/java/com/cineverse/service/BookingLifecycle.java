package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingStatus;

/**
 * Enforces valid lifecycle transitions for {@link Booking} reservations.
 *
 * <p>Allowed transitions:
 * <ul>
 *   <li>{@code PENDING -> CONFIRMED}</li>
 *   <li>{@code PENDING -> CANCELLED}</li>
 *   <li>{@code CONFIRMED -> CANCELLED}</li>
 * </ul>
 */
public class BookingLifecycle {

    /**
     * Transitions a {@link BookingStatus#PENDING} booking to {@link BookingStatus#CONFIRMED}.
     *
     * @param booking target booking, must not be {@code null}
     * @return updated immutable booking with {@link BookingStatus#CONFIRMED}
     * @throws IllegalArgumentException if {@code booking} is {@code null}
     * @throws IllegalStateException    if the booking is already confirmed or cancelled
     */
    public Booking confirm(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }
        return switch (booking.getStatus()) {
            case PENDING -> booking.withStatus(BookingStatus.CONFIRMED);
            case CONFIRMED -> throw new IllegalStateException("Booking is already confirmed");
            case CANCELLED -> throw new IllegalStateException("Cannot confirm a cancelled booking");
        };
    }

    /**
     * Transitions a {@link BookingStatus#PENDING} or {@link BookingStatus#CONFIRMED} booking
     * to {@link BookingStatus#CANCELLED}.
     *
     * @param booking target booking, must not be {@code null}
     * @return updated immutable booking with {@link BookingStatus#CANCELLED}
     * @throws IllegalArgumentException if {@code booking} is {@code null}
     * @throws IllegalStateException    if the booking is already cancelled
     */
    public Booking cancel(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }
        return switch (booking.getStatus()) {
            case PENDING, CONFIRMED -> booking.withStatus(BookingStatus.CANCELLED);
            case CANCELLED -> throw new IllegalStateException("Booking is already cancelled");
        };
    }
}
