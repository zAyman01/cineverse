/**
 * Real-time event broadcasting for seat updates, waitlists, and analytics.
 *
 * <p><b>Design Pattern:</b> Observer Pattern (Behavioral).
 *
 * <p>Classes:
 * <ul>
 *   <li>{@code BookingEvent} — Immutable event payload carrying {@code BookingEventType}, showtime
 *       ID, session ID, message, and timestamp.</li>
 *   <li>{@code BookingEventType} — Event categories ({@code SEAT_HELD}, {@code SEAT_RELEASED},
 *       {@code BOOKING_CONFIRMED}, {@code BOOKING_CANCELLED}, {@code WAITLIST_ALERT}).</li>
 *   <li>{@code BookingObserver} — Subscriber interface notified on domain events.</li>
 *   <li>{@code BookingEventManager} — Subject maintaining thread-safe observer registrations and
 *       dispatching notifications.</li>
 *   <li>{@code LiveSeatBroadcastObserver}, {@code WaitlistNotificationObserver},
 *       {@code AnalyticsAuditObserver} — Concrete observers.</li>
 * </ul>
 */
package com.cineverse.pattern.observer;
