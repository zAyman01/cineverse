/**
 * Core domain models for CineVerse.
 *
 * <p>Upcoming classes in Phase 1+:
 * <ul>
 *   <li>{@code Showtime} — Links a {@code Movie} to a {@code TheaterHall} at a scheduled date/time with its seat map.</li>
 *   <li>{@code Seat} — Represents an individual seat (row, number, tier) delegating lifecycle transitions to {@code SeatState}.</li>
 *   <li>{@code User} — Customer or Admin account identity.</li>
 *   <li>{@code UserPreferences} — Favorite genres, preferred hall format, and accessibility/seat-row preferences.</li>
 *   <li>{@code Booking} — Confirmed reservation assembled via {@code BookingBuilder}.</li>
 *   <li>{@code PaymentReceipt} — Immutable transaction summary returned by {@code PaymentStrategy}.</li>
 * </ul>
 */
package com.cineverse.model;
