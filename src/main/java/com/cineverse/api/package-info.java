/**
 * The REST API. There is one handler class for each subject: movies, theaters, showtimes, seats,
 * checkout, bookings, sessions, live information and health.
 *
 * <p>A handler reads the request, calls one method of {@code com.cineverse.service} or
 * {@code com.cineverse.catalog}, and sends the result as JSON. It contains no business rules.
 * {@code ApiSupport} holds the code all handlers share, and the {@code ...Response} records define
 * the JSON the web page receives.
 */
package com.cineverse.api;
