# 06 — Oral Defense Prep (Professor & TA Q&A)

During the individual oral defense, evaluators verify that each student truly understands **why** each Design Pattern was chosen and **how** it works in the codebase. Review these 12 high-probability questions before your presentation.

---

### Q1: Why did you make `TicketBookingSystem` a Singleton instead of using a static utility class?
- A static class cannot implement interfaces, hold clean lifecycle state/dependency injection hooks for testing, or easily coordinate instance-level synchronization locks.
- `TicketBookingSystem` as a Singleton (`getInstance()`) guarantees **one centralized coordinator** in memory for all showtimes, seat holds, and bookings while preserving full object-oriented encapsulation.

### Q2: Why do we need a second Singleton (`SessionManager`)?
- `TicketBookingSystem` owns **shared theater inventory** (movies, halls, showtimes, bookings), whereas `SessionManager` owns **per-customer runtime state** (active user session, `UserPreferences`, recommended genres, and active cart holds).
- Separating them respects the **Single Responsibility Principle (SRP)** while keeping one global session registry across all HTTP requests.

### Q3: How is your Singleton thread-safe if two users click the same seat at the exact same millisecond?
- First, the Singleton instance itself uses a thread-safe initialization idiom (Bill Pugh static inner holder class or `synchronized` / `volatile` double-checked locking).
- Second, seat state transitions inside `TicketBookingSystem` synchronize on the target `Showtime` / `Seat` lock, so User A's hold completes atomically before User B's request checks the seat's `SeatState`.

### Q4: Why use `MovieFactory` and `TheaterFactory` instead of calling `new ActionMovie(...)` or `new IMAXHall(...)` directly?
- Callers (`CineVerseServer`, `SeedDataLoader`, admin endpoints) only depend on the abstractions `Movie` and `TheaterHall`.
- All genre-specific defaults and theater seat-grid generation rules live inside the factories. Adding a new genre (e.g., `HORROR`) or hall type (e.g., `DOLBY_ATMOS`) requires minimal changes without touching UI or booking code.

### Q5: How does the `State` pattern improve seat booking compared to a `String status` field with `if/else`?
- With a `String status`, every operation (`hold`, `release`, `confirmBooking`, `cancelBooking`) duplicates branching logic across methods.
- With `SeatState` (`AvailableState`, `HeldState`, `BookedState`), each state object enforces only the transitions valid for that state. For example, `BookedState.hold(...)` immediately rejects the call, and `HeldState` checks whether the hold timer expired.

### Q6: What is the difference between the `Strategy` pattern and the `State` pattern in CineVerse?
- Both encapsulate behavior behind interfaces, but their **intent** differs:
  - **Strategy** (`PricingStrategy`, `PaymentStrategy`) lets the caller/user **choose** an algorithm independently (e.g., Student Discount vs. Weekend Surge; Credit Card vs. Mobile Wallet).
  - **State** (`SeatState`) manages **internal lifecycle transitions** where one state automatically leads to the next (`Available -> Held -> Booked`).

### Q7: Why use the `Decorator` pattern for Popcorn, 3D Glasses, and VIP Lounge instead of inheritance or boolean flags?
- Inheritance would cause **class explosion** ($2^5 = 32$ subclasses for 5 add-ons).
- Boolean flags inside `Ticket` violate the **Open/Closed Principle** because every new add-on forces modifying the `Ticket` class and its price calculation.
- With `TicketDecorator`, each add-on wraps any `TicketComponent` recursively, cleanly adding its own label and cost.

### Q8: How does the `Observer` pattern improve the user experience and system decoupling?
- When a booking is confirmed or cancelled, `TicketBookingSystem` only calls `BookingEventManager.notifyObservers(event)`.
- It has **zero knowledge** of `LiveSeatBroadcastObserver` (SSE browser updates), `WaitlistNotificationObserver` (alerting waitlisted customers), or `AnalyticsAuditObserver` (revenue/occupancy stats).

### Q9: Why add the `Builder` pattern for `Booking`?
- A `Booking` brings together session ID, showtime, selected seats, decorated `TicketComponent` objects, applied `PricingStrategy`, and `PaymentReceipt`.
- `BookingBuilder` prevents telescoping constructors, makes construction readable via fluent methods, and validates invariants in `build()` before creating an immutable `Booking`.

### Q10: Why did you build a Web GUI served by Java's `HttpServer` instead of Java Swing?
- Java Swing looks dated and mixes UI event-dispatch logic with domain logic.
- Serving HTML/CSS/JS directly from Java's built-in `com.sun.net.httpserver.HttpServer` gives us a modern, responsive dark-cinema UI, works **100% offline** with zero Node.js installation, and keeps **all 7 Design Patterns in pure Java** on the backend.

### Q11: Can the backend Design Patterns be tested without launching the browser?
- Yes! Every pattern (`MovieFactory`, `TheaterFactory`, `SeatState`, `PricingStrategy`, `TicketDecorator`, `BookingEventManager`, `BookingBuilder`, `TicketBookingSystem`, `SessionManager`) is pure Java in `com.cineverse.*` and tested directly with JUnit 5 (`./mvnw test`).

### Q12: How does the team ensure every member contributed and understands the codebase?
- Each student owns dedicated packages, pattern classes, JUnit 5 tests, and REST/UI slices (documented in [04 — Team Roadmap & Task Split](04-team-roadmap-and-task-split.md)), merged via feature branches and Pull Requests.
