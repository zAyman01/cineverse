/**
 * Lightweight embedded HTTP &amp; Server-Sent Events (SSE) server powered by {@code com.sun.net.httpserver.HttpServer}.
 *
 * <p>Serves the modern offline-ready Web GUI from {@code src/main/resources/web/} and exposes
 * REST JSON endpoints (catalog, bookings, ticket add-ons, and health) plus planned live SSE
 * event streams for real-time seat updates and the Design Pattern Trace Inspector.
 */
package com.cineverse.server;
