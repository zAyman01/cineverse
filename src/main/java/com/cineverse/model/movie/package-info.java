/**
 * Genre-based Movie hierarchy and Factory Method implementation.
 *
 * <p><b>Design Pattern:</b> Factory Pattern (Mandatory #1 — MovieTypes Factory).
 *
 * <p>Classes:
 * <ul>
 *   <li>{@code Movie} — Base abstraction holding title, synopsis, duration, age rating, and base
 *       ticket price.</li>
 *   <li>{@code MovieGenre} — Enum of supported genres ({@code ACTION}, {@code COMEDY},
 *       {@code DRAMA}, {@code SCI_FI}, {@code ANIMATION}).</li>
 *   <li>{@code ActionMovie}, {@code ComedyMovie}, {@code DramaMovie}, {@code SciFiMovie},
 *       {@code AnimationMovie} — Concrete genre subclasses with genre-specific metadata and pricing
 *       modifiers.</li>
 *   <li>{@code MovieFactory} — Encapsulates creation of concrete {@code Movie} instances from a
 *       {@code MovieGenre}.</li>
 * </ul>
 */
package com.cineverse.model.movie;
