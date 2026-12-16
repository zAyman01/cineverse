# 03 — Design Patterns Blueprint (7 GoF Patterns)

CineVerse exceeds the course requirement of at least 5 Design Patterns by implementing **7 classic Gang of Four (GoF) patterns** — the **2 mandatory pattern pairs** plus **5 high-impact supporting patterns**, each solving a concrete problem in movie ticket booking.

## Summary Matrix

| # | Pattern | Family | Status | Classes & Interfaces | Problem Solved |
|---|---------|--------|--------|----------------------|----------------|
| 1 | **Singleton** | Creational | **Mandatory (x2)** | `TicketBookingSystem`, `SessionManager` | Single source of truth for bookings/locks and active customer sessions |
| 2 | **Factory Method** | Creational | **Mandatory (x2)** | `MovieFactory`, `TheaterFactory` | Decoupled instantiation of genre-specific movies and format-specific halls |
| 3 | **State** | Behavioral | Added | `SeatState`, `AvailableState`, `HeldState`, `BookedState` | Enforces legal seat transitions and timed locks without giant `if/else` blocks |
| 4 | **Strategy** | Behavioral | Added | `PricingStrategy` (5 impls), `PaymentStrategy` (3 impls) | Hot-swappable pricing rules and payment processors at runtime |
| 5 | **Decorator** | Structural | Added | `TicketComponent`, `BaseMovieTicket`, `TicketDecorator` (5 add-ons) | Stackable concessions & upgrades without combinatorial subclass explosion |
| 6 | **Observer** | Behavioral | Added | `BookingEventManager`, `BookingObserver` (3 impls) | Real-time seat sync, waitlist alerts, and decoupled analytics logging |
| 7 | **Builder** | Creational | Added | `BookingBuilder`, `Booking` | Safe, readable, validated assembly of multi-part reservation objects |

---

## 1. Singleton Pattern (Mandatory x2)

### Why We Used It
- **`TicketBookingSystem`**: Having two separate booking managers in memory would allow two users to book the exact same seat in the same showtime. A thread-safe Singleton guarantees one central registry of movies, halls, showtimes, and bookings.
- **`SessionManager`**: Customer session state, active `UserPreferences`, recommendation filters, and in-progress seat holds must remain consistent across every UI screen and API endpoint.

### Key Classes (`com.cineverse.service`)
- `TicketBookingSystem` — Private constructor, `getInstance()`, `synchronized` / `ConcurrentHashMap`-backed showtime and seat operations.
- `SessionManager` — Private constructor, `getInstance()`, manages `UserSession`, `UserPreferences`, and active cart holds.

### Class Diagram

```mermaid
classDiagram
    class TicketBookingSystem {
        -TicketBookingSystem instance
        -Catalog catalog
        -Map~String, Showtime~ showtimes
        -Map~String, BookingConfirmation~ bookings
        -TicketBookingSystem()
        +getInstance() TicketBookingSystem
        +holdSeats(showtimeId, sessionId, seatIds) List~SeatView~
        +releaseSeats(showtimeId, sessionId, seatIds) List~SeatView~
        +previewPrice(showtimeId, seatIds, pricingStrategy, addOns) PriceQuote
        +confirmBooking(showtimeId, sessionId, customerName, seatIds, pricingStrategy, addOns, paymentStrategy) BookingConfirmation
        +cancelBooking(bookingId) BookingConfirmation
        +joinWaitlist(showtimeId, sessionId) boolean
    }

    class SessionManager {
        -SessionManager instance
        -Map~String, UserSession~ sessions
        -SessionManager()
        +getInstance() SessionManager
        +createOrGetSession(userId) UserSession
        +updatePreferences(sessionId, prefs) void
        +getRecommendedShowtimes(sessionId) List~Showtime~
    }
```

### Runtime Walkthrough
1. `TicketBookingSystem.getInstance()` loads the initial movies, halls, and showtimes from `SeedDataLoader.load()` the first time it is called.
2. When a browser tab connects, `CineVerseServer` asks `SessionManager.getInstance()` for the user's `UserSession` and `UserPreferences`.
3. Concurrent seat-hold requests route through `TicketBookingSystem.getInstance()`, ensuring thread-safe locking on the target `Showtime`.

---

## 2. Factory Method Pattern (Mandatory x2)

### Why We Used It
- **`MovieFactory`**: Different genres (`ACTION`, `COMEDY`, `DRAMA`, `SCI_FI`, `ANIMATION`) carry distinct defaults (e.g., IMAX affinity, family flags, genre surcharge, age rating guidance). Putting `new ActionMovie(...)` inside UI or service code tightly couples callers to concrete subclasses.
- **`TheaterFactory`**: Creating a `StandardHall`, `IMAXHall`, `VIPHall`, or `FourDXHall` requires building different row/column seat grids, recliner tiers, and projection specs. `TheaterFactory` centralizes that construction behind one clean API.

### Key Classes (`com.cineverse.model.movie`, `com.cineverse.model.theater`)
- `Movie` (abstract), `MovieGenre` (enum), `ActionMovie`, `ComedyMovie`, `DramaMovie`, `SciFiMovie`, `AnimationMovie`, `MovieFactory`.
- `TheaterHall` (abstract), `TheaterType` (enum), `StandardHall`, `IMAXHall`, `VIPHall`, `FourDXHall`, `TheaterFactory`.

### Class Diagram

```mermaid
classDiagram
    class Movie {
        <<abstract>>
        #String id
        #String title
        #int durationMinutes
        #double basePrice
        +getGenre() MovieGenre*
        +getGenreSurcharge() double*
    }
    class ActionMovie
    class ComedyMovie
    class DramaMovie
    class SciFiMovie
    class AnimationMovie
    class MovieFactory {
        +createMovie(genre, id, title, duration, rating, basePrice) Movie
    }

    Movie <|-- ActionMovie
    Movie <|-- ComedyMovie
    Movie <|-- DramaMovie
    Movie <|-- SciFiMovie
    Movie <|-- AnimationMovie
    MovieFactory ..> Movie : creates

    class TheaterHall {
        <<abstract>>
        #String id
        #String name
        #String location
        +getTheaterType() TheaterType*
        +getPriceMultiplier() double*
        +generateDefaultSeats() List~Seat~*
    }
    class StandardHall
    class IMAXHall
    class VIPHall
    class FourDXHall
    class TheaterFactory {
        +createTheater(type, id, name, location) TheaterHall
    }

    TheaterHall <|-- StandardHall
    TheaterHall <|-- IMAXHall
    TheaterHall <|-- VIPHall
    TheaterHall <|-- FourDXHall
    TheaterFactory ..> TheaterHall : creates
```

### Runtime Walkthrough
1. Admin submits a form: Genre = `SCI_FI`, Title = *"Orbital Horizon"*.
2. `TicketBookingSystem` calls `MovieFactory.createMovie(MovieGenre.SCI_FI, ...)` and receives a configured `SciFiMovie` without knowing its concrete class.
3. Admin schedules it in a new `IMAX` hall -> `TheaterFactory.createTheater(TheaterType.IMAX, ...)` constructs an `IMAXHall` complete with laser-projection specs and a 10x14 curved seat layout.

---

## 3. State Pattern (Behavioral)

### Why We Used It
A cinema seat is never just a boolean `isBooked`. In real booking systems, a seat goes through **Available -> Held (timed lock for a user) -> Booked**, and illegal transitions (like holding an already-booked seat, or confirming a seat held by another user) must fail cleanly. The State pattern encapsulates each state's rules in its own class rather than scattering `if (status == ...)` checks everywhere.

### Key Classes (`com.cineverse.pattern.state`)
- `SeatState` (interface)
- `AvailableState`, `HeldState`, `BookedState`
- Context: `Seat` in `com.cineverse.model`

### Class Diagram

```mermaid
classDiagram
    class Seat {
        -String seatId
        -SeatState state
        -String heldBySessionId
        -Instant holdExpiresAt
        +hold(sessionId, ttlSeconds) void
        +release(sessionId) void
        +confirmBooking(sessionId) void
        +cancelBooking() void
        +setState(state) void
    }
    class SeatState {
        <<interface>>
        +getStateName() String
        +hold(seat, sessionId, ttlSeconds) void
        +release(seat, sessionId) void
        +confirmBooking(seat, sessionId) void
        +cancelBooking(seat) void
    }
    class AvailableState
    class HeldState
    class BookedState

    Seat o--> SeatState
    SeatState <|.. AvailableState
    SeatState <|.. HeldState
    SeatState <|.. BookedState
```

### Runtime Walkthrough
1. User A clicks seat `C5` (`AvailableState`). `AvailableState.hold()` locks `C5` to Session A for 300 seconds and switches `C5` to `HeldState`.
2. User B tries to click `C5`. `HeldState.hold()` checks expiration, sees Session A's lock is still active, and throws a clear conflict error.
3. User A completes checkout -> `HeldState.confirmBooking()` transitions `C5` to `BookedState`.

---

## 4. Strategy Pattern (Behavioral)

### Why We Used It
Cinema ticket pricing changes constantly (matinee discounts, weekend surge, student IDs, loyalty tiers), and customers choose between multiple payment methods. Strategy lets `TicketBookingSystem` swap pricing or payment algorithms dynamically without modifying booking core code (Open/Closed Principle).

### Key Classes (`com.cineverse.pattern.strategy`)
- **Pricing**: `PricingStrategy` interface + `StandardPricingStrategy`, `MatineePricingStrategy`, `WeekendSurgePricingStrategy`, `StudentDiscountStrategy`, `LoyaltyPricingStrategy`.
- **Payment**: `PaymentStrategy` interface + `CreditCardPayment`, `MobileWalletPayment`, `GiftCardPayment`.

### Class Diagram

```mermaid
classDiagram
    class PricingStrategy {
        <<interface>>
        +getStrategyName() String
        +calculateSeatPrice(baseMoviePrice, hallMultiplier, seatTier) double
    }
    class StandardPricingStrategy
    class MatineePricingStrategy
    class WeekendSurgePricingStrategy
    class StudentDiscountStrategy
    class LoyaltyPricingStrategy

    PricingStrategy <|.. StandardPricingStrategy
    PricingStrategy <|.. MatineePricingStrategy
    PricingStrategy <|.. WeekendSurgePricingStrategy
    PricingStrategy <|.. StudentDiscountStrategy
    PricingStrategy <|.. LoyaltyPricingStrategy

    class PaymentStrategy {
        <<interface>>
        +getMethodName() String
        +pay(amount, customerName) PaymentReceipt
    }
    class CreditCardPayment
    class MobileWalletPayment
    class GiftCardPayment

    PaymentStrategy <|.. CreditCardPayment
    PaymentStrategy <|.. MobileWalletPayment
    PaymentStrategy <|.. GiftCardPayment
```

### Runtime Walkthrough
1. User toggles "Student Discount" in the UI checkout bar -> backend injects `StudentDiscountStrategy` and recalculates ticket prices instantly.
2. User picks "Mobile Wallet" -> `MobileWalletPayment.pay(total, userName)` validates the wallet phone/token and returns an immutable `PaymentReceipt`.

---

## 5. Decorator Pattern (Structural)

### Why We Used It
A customer can combine any ticket with Popcorn Combo, 3D Glasses, VIP Lounge Access, Ticket Insurance, and a Collectible Poster — creating $2^5 = 32$ possible combinations. Creating subclasses like `IMAXPopcornThreeDVipTicket` is unmaintainable. Decorator lets us wrap a `BaseMovieTicket` with any combination of add-ons at runtime.

### Key Classes (`com.cineverse.pattern.decorator`)
- `TicketComponent` (interface: `getDescription()`, `getCost()`)
- `BaseMovieTicket` (concrete component)
- `TicketDecorator` (abstract base decorator)
- `PopcornComboDecorator`, `ThreeDGlassesDecorator`, `VipLoungeDecorator`, `TicketInsuranceDecorator`, `CollectiblePosterDecorator`

### Class Diagram

```mermaid
classDiagram
    class TicketComponent {
        <<interface>>
        +getDescription() String
        +getCost() double
    }
    class BaseMovieTicket {
        -String movieTitle
        -String seatLabel
        -double basePrice
        +getDescription() String
        +getCost() double
    }
    class TicketDecorator {
        <<abstract>>
        #TicketComponent wrappedTicket
        +getDescription() String
        +getCost() double
    }
    class PopcornComboDecorator
    class ThreeDGlassesDecorator
    class VipLoungeDecorator
    class TicketInsuranceDecorator
    class CollectiblePosterDecorator

    TicketComponent <|.. BaseMovieTicket
    TicketComponent <|.. TicketDecorator
    TicketDecorator o--> TicketComponent : wraps
    TicketDecorator <|-- PopcornComboDecorator
    TicketDecorator <|-- ThreeDGlassesDecorator
    TicketDecorator <|-- VipLoungeDecorator
    TicketDecorator <|-- TicketInsuranceDecorator
    TicketDecorator <|-- CollectiblePosterDecorator
```

### Runtime Walkthrough
```java
TicketComponent ticket = new BaseMovieTicket("Orbital Horizon", "IMAX C5", 18.00);
ticket = new PopcornComboDecorator(ticket);      // +$7.50
ticket = new ThreeDGlassesDecorator(ticket);     // +$3.00
ticket = new TicketInsuranceDecorator(ticket);   // +$2.00
// ticket.getCost() -> 30.50
// ticket.getDescription() -> "Orbital Horizon (IMAX C5) + Large Popcorn & Soda + RealD 3D Glasses + Ticket Cancellation Insurance"
```

---

## 6. Observer Pattern (Behavioral)

### Why We Used It
When a seat is held, booked, or cancelled, multiple independent reactions must happen:
1. Connected browser tabs need live seat-map updates (`LiveSeatBroadcastObserver`).
2. Users on the showtime's waitlist should be notified when seats open up (`WaitlistNotificationObserver`).
3. Analytics counters and audit logs need to record the event (`AnalyticsAuditObserver`).

Observer decouples `TicketBookingSystem` from all downstream subscribers so new observers can be added without editing booking logic.

### Key Classes (`com.cineverse.pattern.observer`)
- `BookingEventManager` (Subject)
- `BookingObserver` (Observer interface)
- `BookingEvent` & `BookingEventType`
- `LiveSeatBroadcastObserver`, `WaitlistNotificationObserver`, `AnalyticsAuditObserver`

### Class Diagram

```mermaid
classDiagram
    class BookingEventManager {
        -List~BookingObserver~ observers
        +subscribe(observer) void
        +unsubscribe(observer) void
        +notifyObservers(event) void
    }
    class BookingObserver {
        <<interface>>
        +onBookingEvent(event) void
    }
    class LiveSeatBroadcastObserver
    class WaitlistNotificationObserver
    class AnalyticsAuditObserver

    BookingEventManager o--> BookingObserver : notifies
    BookingObserver <|.. LiveSeatBroadcastObserver
    BookingObserver <|.. WaitlistNotificationObserver
    BookingObserver <|.. AnalyticsAuditObserver
```

### Runtime Walkthrough
1. User A cancels Booking `#BK-1042`.
2. Seats transition from `BookedState` back to `AvailableState`.
3. `TicketBookingSystem` calls `eventManager.notifyObservers(new BookingEvent(BOOKING_CANCELLED, ...))`.
4. `LiveSeatBroadcastObserver` pushes an SSE event to open browsers; `WaitlistNotificationObserver` alerts queued users; `AnalyticsAuditObserver` updates cancellation metrics.

---

## 7. Builder Pattern (Creational)

### Why We Used It
A confirmed `Booking` aggregates many fields: booking ID, user session, showtime, held seat list, decorated `TicketComponent` items, applied `PricingStrategy`, `PaymentReceipt`, timestamp, and status. A telescoping constructor with 8+ parameters is error-prone and hard to read. `BookingBuilder` constructs an immutable, validated `Booking` cleanly step by step.

### Key Classes (`com.cineverse.pattern.builder`, `com.cineverse.model`)
- `BookingBuilder`
- `Booking`

### Class Diagram

```mermaid
classDiagram
    class BookingBuilder {
        -String bookingId
        -String sessionId
        -Showtime showtime
        -List~TicketComponent~ tickets
        -PricingStrategy pricingStrategy
        -PaymentReceipt paymentReceipt
        +forSession(sessionId) BookingBuilder
        +forShowtime(showtime) BookingBuilder
        +withTickets(tickets) BookingBuilder
        +withPricingStrategy(strategy) BookingBuilder
        +withPaymentReceipt(receipt) BookingBuilder
        +build() Booking
    }
    class Booking {
        -String bookingId
        -String sessionId
        -Showtime showtime
        -List~TicketComponent~ tickets
        -double totalAmount
        -PaymentReceipt paymentReceipt
        -BookingStatus status
    }

    BookingBuilder ..> Booking : builds & validates
```

### Runtime Walkthrough
```java
Booking booking = new BookingBuilder()
        .forSession(session.getSessionId())
        .forShowtime(showtime)
        .withTickets(decoratedTickets)
        .withPricingStrategy(pricingStrategy)
        .withPaymentReceipt(receipt)
        .build();
```
If required parts (e.g., empty ticket list or missing `PaymentReceipt`) are omitted, `build()` fails fast with a descriptive `IllegalStateException`.
