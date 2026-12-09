/**
 * Core domain models for CineVerse.
 *
 * <p>Implemented and upcoming classes:
 * <ul>
 *   <li>{@code SeatTier} — Seat comfort &amp; pricing tier enum ({@code STANDARD}, {@code VIP_RECLINER}, {@code ACCESSIBLE}, {@code COUPLE}).</li>
 *   <li>{@code Seat} — Represents an individual seat (row, number, tier) delegating lifecycle transitions to {@code SeatState}.</li>
 *   <li>{@code Showtime} — Links a {@code Movie} to a {@code TheaterHall} at a scheduled date/time with its live seat map.</li>
 *   <li>{@code User} &amp; {@code UserPreferences} — Customer identity and preference profiles (Phase 1–2).</li>
 *   <li>{@code PaymentReceipt} — Immutable transaction summary returned by {@code PaymentStrategy} (Phase 2).</li>
 * </ul>
 */
package com.cineverse.model;
