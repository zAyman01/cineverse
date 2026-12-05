# 02 — Architecture & Tech Stack

## 1. Why This Tech Stack?

| Layer | Technology | Rationale |
|-------|------------|-----------|
| **Language** | Java 17 (`maven.compiler.release=17`) | Modern Java features (records, switch expressions, `java.net.http`, `var`) while compiling cleanly on JDK 17, 21, and 25 across teammates' machines. |
| **Build Tool** | Apache Maven (`pom.xml` + `mvnw`) | Native support in both **IntelliJ IDEA** and **Apache NetBeans** with zero `.iml`/`.nb-configuration` conflicts and 1-click NetBeans ZIP export. |
| **Embedded Server** | JDK `com.sun.net.httpserver.HttpServer` | Built into the standard JDK — zero Spring Boot bloat or port/container setup, yet cleanly supports REST JSON endpoints and SSE live updates. |
| **JSON Serialization** | Google Gson `2.11.0` | Lightweight, single-JAR dependency with clean APIs for REST payloads and optional JSON state persistence. |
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

| Package | Responsibility | Key Planned / Implemented Classes |
|---------|----------------|-----------------------------------|
| `com.cineverse` | Application entry point | `Main` |
| `com.cineverse.model` | Core cinema entities | `Showtime`, `Seat`, `SeatTier`, `User`, `UserPreferences`, `Booking`, `PaymentReceipt` |
| `com.cineverse.model.movie` | **Factory #1** — Movies by genre | `Movie`, `MovieGenre`, `ActionMovie`, `ComedyMovie`, `DramaMovie`, `SciFiMovie`, `AnimationMovie`, `MovieFactory` |
| `com.cineverse.model.theater` | **Factory #2** — Theater halls by format | `TheaterHall`, `TheaterType`, `StandardHall`, `IMAXHall`, `VIPHall`, `FourDXHall`, `TheaterFactory` |
| `com.cineverse.pattern.state` | **State** — Seat lifecycle | `SeatState`, `AvailableState`, `HeldState`, `BookedState` |
| `com.cineverse.pattern.strategy` | **Strategy** — Pricing & Payment | `PricingStrategy` (+5 impls), `PaymentStrategy` (+3 impls) |
| `com.cineverse.pattern.decorator` | **Decorator** — Ticket add-ons | `TicketComponent`, `BaseMovieTicket`, `TicketDecorator` (+5 add-ons) |
| `com.cineverse.pattern.observer` | **Observer** — Real-time events | `BookingEvent`, `BookingEventType`, `BookingObserver`, `BookingEventManager` (+3 observers) |
| `com.cineverse.pattern.builder` | **Builder** — Booking assembly | `BookingBuilder` |
| `com.cineverse.service` | **Singletons (x2)** — Core engines | `TicketBookingSystem`, `SessionManager` |
| `com.cineverse.server` | HTTP / SSE transport & static serving | `CineVerseServer`, Phase 4 REST route handlers |
| `com.cineverse.util` | Infrastructure utilities | `JsonUtil`, `PatternTraceLogger`, `SeedDataLoader` |

---

## 4. Planned REST & SSE API Contract (Phase 0 -> Phase 4)

| Endpoint | Method | Phase | Purpose |
|----------|--------|-------|---------|
| `/api/health` | `GET` | **Phase 0 (Live)** | Health status, Java version, and planned pattern blueprint |
| `/api/movies` | `GET`, `POST` | Phase 4 | List catalog (filter by genre/search) or add movie via `MovieFactory` |
| `/api/theaters` | `GET`, `POST` | Phase 4 | List theater halls or create new hall via `TheaterFactory` |
| `/api/showtimes` | `GET`, `POST` | Phase 4 | List showtimes (plus personalized recommendations) or schedule showtime |
| `/api/showtimes/{id}/seats` | `GET` | Phase 4 | Fetch real-time seat grid with `SeatState` status and hold owner |
| `/api/seats/hold` & `/api/seats/release` | `POST` | Phase 4 | Hold or release seats via `SeatState` transitions |
| `/api/session` & `/api/session/preferences` | `GET`, `PUT` | Phase 4 | Manage active user session and `UserPreferences` |
| `/api/pricing/preview` | `POST` | Phase 4 | Compute live price breakdown (`PricingStrategy` + `TicketDecorator` stack) |
| `/api/bookings` & `/api/bookings/{id}/cancel` | `GET`, `POST` | Phase 4 | Assemble booking via `BookingBuilder`, pay via `PaymentStrategy`, or cancel |
| `/api/events` | `GET` (SSE) | Phase 4 | Real-time seat sync, waitlist notifications, and live Pattern Trace Inspector stream |
