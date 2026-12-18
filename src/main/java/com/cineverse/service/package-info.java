/**
 * The business rules of the application.
 *
 * <p><b>Design Pattern:</b> Singleton (Creational), used twice.
 *
 * <ul>
 *   <li>{@code TicketBookingSystem} (Singleton #1) holds, sells and cancels seats.</li>
 *   <li>{@code SessionManager} (Singleton #2) keeps user sessions and recommends showtimes.</li>
 *   <li>{@code PricingService} calculates the price of an order with a pricing strategy.</li>
 *   <li>{@code BookingService} manages the My Bookings page.</li>
 *   <li>{@code PriceQuote}, {@code BookingConfirmation} and {@code PrintableTicket} describe the
 *       results.</li>
 * </ul>
 */
package com.cineverse.service;
