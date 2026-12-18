/**
 * Dynamic ticket add-ons and experience upgrades via recursive wrapping.
 *
 * <p><b>Design Pattern:</b> Decorator Pattern (Structural).
 *
 * <p>The decorator implementation allows a base movie ticket to be
 * dynamically wrapped with multiple optional add-ons without modifying
 * the original ticket class.
 *
 * <p>Current classes:
 * <ul>
 *   <li>{@code TicketComponent} — Component interface providing
 *       {@code getDescription()} and {@code getPrice()}.</li>
 *   <li>{@code BaseMovieTicket} — Concrete component representing
 *       the basic movie ticket.</li>
 *   <li>{@code TicketDecorator} — Abstract decorator that wraps
 *       another {@code TicketComponent}.</li>
 *   <li>{@code PopcornAddon} — Adds popcorn.</li>
 *   <li>{@code ThreeDAddon} — Adds 3D viewing.</li>
 *   <li>{@code VipAddon} — Adds VIP upgrade.</li>
 *   <li>{@code PremiumSeatAddon} — Adds premium seat upgrade.</li>
 *   <li>{@code SnackAddon} — Adds a snack.</li>
 *   <li>{@code AddOn} — Lists the add-ons and maps each REST API key to its decorator.</li>
 *   <li>{@code GroupTicket} — Combines the tickets of one order into a single component.</li>
 * </ul>
 */
package com.cineverse.pattern.decorator;
