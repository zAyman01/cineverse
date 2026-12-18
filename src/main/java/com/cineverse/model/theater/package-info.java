/**
 * Theater Hall hierarchy and Factory Method implementation.
 *
 * <p><b>Design Pattern:</b> Factory Pattern (Mandatory #2 — Theater Locations Factory).
 *
 * <p>Classes:
 * <ul>
 *   <li>{@code TheaterHall} — Base abstraction defining hall name, location, seat grid layout, and
 *       hall surcharge multiplier.</li>
 *   <li>{@code TheaterType} — Enum of supported formats ({@code STANDARD}, {@code IMAX},
 *       {@code VIP}, {@code FOUR_DX}).</li>
 *   <li>{@code StandardHall}, {@code IMAXHall}, {@code VIPHall}, {@code FourDXHall} — Concrete
 *       theater formats with distinct capacities, amenities, and audio/visual specs.</li>
 *   <li>{@code TheaterFactory} — Encapsulates creation of concrete {@code TheaterHall} instances
 *       from a {@code TheaterType}.</li>
 * </ul>
 */
package com.cineverse.model.theater;
