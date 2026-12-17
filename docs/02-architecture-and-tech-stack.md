# 02 — Architecture & Tech Stack

## 1. Why This Tech Stack?

| Layer | Technology | Rationale |
|-------|------------|-----------|
| **Language** | Java 17 (`maven.compiler.release=17`) | Modern Java features (records, switch expressions, `java.net.http`, `var`) while compiling cleanly on JDK 17, 21, and 25 across teammates' machines. |
| **Build Tool** | Apache Maven (`pom.xml` + `mvnw`) | Native support in both **IntelliJ IDEA** and **Apache NetBeans** with zero `.iml`/`.nb-configuration` conflicts and 1-click NetBeans ZIP export. |
| **Embedded Server** | JDK `com.sun.net.httpserver.HttpServer` | Built into the standard JDK — zero Spring Boot bloat or port/container setup, yet cleanly supports REST JSON endpoints and SSE live updates. |
| **JSON Serialization** | Google Gson `2.11.0` | Lightweight, single-JAR dependency with clean APIs for REST payloads. |
| **GUI Layer** | Modern HTML5 / CSS3 / Vanilla ES Modules | Replaces dated Java Swing with a sleek dark-cinema responsive UI, requires **zero Node.js / npm build step**, and works completely **offline** during university demos. |
| **Testing** | JUnit 5 (`junit-jupiter 5.11.4`) | Industry-standard unit and HTTP integration testing directly from IntelliJ, NetBeans (`Alt+F6`), or `./mvnw test`. |

---

## 2. Layered System Architecture

```mermaid
flowchart TD
    UI["Modern Web GUI (HTML / CSS / ES Modules)"]
    HTTP["Embedded HttpServer (com.cineverse.server)"]
    SVC["Singleton Services (TicketBookingSystem & SessionManager)"]
    PAT["Design Patterns Layer (State, Strategy, Decorator, Observer, Builder)"]
    DOM["Domain & Factories (MovieFactory, TheaterFactory, Showtime, Seat, Booking)"]
    STORE["SeedDataLoader & PatternTraceLogger"]

    UI -->|"REST JSON + SSE Events"| HTTP
    HTTP -->|"Delegates business calls"| SVC
    SVC -->|"Creates movies & halls"| DOM
    SVC -->|"Applies pricing, locks, add-ons, events"| PAT
    PAT -->|"Updates & assembles"| DOM
    SVC -->|"Logs pattern traces & seeds data"| STORE
```

### Key Architectural Rule: Clean Separation of Concerns
- The **Web UI** (`src/main/resources/web/`) contains **zero** business rules or pricing calculations — it renders state from the Java backend and sends user actions to REST endpoints.
- All Design Patterns live inside **pure Java classes** in `com.cineverse.*` that can be tested independently via JUnit 5 without even starting the HTTP server.

---

## 3. Package Map (`com.cineverse`)

| Package | Responsibility | Key Classes |
|---------|----------------|-----------------------------------|
| `com.cineverse` | Application entry point | `Main` |
| `com.cineverse.model` | Core cinema entities | `Showtime`, `Seat`, `SeatTier`, `User`, `UserSession`, `UserPreferences`, `PaymentReceipt` |
| `com.cineverse.model.movie` | **Factory #1** — Movies by genre | `Movie`, `MovieGenre`, `ActionMovie`, `ComedyMovie`, `DramaMovie`, `SciFiMovie`, `AnimationMovie`, `MovieFactory` |
| `com.cineverse.model.theater` | **Factory #2** — Theater halls by format | `TheaterHall`, `TheaterType`, `StandardHall`, `IMAXHall`, `VIPHall`, `FourDXHall`, `TheaterFactory` |
| `com.cineverse.pattern.state` | **State** — Seat lifecycle | `SeatState`, `AvailableState`, `HeldState`, `BookedState` |
| `com.cineverse.pattern.strategy` | **Strategy** — Pricing & Payment | `PricingStrategy` (+5 impls), `PaymentStrategy` (+3 impls) |
| `com.cineverse.pattern.decorator` | **Decorator** — Ticket add-ons | `TicketComponent`, `BaseMovieTicket`, `TicketDecorator` (+5 add-ons) |
| `com.cineverse.pattern.observer` | **Observer** — Real-time events | `BookingEvent`, `BookingEventType`, `BookingObserver`, `BookingEventManager` (+3 observers) |
| `com.cineverse.pattern.builder` | **Builder** — Booking assembly | `BookingBuilder`, `Booking`, `BookingStatus` |
| `com.cineverse.service` | **Singletons (x2)** — Core engines | `TicketBookingSystem`, `SessionManager`, plus booking, ticket and pricing services |
| `com.cineverse.catalog` | Catalog store | `Catalog` |
| `com.cineverse.api` | Catalog, pricing & payment REST handlers | `CatalogApi`, `MovieApiHandler`, `TheaterApiHandler`, `ShowtimeApiHandler`, `PricingApiHandler` |
| `com.cineverse.server` | HTTP / SSE transport & static serving | `CineVerseServer`, `SeatApiHandler`, `BookingHttpHandler`, `SessionApiHandler`, `LiveApiHandler` |
| `com.cineverse.util` | Infrastructure utilities | `JsonUtil`, `PatternTraceLogger`, `SeedDataLoader` |

---

## 4. REST & SSE API

Errors are returned as `{"error": "..."}`: `400` for invalid input, `404` for an unknown ID, `405` for a wrong method, and `409` for a conflict such as a seat that is already held.

| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/api/health` | `GET` | Health status, Java version, and the seven patterns |
| `/api/movies` | `GET`, `POST` | List the catalog (`genre` and `q` filters) or add a movie via `MovieFactory` |
| `/api/theaters` | `GET`, `POST` | List halls (`type` filter) or add a hall via `TheaterFactory` |
| `/api/showtimes` | `GET`, `POST` | List showtimes (`movieId` and `theaterId` filters) or schedule one |
| `/api/showtimes/{id}/seats` | `GET` | Seat grid with the `SeatState` of every seat and hold details |
| `/api/showtimes/{id}/waitlist` | `POST` | Join the waitlist of a showtime |
| `/api/seats/hold`, `/api/seats/release` | `POST` | Hold or release seats via `SeatState` transitions |
| `/api/session` | `GET` | Session, `UserPreferences`, and recommended showtimes (`sessionId` query) |
| `/api/session/preferences` | `PUT` | Save `UserPreferences` and return new recommendations |
| `/api/pricing-strategies`, `/api/payment-methods` | `GET` | Options for the checkout form |
| `/api/pricing/preview` | `POST` | Itemized price (`PricingStrategy` + `TicketDecorator` stack) |
| `/api/payments/pay` | `POST` | Pay via `PaymentStrategy` and book the seats the session holds |
| `/api/bookings` | `GET`, `POST` | List bookings, or create an unpaid booking via `BookingBuilder` |
| `/api/bookings/{id}` | `GET` | One booking |
| `/api/bookings/{id}/confirm`, `/api/bookings/{id}/cancel` | `POST` | Change the booking status; cancelling a paid booking frees its seats |
| `/api/bookings/{id}/addon/{type}` | `POST` | Wrap the ticket of an unpaid booking with an add-on |
| `/api/bookings/{id}/ticket` | `GET` | Printable ticket text |
| `/api/analytics` | `GET` | Hold, booking, cancellation, and revenue totals |
| `/api/traces` | `GET` | Most recent design pattern calls |
| `/api/events` | `GET` (SSE) | Live `seat-update`, `waitlist-alert`, and `trace` events (`sessionId` query) |
