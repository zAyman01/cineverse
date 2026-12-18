/**
 * Core domain models for CineVerse.
 *
 * <p>Classes:
 * <ul>
 *   <li>{@code SeatTier} — Seat comfort &amp; pricing tier enum ({@code STANDARD},
 *       {@code VIP_RECLINER}, {@code ACCESSIBLE}, {@code COUPLE}).</li>
 *   <li>{@code Seat} — Represents an individual seat (row, number, tier) delegating lifecycle
 *       transitions to {@code SeatState}.</li>
 *   <li>{@code Showtime} — Links a {@code Movie} to a {@code TheaterHall} at a scheduled date/time
 *       with its live seat map.</li>
 *   <li>{@code User}, {@code UserSession} &amp; {@code UserPreferences} — Customer identity, active
 *       session and preferences.</li>
 *   <li>{@code PaymentReceipt} — Immutable transaction summary returned by {@code PaymentStrategy}.</li>
 * </ul>
 */
package com.cineverse.model;
