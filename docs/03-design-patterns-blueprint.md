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
- **`SessionManager`**: Customer session state, active `UserPreferences`, and recommendations must remain consistent across every UI screen and API endpoint.

### Key Classes (`com.cineverse.service`)
- `TicketBookingSystem` — Private constructor, `getInstance()`, static holder class, and seat operations synchronized on the showtime.
- `SessionManager` — Private constructor, `getInstance()`, manages `UserSession`, `UserPreferences`, and recommended showtimes.

### Class Diagram

```mermaid
classDiagram
    class TicketBookingSystem {
        -Catalog catalog
        -Map~String, BookingConfirmation~ bookings
        -TicketBookingSystem()
        +getInstance() TicketBookingSystem
        +holdSeats(showtimeId, sessionId, seatIds) List~SeatView~
        +releaseSeats(showtimeId, sessionId, seatIds) List~SeatView~
        +previewPrice(showtimeId, seatIds, pricingStrategy, addOnKeys) PriceQuote
        +confirmBooking(showtimeId, sessionId, customerName, seatIds, pricingStrategy, addOnKeys, paymentStrategy) BookingConfirmation
        +cancelBooking(bookingId) BookingConfirmation
        +joinWaitlist(showtimeId, sessionId) boolean
    }

    class SessionManager {
        -Map~String, UserSession~ sessions
        -SessionManager()
        +getInstance() SessionManager
        +createOrGetSession(sessionId, userName) UserSession
        +updatePreferences(sessionId, prefs) void
        +getRecommendedShowtimes(sessionId) List~Showtime~
    }
```

### Runtime Walkthrough
1. `TicketBookingSystem.getInstance()` loads the initial movies, halls, and showtimes from `SeedDataLoader.load()` the first time it is called.
2. When a browser tab connects, `SessionApiHandler` asks `SessionManager.getInstance()` for the user's `UserSession` and `UserPreferences`.
3. Concurrent seat-hold requests route through `TicketBookingSystem.getInstance()`, ensuring thread-safe locking on the target `Showtime`.

---

## 2. Factory Method Pattern (Mandatory x2)

### Why We Used It
- **`MovieFactory`**: Different genres (`ACTION`, `COMEDY`, `DRAMA`, `SCI_FI`, `ANIMATION`) carry distinct defaults (e.g., IMAX affinity, family flags, genre surcharge, age rating guidance). Putting `new ActionMovie(...)` inside UI or service code tightly couples callers to concrete subclasses.
- **`TheaterFactory`**: Creating a `StandardHall`, `IMAXHall`, `VIPHall`, or `FourDXHall` requires different row/column seat grids, price multipliers, and screen specs. `TheaterFactory` centralizes that construction behind one clean API.

### Key Classes (`com.cineverse.model.movie`, `com.cineverse.model.theater`)
- `Movie` (abstract), `MovieGenre` (enum), `ActionMovie`, `ComedyMovie`, `DramaMovie`, `SciFiMovie`, `AnimationMovie`, `MovieFactory`.
- `TheaterHall` (abstract), `TheaterType` (enum), `StandardHall`, `IMAXHall`, `VIPHall`, `FourDXHall`, `TheaterFactory`.

### Class Diagram

```mermaid
classDiagram
    class Movie {
        <<abstract>>
        -String id
        -String title
        -int durationMinutes
        -String ageRating
        -double basePrice
        -double genreSurcharge
        +getGenre() MovieGenre
        +getGenreSurcharge() double
        +getPriceWithSurcharge() double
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
        -String id
        -String name
        -String location
        +getTheaterType() TheaterType
        +getPriceMultiplier() double
        +getRowCount() int
        +getSeatsPerRow() int
        +getScreenSpec() String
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
2. `MovieApiHandler` calls `MovieFactory.createMovie(MovieGenre.SCI_FI, ...)` and receives a configured `SciFiMovie` without knowing its concrete class.
3. Admin schedules it in a new `IMAX` hall -> `TheaterFactory.createTheater(TheaterType.IMAX, ...)` constructs an `IMAXHall` with its screen spec and a 10x14 seat layout.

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
        +changeState(newState, reason) void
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
2. User B tries to click `C5`. `Seat` first clears a hold that ran out. Session A's hold is still active, so `HeldState.hold()` throws a clear conflict error.
3. User A completes checkout -> `HeldState.confirmBooking()` transitions `C5` to `BookedState`.

---

## 4. Strategy Pattern (Behavioral)

### Why We Used It
Cinema ticket pricing changes constantly (matinee discounts, weekend surge, student IDs, loyalty tiers), and customers choose between multiple payment methods. Strategy lets `TicketBookingSystem` swap pricing or payment algorithms dynamically without modifying booking core code (Open/Closed Principle).

### Key Classes (`com.cineverse.pattern.strategy`)
- **Pricing**: `PricingStrategy` interface, `AbstractPricingStrategy` (shared checks, rounding and tracing) + `StandardPricingStrategy`, `MatineePricingStrategy`, `WeekendSurgePricingStrategy`, `StudentDiscountStrategy`, `LoyaltyPricingStrategy`.
- **Payment**: `PaymentStrategy` interface, `AbstractPaymentStrategy` (shared checks, masking and receipts) + `CreditCardPayment`, `MobileWalletPayment`, `GiftCardPayment`.

### Class Diagram

```mermaid
classDiagram
    class PricingStrategy {
        <<interface>>
        +getStrategyName() String
        +getDescription() String
        +calculateSeatPrice(baseMoviePrice, hallMultiplier, seatTier) double
    }
    class AbstractPricingStrategy {
        <<abstract>>
        #applyRule(regularPrice) double*
    }
    class StandardPricingStrategy
    class MatineePricingStrategy
    class WeekendSurgePricingStrategy
    class StudentDiscountStrategy
    class LoyaltyPricingStrategy

    PricingStrategy <|.. AbstractPricingStrategy
    AbstractPricingStrategy <|-- StandardPricingStrategy
    AbstractPricingStrategy <|-- MatineePricingStrategy
    AbstractPricingStrategy <|-- WeekendSurgePricingStrategy
    AbstractPricingStrategy <|-- StudentDiscountStrategy
    AbstractPricingStrategy <|-- LoyaltyPricingStrategy

    class PaymentStrategy {
        <<interface>>
        +getMethodName() String
        +pay(amount, customerName) PaymentReceipt
    }
    class AbstractPaymentStrategy {
        <<abstract>>
        #charge(amount) void
    }
    class CreditCardPayment
    class MobileWalletPayment
    class GiftCardPayment

    PaymentStrategy <|.. AbstractPaymentStrategy
    AbstractPaymentStrategy <|-- CreditCardPayment
    AbstractPaymentStrategy <|-- MobileWalletPayment
    AbstractPaymentStrategy <|-- GiftCardPayment
```

### Runtime Walkthrough
1. User chooses the student price in the order panel -> `PricingService` uses `StudentDiscountStrategy` and the server returns the new price.
2. User picks "Mobile Wallet" -> `MobileWalletPayment.pay(total, userName)` validates the customer and amount and returns an immutable `PaymentReceipt`.

---

## 5. Decorator Pattern (Structural)

### Why We Used It
A customer can combine any ticket with Popcorn, 3D, VIP, Premium Seat, and Snack — creating $2^5 = 32$ possible combinations. Creating subclasses like `IMAXPopcornThreeDVipTicket` is unmaintainable. Decorator lets us wrap a `BaseMovieTicket` with any combination of add-ons at runtime.

### Key Classes (`com.cineverse.pattern.decorator`)
- `TicketComponent` (interface: `getDescription()`, `getPrice()`)
- `BaseMovieTicket` (concrete component)
- `TicketDecorator` (abstract base decorator)
- `PopcornAddon`, `ThreeDAddon`, `VipAddon`, `PremiumSeatAddon`, `SnackAddon`
- `AddOn` (enum that maps each REST API key to its decorator) and `GroupTicket` (all tickets of one order as a single component)

### Class Diagram

```mermaid
classDiagram
    class TicketComponent {
        <<interface>>
        +getDescription() String
        +getPrice() double
    }
    class BaseMovieTicket {
        -String movieName
        -String seatNumber
        -double basePrice
        +getDescription() String
        +getPrice() double
    }
    class TicketDecorator {
        <<abstract>>
        #TicketComponent ticket
        +getDescription() String
        +getPrice() double
    }
    class PopcornAddon
    class ThreeDAddon
    class VipAddon
    class PremiumSeatAddon
    class SnackAddon

    TicketComponent <|.. BaseMovieTicket
    TicketComponent <|.. TicketDecorator
    TicketDecorator o--> TicketComponent : wraps
    TicketDecorator <|-- PopcornAddon
    TicketDecorator <|-- ThreeDAddon
    TicketDecorator <|-- VipAddon
    TicketDecorator <|-- PremiumSeatAddon
    TicketDecorator <|-- SnackAddon
```

### Runtime Walkthrough
```java
TicketComponent ticket = new BaseMovieTicket("Orbital Horizon", "C5", 200.00);
ticket = new PopcornAddon(ticket);   // +50 EGP
ticket = new ThreeDAddon(ticket);    // +30 EGP
ticket = new SnackAddon(ticket);     // +40 EGP
// ticket.getPrice() -> 320.00
// ticket.getDescription() ends with " + Popcorn + 3D + Snack"
```

---

## 6. Observer Pattern (Behavioral)

### Why We Used It
When a seat is held, booked, or cancelled, multiple independent reactions must happen:
1. Connected browser tabs need live seat-map updates (`LiveSeatBroadcastObserver`).
2. Sessions on the showtime's waitlist should be notified when seats open up (`WaitlistNotificationObserver`).
3. Analytics counters need to record the event (`AnalyticsAuditObserver`).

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
1. User A cancels a paid booking.
2. Seats transition from `BookedState` back to `AvailableState`.
3. `TicketBookingSystem` calls `eventManager.notifyObservers(BookingEvent.of(BOOKING_CANCELLED, ...))`.
4. `LiveSeatBroadcastObserver` pushes an SSE event to open browsers; `WaitlistNotificationObserver` alerts queued users; `AnalyticsAuditObserver` updates cancellation metrics.

---

## 7. Builder Pattern (Creational)

### Why We Used It
A `Booking` combines a booking ID, customer name, decorated `TicketComponent`, payment method, and status. A constructor with that many parameters is error-prone and hard to read. `BookingBuilder` constructs an immutable, validated `Booking` cleanly step by step.

### Key Classes (`com.cineverse.pattern.builder`)
- `BookingBuilder`
- `Booking`
- `BookingStatus`

### Class Diagram

```mermaid
classDiagram
    class BookingBuilder {
        -String bookingId
        -String customerName
        -TicketComponent ticket
        -String paymentMethod
        -BookingStatus status
        +bookingId(bookingId) BookingBuilder
        +customerName(customerName) BookingBuilder
        +ticket(ticket) BookingBuilder
        +paymentMethod(paymentMethod) BookingBuilder
        +status(status) BookingBuilder
        +build() Booking
    }
    class Booking {
        -String bookingId
        -String customerName
        -TicketComponent ticket
        -String paymentMethod
        -BookingStatus status
        +getTotalPrice() double
        +confirm() Booking
        +cancel() Booking
        +withTicket(newTicket) Booking
    }

    BookingBuilder ..> Booking : builds & validates
```

### Runtime Walkthrough
```java
Booking booking = new BookingBuilder()
        .customerName("Mona")
        .ticket(decoratedTicket)
        .paymentMethod("Credit Card")
        .build();
```
If required parts (e.g., the ticket or customer name) are omitted, `build()` fails fast with a descriptive `IllegalStateException`.
