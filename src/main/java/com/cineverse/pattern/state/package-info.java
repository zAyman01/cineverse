/**
 * Booking lifecycle management using the State Pattern.
 *
 * <p><b>Design Pattern:</b> State Pattern (Behavioral).
 *
 * <p>The state implementation manages the lifecycle of a booking
 * through pending, confirmed, and cancelled states.
 *
 * <p>Current classes:
 * <ul>
 *   <li>{@code BookingState} — Defines the operations available for
 *       confirming and cancelling a booking.</li>
 *   <li>{@code BookingStatus} — Defines the possible booking statuses.</li>
 *   <li>{@code PendingBookingState} — Handles bookings that are
 *       awaiting confirmation.</li>
 *   <li>{@code ConfirmedBookingState} — Handles confirmed bookings.</li>
 *   <li>{@code CancelledBookingState} — Handles cancelled bookings.</li>
 *   <li>{@code BookingStateManager} — Selects the appropriate state
 *       and applies booking transitions.</li>
 * </ul>
 */
package com.cineverse.pattern.state;س
