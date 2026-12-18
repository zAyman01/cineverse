# 01 — Project Vision & Requirements

## 1. Original Assignment Checklist

CineVerse is built on **Idea #10: Movie Ticket Booking System** (*"A system for booking movie tickets, managing showtimes, theaters, and user preferences"*), upgraded to exceed every requirement in the course specification:

| Requirement | Course Expectation | How CineVerse Meets & Exceeds It |
|-------------|--------------------|----------------------------------|
| **Core Idea (#10)** | Book movie tickets, manage showtimes, theaters, and user preferences | Full catalog, multi-format halls, interactive seat selection, user profiles/preferences, genre recommendations, and admin showtime management |
| **Mandatory Singleton Pattern** | `TicketBookingSystem` Singleton + `SessionManager` Singleton | Thread-safe Bill Pugh (static holder) Singletons for `TicketBookingSystem` and `SessionManager` |
| **Mandatory Factory Pattern** | `MovieTypes` Factory + `Theater Locations` Factory | `MovieFactory` (5 genres) and `TheaterFactory` (4 theater formats with distinct seating grids & specs) |
| **At Least 5 Design Patterns** | 2 mandatory + at least 3 chosen by team (`>= 5` total) | **7 GoF Patterns** implemented cleanly: Singleton, Factory Method, State, Strategy, Decorator, Observer, Builder |
| **GUI (Optional)** | Optional UI | **Desktop window** (JavaFX) that shows modern pages served directly from Java (zero Swing, zero external Node build tools, starts without internet too) |
| **Team Size (3–5 Students)** | Balanced participation for individual grading | Modular packages with clear 3-, 4-, and 5-member split matrices |
| **NetBeans Export Submission** | Full code folder exported from NetBeans | Pure Maven structure + preconfigured `nbactions.xml` for 1-click NetBeans open, run, test, and **Export Project -> To ZIP** |
| **Documentation & Comments** | Class docs, pattern justifications, and well-commented code | 6 structured docs in `docs/`, `package-info.java` per package, Javadoc on public APIs, and inline `[Pattern: ...]` comments |
| **Individual Oral Defense** | Each student understands their parts & the patterns | Clean ownership boundaries + dedicated [Oral Defense Q&A Guide](06-defense-prep-qa.md) + live "Under the hood" panel |

---

## 2. How CineVerse Upgrades the Base Idea

Instead of a basic console menu or static Swing CRUD form, CineVerse delivers **8 standout capabilities** that showcase real software engineering and make Design Patterns visibly meaningful:

1. **Multi-Format Theater Halls (`TheaterFactory`)**
   - Supports **Standard**, **IMAX**, **VIP Lounge**, and **4DX Motion** halls — each automatically generating its appropriate row/column seat layout, VIP/recliner tiers, screen specs, and price multiplier.
2. **Genre-Rich Movie Catalog (`MovieFactory`)**
   - Supports **Action**, **Comedy**, **Drama**, **Sci-Fi**, and **Animation & Family** movies. Real titles, posters, trailers, ratings and descriptions come from Apple iTunes (`ITunesMovieSource`); the genre class adds its pricing modifier and large-screen recommendation.
3. **Personalized User Preferences & Smart Recommendations (`SessionManager`)**
   - Users maintain `UserPreferences` (favorite genres, preferred theater format, preferred seat tier). The Home page automatically ranks and recommends matching showtimes.
4. **Concurrency-Safe Timed Seat Holding (`State` Pattern + `TicketBookingSystem`)**
   - Clicking a seat transitions it from `AvailableState` -> `HeldState` for a countdown window (e.g., 5 minutes), locking it to that user's session so two customers can never double-book the same seat. Expired holds automatically revert to `AvailableState`.
5. **Dynamic Pricing & Flexible Checkout (`Strategy` Pattern)**
   - **Pricing Strategies**: Automatically or interactively switch between `StandardPricingStrategy`, `MatineePricingStrategy` (daytime discount), `WeekendSurgePricingStrategy`, `StudentDiscountStrategy`, and `LoyaltyPricingStrategy`.
   - **Payment Strategies**: Pay via `CreditCardPayment`, `MobileWalletPayment`, or `GiftCardPayment`, each producing a structured `PaymentReceipt`.
6. **Recursive Ticket Add-Ons & Upgrades (`Decorator` Pattern)**
   - Users customize any ticket with stackable add-ons (`PopcornAddon`, `ThreeDAddon`, `VipAddon`, `PremiumSeatAddon`, `SnackAddon`), seeing the itemized description and cumulative cost update live.
7. **Real-Time Seat Sync, Waitlists & Admin Analytics (`Observer` Pattern)**
   - Open two windows side by side (Profile, "open a second window"): holding or booking a seat in one window updates the other immediately via Server-Sent Events (SSE). Any showtime has a waitlist that alerts waiting users when a seat is released or a booking is cancelled.
8. **"Under the Hood" Panel with Live Design Pattern Calls**
   - A side panel on every page of the Web UI shows every Design Pattern triggered in real time (e.g., `State: Seat B4: AVAILABLE -> HELD`, `Observer: Notifying 3 observers of SEAT_HELD`), letting evaluators *see* the patterns executing live during the defense.

---

## 3. Functional Requirements

- **FR-1 Catalog & Discovery**: Browse/search movies by title, genre, and theater format; view recommended showtimes matched to `UserPreferences`.
- **FR-2 Session & Preferences Management**: Create/switch user sessions, edit `UserPreferences`, and view bookings.
- **FR-3 Showtime & Seat Selection**: View color-coded interactive seat maps (`Available`, `Held by You`, `Held by Other`, `Booked`), hold/release seats with visible timers.
- **FR-4 Ticket Customization & Pricing**: Apply eligible pricing strategies and stack zero or more ticket add-on decorators with live price breakdown.
- **FR-5 Checkout & Booking Confirmation**: Select a payment strategy, validate and build an immutable `Booking` via `BookingBuilder`, and generate a printable ticket summary.
- **FR-6 Cancellation & Waitlist Notification**: Cancel confirmed bookings, release seats back to `AvailableState`, and trigger waitlist/live-broadcast observers.
- **FR-7 Admin Theater Management**: Add new movies via `MovieFactory`, create halls via `TheaterFactory`, schedule new showtimes, and monitor hold, booking, cancellation, and revenue totals.

---

## 4. Non-Functional Requirements

- **NFR-1 Cross-IDE Compatibility**: Opens and runs cleanly in both **IntelliJ IDEA** and **Apache NetBeans** via standard Maven (`pom.xml` + `nbactions.xml`) targeting Java 17+.
- **NFR-2 Zero External Infrastructure**: Runs with zero database server, Docker, or Node.js installation required (embedded JDK `HttpServer`; data is kept in memory and resets on restart). Internet is optional and only used for current movies.
- **NFR-3 Thread Safety**: Concurrent seat holds/bookings on the same showtime are synchronized to guarantee zero double-booking.
- **NFR-4 Testability**: Every Design Pattern and core booking invariant is covered by automated JUnit 5 tests.
- **NFR-5 Maintainability**: Strict package separation, Javadoc on public types, and explicit inline pattern annotations.
