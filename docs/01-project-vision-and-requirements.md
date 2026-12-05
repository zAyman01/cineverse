# 01 — Project Vision & Requirements

## 1. Original Assignment Checklist

CineVerse is built on **Idea #10: Movie Ticket Booking System** (*"A system for booking movie tickets, managing showtimes, theaters, and user preferences"*), upgraded to exceed every requirement in the course specification:

| Requirement | Course Expectation | How CineVerse Meets & Exceeds It |
|-------------|--------------------|----------------------------------|
| **Core Idea (#10)** | Book movie tickets, manage showtimes, theaters, and user preferences | Full catalog, multi-format halls, interactive seat selection, user profiles/preferences, genre recommendations, and admin showtime management |
| **Mandatory Singleton Pattern** | `TicketBookingSystem` Singleton + `SessionManager` Singleton | Thread-safe Bill Pugh / double-checked Singletons for `TicketBookingSystem` and `SessionManager` |
| **Mandatory Factory Pattern** | `MovieTypes` Factory + `Theater Locations` Factory | `MovieFactory` (5 genres) and `TheaterFactory` (4 theater formats with distinct seating grids & specs) |
| **At Least 5 Design Patterns** | 2 mandatory + at least 3 chosen by team (`>= 5` total) | **7 GoF Patterns** implemented cleanly: Singleton, Factory Method, State, Strategy, Decorator, Observer, Builder |
| **GUI (Optional)** | Optional UI | Modern **Dark-Cinema Web GUI** served directly from Java (zero Swing, zero external Node build tools, works offline) |
| **Team Size (3–5 Students)** | Balanced participation for individual grading | Modular packages with clear 3-, 4-, and 5-member split matrices |
| **NetBeans Export Submission** | Full code folder exported from NetBeans | Pure Maven structure + preconfigured `nbactions.xml` for 1-click NetBeans open, run, test, and **Export Project -> To ZIP** |
| **Documentation & Comments** | Class docs, pattern justifications, and well-commented code | 6 structured docs in `docs/`, `package-info.java` per package, Javadoc on public APIs, and inline `[Pattern: ...]` comments |
| **Individual Oral Defense** | Each student understands their parts & the patterns | Clean ownership boundaries + dedicated [Oral Defense Q&A Guide](06-defense-prep-qa.md) + live Pattern Trace Inspector |

---

## 2. How CineVerse Upgrades the Base Idea

Instead of a basic console menu or static Swing CRUD form, CineVerse delivers **8 standout capabilities** that showcase real software engineering and make Design Patterns visibly meaningful:

1. **Multi-Format Theater Halls (`TheaterFactory`)**
   - Supports **Standard**, **IMAX**, **VIP Lounge**, and **4DX Motion** halls — each automatically generating its appropriate row/column seat layout, VIP/recliner tiers, audio/projection specs, and price multiplier.
2. **Genre-Rich Movie Catalog (`MovieFactory`)**
   - Supports **Action**, **Comedy**, **Drama**, **Sci-Fi**, and **Animation** movies with genre-specific badges, ratings, immersive metadata (e.g., stunt intensity, IMAX suitability, family-friendly flags), and pricing modifiers.
3. **Personalized User Preferences & Smart Recommendations (`SessionManager`)**
   - Users maintain `UserPreferences` (favorite genres, preferred theater format, preferred seat zone such as Center/Back/Aisle, accessibility needs). The home screen automatically ranks and recommends matching showtimes.
4. **Concurrency-Safe Timed Seat Holding (`State` Pattern + `TicketBookingSystem`)**
   - Clicking a seat transitions it from `AvailableState` -> `HeldState` for a countdown window (e.g., 5 minutes), locking it to that user's session so two customers can never double-book the same seat. Expired holds automatically revert to `AvailableState`.
5. **Dynamic Pricing & Flexible Checkout (`Strategy` Pattern)**
   - **Pricing Strategies**: Automatically or interactively switch between `StandardPricingStrategy`, `MatineePricingStrategy` (daytime discount), `WeekendSurgePricingStrategy`, `StudentDiscountStrategy`, and `LoyaltyPricingStrategy`.
   - **Payment Strategies**: Pay via `CreditCardPayment`, `MobileWalletPayment`, or `GiftCardPayment`, each producing a structured `PaymentReceipt`.
6. **Recursive Ticket Add-Ons & Upgrades (`Decorator` Pattern)**
   - Users customize any ticket with stackable add-ons (`PopcornComboDecorator`, `ThreeDGlassesDecorator`, `VipLoungeDecorator`, `TicketInsuranceDecorator`, `CollectiblePosterDecorator`), seeing the itemized description and cumulative cost update live.
7. **Real-Time Seat Sync, Waitlists & Admin Analytics (`Observer` Pattern)**
   - Open two browser tabs side by side: holding or booking a seat in Tab A updates Tab B immediately via Server-Sent Events (SSE). Sold-out showtimes allow joining a waitlist that alerts waiting users if a booking is cancelled.
8. **Live Design Pattern Trace Inspector (Demo Superpower)**
   - A collapsible side drawer in the Web UI records every Design Pattern triggered in real time (e.g., `[Factory] MovieFactory.createMovie(SCI_FI)`, `[State] Seat B4: Available -> Held`, `[Decorator] Wrapped BaseMovieTicket with PopcornComboDecorator`), letting evaluators *see* the patterns executing live during the defense.

---

## 3. Functional Requirements

- **FR-1 Catalog & Discovery**: Browse/search movies by title, genre, age rating, and theater format; view recommended showtimes matched to `UserPreferences`.
- **FR-2 Session & Preferences Management**: Create/switch user sessions, edit `UserPreferences`, maintain an active booking cart, and view booking history.
- **FR-3 Showtime & Seat Selection**: View color-coded interactive seat maps (`Available`, `Held by You`, `Held by Other`, `Booked`), hold/release seats with visible timers.
- **FR-4 Ticket Customization & Pricing**: Apply eligible pricing strategies and stack zero or more ticket add-on decorators with live price breakdown.
- **FR-5 Checkout & Booking Confirmation**: Select a payment strategy, validate and build an immutable `Booking` via `BookingBuilder`, and generate a printable/downloadable ticket summary.
- **FR-6 Cancellation & Waitlist Notification**: Cancel confirmed bookings, release seats back to `AvailableState`, and trigger waitlist/live-broadcast observers.
- **FR-7 Admin Theater Management**: Add new movies via `MovieFactory`, create halls via `TheaterFactory`, schedule new showtimes, and monitor occupancy/revenue analytics.

---

## 4. Non-Functional Requirements

- **NFR-1 Cross-IDE Compatibility**: Opens and runs cleanly in both **IntelliJ IDEA** and **Apache NetBeans** via standard Maven (`pom.xml` + `nbactions.xml`) targeting Java 17+.
- **NFR-2 Zero External Infrastructure**: Runs offline with zero database server, Docker, or Node.js installation required (embedded JDK `HttpServer` + JSON persistence).
- **NFR-3 Thread Safety**: Concurrent seat holds/bookings on the same showtime are synchronized to guarantee zero double-booking.
- **NFR-4 Testability**: Every Design Pattern and core booking invariant is covered by automated JUnit 5 tests.
- **NFR-5 Maintainability**: Strict package separation, Javadoc on public types, and explicit inline pattern annotations.
