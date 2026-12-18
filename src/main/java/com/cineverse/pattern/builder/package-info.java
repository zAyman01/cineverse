/**
 * Fluent and validated construction of immutable {@code Booking} objects.
 *
 * <p><b>Design Pattern:</b> Builder Pattern (Creational).
 *
 * <p>The builder provides a fluent API for constructing a booking while
 * validating required fields before creating the immutable {@code Booking}.
 *
 * <p>Current classes:
 * <ul>
 *   <li>{@code BookingBuilder} — Fluent builder responsible for assembling
 *       booking data and creating the final {@code Booking} object.</li>
 *   <li>{@code Booking} — Immutable booking object created by the builder.</li>
 *   <li>{@code BookingStatus} — Lifecycle states ({@code PENDING}, {@code CONFIRMED},
 *       {@code CANCELLED}).</li>
 * </ul>
 */
package com.cineverse.pattern.builder;
