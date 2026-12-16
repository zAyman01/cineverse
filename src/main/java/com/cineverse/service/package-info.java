/**
 * Centralized application services for CineVerse.
 *
 * <p><b>Design Pattern:</b> Singleton Pattern (Mandatory #1 &amp; #2) plus booking/ticket services.
 *
 * <p>Singleton classes:
 * <ul>
 *   <li>{@code TicketBookingSystem} — Mandatory Singleton #1: central coordinator for the catalog, live showtimes, thread-safe seat locking, pricing, payment, and confirmed bookings.</li>
 *   <li>{@code SessionManager} — Mandatory Singleton #2: manages active user sessions, authentication state, {@code UserPreferences}, genre-based recommendations, and in-progress booking carts.</li>
 * </ul>
 *
 * <p>Implemented booking and ticket services:
 * <ul>
 *   <li>{@code BookingRepository} — Thread-safe in-memory storage and retrieval of bookings.</li>
 *   <li>{@code BookingLifecycle} — Enforces valid booking status transitions.</li>
 *   <li>{@code BookingService} — Creates bookings, applies add-ons, and drives lifecycle transitions.</li>
 *   <li>{@code BookingConfirmationService} — Confirms stored bookings.</li>
 *   <li>{@code CancellationService} — Cancels stored bookings.</li>
 *   <li>{@code MyBookingsService} — Queries and removes stored bookings.</li>
 *   <li>{@code TicketService} &amp; {@code AddOnCustomizer} — Creates base tickets and applies add-on decorators.</li>
 *   <li>{@code PrintableTicket} — Generates formatted printable ticket receipts.</li>
 * </ul>
 */
package com.cineverse.service;
