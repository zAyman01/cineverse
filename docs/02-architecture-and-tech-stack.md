# 02 — Architecture & Tech Stack

## 1. Why This Tech Stack?

| Layer | Technology | Rationale |
|-------|------------|-----------|
| **Language** | Java 17 (`maven.compiler.release=17`) | Modern Java features (records, switch expressions, `java.net.http`, `var`) while compiling cleanly on JDK 17, 21, and 25 across teammates' machines. |
| **Build Tool** | Apache Maven (`pom.xml` + `mvnw`) | Native support in both **IntelliJ IDEA** and **Apache NetBeans** with zero `.iml`/`.nb-configuration` conflicts and 1-click NetBeans ZIP export. |
| **Embedded Server** | JDK `com.sun.net.httpserver.HttpServer` | Built into the standard JDK — zero Spring Boot bloat or port/container setup, yet cleanly supports REST JSON endpoints and SSE live updates. |
| **JSON Serialization** | Google Gson `2.11.0` | Lightweight, single-JAR dependency with clean APIs for REST payloads. |
| **Desktop Window** | JavaFX `21` (`WebView`) | Shows the application in its own window. Maven downloads it, so nothing has to be installed, and it runs on JDK 17 and newer. |
| **Pages** | HTML5 / CSS3 / Vanilla ES Modules | Clean, responsive pages that need **zero Node.js / npm build step** and also work in a normal browser (`--no-window`). |
| **Movie Data** | Apple iTunes chart and lookup | Real movies and posters without an account or key. Without internet, a built-in movie list is used. |
| **Testing** | JUnit 5 (`junit-jupiter 5.11.4`) | Industry-standard unit and HTTP integration testing directly from IntelliJ, NetBeans (`Alt+F6`), or `./mvnw test`. |

---

## 2. Layered System Architecture

```mermaid
flowchart TD
    WIN["Desktop window (com.cineverse.desktop)"]
    UI["Pages (HTML / CSS / ES Modules)"]
    ITUNES["Apple iTunes (internet)"]
    HTTP["Embedded HttpServer and REST handlers (com.cineverse.server, com.cineverse.api)"]
    SVC["Services (TicketBookingSystem, SessionManager, BookingService, PricingService)"]
    PAT["Design Patterns Layer (State, Strategy, Decorator, Observer, Builder)"]
    DOM["Domain & Factories (MovieFactory, TheaterFactory, Showtime, Seat, Booking)"]
    STORE["SeedDataLoader & PatternTraceLogger"]

    WIN -->|"Shows"| UI
    ITUNES -->|"Current movies at startup"| STORE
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
| `com.cineverse.model.movie` | **Factory #1** — Movies by genre | `Movie`, `MovieDetails`, `MovieGenre`, `ActionMovie`, `ComedyMovie`, `DramaMovie`, `SciFiMovie`, `AnimationMovie`, `MovieFactory` |
| `com.cineverse.model.theater` | **Factory #2** — Theater halls by format | `TheaterHall`, `TheaterType`, `StandardHall`, `IMAXHall`, `VIPHall`, `FourDXHall`, `TheaterFactory` |
| `com.cineverse.pattern.state` | **State** — Seat lifecycle | `SeatState`, `AvailableState`, `HeldState`, `BookedState` |
| `com.cineverse.pattern.strategy` | **Strategy** — Pricing & Payment | `PricingStrategy`, `AbstractPricingStrategy` (+5 impls), `PaymentStrategy`, `AbstractPaymentStrategy` (+3 impls) |
| `com.cineverse.pattern.decorator` | **Decorator** — Ticket add-ons | `TicketComponent`, `BaseMovieTicket`, `TicketDecorator` (+5 add-ons), `AddOn`, `GroupTicket` |
| `com.cineverse.pattern.observer` | **Observer** — Real-time events | `BookingEvent`, `BookingEventType`, `BookingObserver`, `BookingEventManager` (+3 observers) |
| `com.cineverse.pattern.builder` | **Builder** — Booking assembly | `BookingBuilder`, `Booking`, `BookingStatus` |
| `com.cineverse.service` | **Singletons (x2)** and business rules | `TicketBookingSystem`, `SessionManager`, `BookingService`, `PricingService`, `TicketOrder`, `PriceQuote`, `BookingConfirmation`, `PrintableTicket` |
| `com.cineverse.catalog` | Catalog store and movie download | `Catalog`, `ITunesMovieSource` |
| `com.cineverse.desktop` | Desktop window and trailer player | `DesktopApp`, `PageView`, `TrailerPlayer` |
| `com.cineverse.api` | REST and SSE handlers, one per subject | `ApiSupport`, `MovieApiHandler`, `TheaterApiHandler`, `ShowtimeApiHandler`, `SeatApiHandler`, `CheckoutApiHandler`, `BookingApiHandler`, `SessionApiHandler`, `LiveApiHandler`, `HealthApiHandler` |
| `com.cineverse.server` | HTTP server & static files | `CineVerseServer`, `StaticFileHandler` |
| `com.cineverse.util` | Shared helpers | `Validate`, `Money`, `EnumLabels`, `JsonUtil`, `PatternTraceLogger`, `SeedDataLoader` |

### Web UI Files (`src/main/resources/web`)

| File | Responsibility |
|------|----------------|
| `index.html`, `movies.html`, `movie.html` | Home, all movies, and the page of one movie with its trailer |
| `seats.html`, `bookings.html` | Choosing and paying seats, and My Bookings |
| `halls.html`, `profile.html`, `dashboard.html` | The halls, the customer's preferences, and sales with the admin forms |
| `css/styles.css` | The only stylesheet, with a table of contents at the top |
| `js/api.js` | Every request to the server, and the session of the window |
| `js/dom.js`, `js/labels.js` | Helpers for page content, and names for fixed keys |
| `js/liveEvents.js` | Server-sent events and waitlist alerts |
| `js/layout.js` | The header of every page |
| `js/cards.js` | Posters, movie cards and showtime links that several pages use |
| `js/home.js`, `js/movies.js`, `js/movie.js`, `js/halls.js`, `js/bookings.js`, `js/profile.js`, `js/dashboard.js` | One script per page, with the same name |
| `js/seatMap.js`, `js/checkout.js` | The two parts of the seat page |
| `js/inspector.js` | The "Under the hood" panel on every page |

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
