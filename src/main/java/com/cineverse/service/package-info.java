 /**
  * Application services for booking, ticket customization,
  * cancellation, confirmation, and printable ticket generation.
  *
  * <p>The service layer coordinates the Builder, Decorator, and State
  * patterns with the application and API layers.
  *
  * <p>Current classes:
  * <ul>
  *   <li>{@code BookingService} — Creates bookings and coordinates
  *       ticket add-ons and booking state transitions.</li>
  *   <li>{@code BookingRepository} — Provides in-memory storage
  *       and retrieval of bookings.</li>
  *   <li>{@code BookingConfirmationService} — Confirms bookings.</li>
  *   <li>{@code CancellationService} — Cancels bookings.</li>
  *   <li>{@code MyBookingsService} — Manages the user's bookings.</li>
  *   <li>{@code TicketService} — Creates base tickets and applies
  *       ticket add-ons.</li>
  *   <li>{@code AddOnCustomizer} — Applies optional ticket add-ons.</li>
  *   <li>{@code PrintableTicket} — Generates a printable ticket summary.</li>
  * </ul>
  */
 package com.cineverse.service;
