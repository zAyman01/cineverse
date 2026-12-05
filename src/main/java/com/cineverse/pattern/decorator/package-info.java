/**
 * Dynamic ticket add-ons and experience upgrades via recursive wrapping.
 *
 * <p><b>Design Pattern:</b> Decorator Pattern (Structural).
 *
 * <p>Upcoming classes in Phase 2:
 * <ul>
 *   <li>{@code TicketComponent} — Component interface providing {@code getDescription()} and {@code getCost()}.</li>
 *   <li>{@code BaseMovieTicket} — Concrete component representing the core movie seat ticket.</li>
 *   <li>{@code TicketDecorator} — Abstract base decorator delegating to a wrapped {@code TicketComponent}.</li>
 *   <li>{@code PopcornComboDecorator}, {@code ThreeDGlassesDecorator}, {@code VipLoungeDecorator}, {@code TicketInsuranceDecorator}, {@code CollectiblePosterDecorator} — Concrete add-on decorators.</li>
 * </ul>
 */
package com.cineverse.pattern.decorator;
