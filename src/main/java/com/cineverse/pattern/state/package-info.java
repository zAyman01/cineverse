/**
 * Seat lifecycle management using the State Pattern.
 *
 * <p><b>Design Pattern:</b> State Pattern (Behavioral).
 *
 * <p>Upcoming classes in Phase 2:
 * <ul>
 *   <li>{@code SeatState} — Contract defining valid operations ({@code hold}, {@code release}, {@code confirmBooking}, {@code cancelBooking}) and state name.</li>
 *   <li>{@code AvailableState} — Seat can be placed on a temporary timed hold.</li>
 *   <li>{@code HeldState} — Seat is locked for a specific {@code SessionManager} session until timeout or confirmation.</li>
 *   <li>{@code BookedState} — Seat is permanently reserved until an explicit cancellation occurs.</li>
 * </ul>
 */
package com.cineverse.pattern.state;
