# 04 — Team Roadmap & Task Split

Because every student is evaluated **individually** during the oral defense (*"مدى فهمه للأجزاء التي قام بتنفيذها ومساهمته في المناقشة"*), work is divided so **every team member owns real Java code, 1–2 Design Patterns, unit tests, and UI integration** — never "docs only" or "UI only".

---

## 1. Phase-by-Phase Delivery Plan

| Phase | Milestone | Key Deliverables | Exit Criteria |
|-------|-----------|------------------|---------------|
| **Phase 0 (Done)** | **Repo & Cross-IDE Foundation** | `pom.xml`, `nbactions.xml`, `mvnw`, package skeleton, `CineVerseServer`, Phase 0 Web UI, `SmokeTest`, `docs/` | `./mvnw test` passes, `/api/health` returns `200 OK`, clean `main` commit |
| **Phase 1 (Done)** | **Factories, Models & Singletons** | `MovieFactory` (5 genres), `TheaterFactory` (4 hall formats), `Showtime`, `Seat`, `UserPreferences`, `TicketBookingSystem`, `SessionManager`, `SeedDataLoader` | JUnit tests verify Factory outputs, Singleton identity/thread-safety, and preference matching |
| **Phase 2 (Done)** | **State, Strategy, Decorator & Builder** | `SeatState` (`Available`, `Held`, `Booked`), `PricingStrategy` (5), `PaymentStrategy` (3), `TicketDecorator` (5 add-ons), `BookingBuilder` | JUnit tests verify timed seat locks, double-booking rejection, pricing/decorator math, and builder validation |
| **Phase 3 (Done)** | **Observer & Pattern Trace** | `BookingEventManager`, `LiveSeatBroadcastObserver`, `WaitlistNotificationObserver`, `AnalyticsAuditObserver`, `PatternTraceLogger` | Events fire on hold/release/book/cancel; Pattern Trace records live pattern calls |
| **Phase 4 (Done)** | **REST API & Full Modern Web GUI** | Complete JSON REST + SSE endpoints in `CineVerseServer`; full Cinema Web UI (Catalog, Recommendations, Interactive Seat Map, Checkout Drawer, My Bookings, Admin Panel, Live Pattern Inspector) | End-to-end flow works in browser across 2 tabs with zero console errors |
| **Phase 5 (Done)** | **Polish, NetBeans Export & Defense Prep** | Full Javadoc & `[Pattern: ...]` inline comments, >85% pattern test pass, NetBeans ZIP export test, and oral-defense rehearsal | Clean `File -> Export Project -> To ZIP...` from NetBeans compiles & runs on a fresh folder |

---

## 2. Balanced Team Ownership Plans (3, 4, or 5 Students)

### Option A: 4-Student Team (Recommended Sweet Spot)

| Member | Primary Ownership | Design Patterns Owned | UI / API Slice |
|--------|-------------------|-----------------------|----------------|
| **Student 1 (Lead / Core Engine)** | `TicketBookingSystem`, `Showtime`, `Seat`, `SeatState` (`Available`, `Held`, `Booked`), `SeedDataLoader` | **Singleton (#1)** + **State** | Seat-hold/release REST endpoints & concurrency tests |
| **Student 2 (Catalog & Formats)** | `Movie` hierarchy, `MovieFactory`, `TheaterHall` hierarchy, `TheaterFactory`, `BookingBuilder`, `Booking` | **Factory Method (#1 & #2)** + **Builder** | Movies/Theaters/Showtimes API + Admin creation modal |
| **Student 3 (Pricing & Experience)** | `PricingStrategy` (5), `PaymentStrategy` (3), `TicketComponent` & `TicketDecorator` (5 add-ons), `PaymentReceipt` | **Strategy** + **Decorator** | Checkout pricing preview, add-on selector & receipt UI |
| **Student 4 (Sessions, Events & UI)** | `SessionManager`, `UserPreferences`, `BookingEventManager` + 3 Observers, `PatternTraceLogger`, SSE stream & Web UI shell | **Singleton (#2)** + **Observer** | Preferences/Recommendations UI, live SSE seat sync & Pattern Trace drawer |

### Option B: 3-Student Team

| Member | Primary Ownership | Design Patterns Owned |
|--------|-------------------|-----------------------|
| **Student 1** | `TicketBookingSystem`, `Showtime`, `Seat`, `SeatState` (`Available`, `Held`, `Booked`), `BookingBuilder` | **Singleton (#1)** + **State** + **Builder** |
| **Student 2** | `MovieFactory`, `TheaterFactory`, `PricingStrategy`, `PaymentStrategy`, `TicketDecorator` | **Factory Method (x2)** + **Strategy** + **Decorator** |
| **Student 3** | `SessionManager`, `UserPreferences`, `BookingEventManager` (+3 Observers), `CineVerseServer` REST/SSE & Web UI | **Singleton (#2)** + **Observer** |

### Option C: 5-Student Team (Active CineVerse Allocation)

Every team member owns **2 GoF pattern implementations**, dedicated **JUnit 5 unit tests**, **REST API routes**, and a **Web UI ES module** so individual oral-defense ownership is completely balanced:

| Member (GitHub) | Primary Ownership | Design Patterns Owned | UI / API Slice |
|-----------------|-------------------|-----------------------|----------------|
| **`@zAyman01` (Tech Lead)** | `TicketBookingSystem`, `SeatTier`, `Seat`, `Showtime`, `SeatState` (`Available`, `Held`, `Booked`), `JsonUtil`, `PatternTraceLogger` | **Singleton (#1)** + **State** | Modular REST router & seat-lock endpoints; Web UI app shell & interactive Seat Map; PR review/approval & final NetBeans ZIP export sign-off |
| **`@AyAt343`** | `Movie` hierarchy, `MovieFactory` (5 genres), `TheaterHall` hierarchy, `TheaterFactory` (4 hall formats), `SeedDataLoader` | **Factory Method (#1 & #2)** | Catalog & Admin REST endpoints (`/api/movies`, `/api/theaters`, `/api/showtimes`); Web UI catalog, filters & Admin modal |
| **`@HabibaSayed26`** | `PricingStrategy` (5 rules), `PaymentStrategy` (3 methods), `PaymentReceipt` | **Strategy (#1 & #2)** | Pricing preview & payment options REST endpoints (`/api/pricing/preview`, `/api/payment-methods`); Web UI pricing selector, payment form & receipt display |
| **`@Fatmarashedy186`** | `TicketComponent`, `BaseMovieTicket`, `TicketDecorator` (5 add-ons), `BookingBuilder`, `BookingStatus`, immutable `Booking` | **Decorator** + **Builder** | Bookings & cancellation REST endpoints (`/api/bookings`, `/api/bookings/{id}/cancel`); Web UI add-on customizer, printable ticket & My Bookings view |
| **`@engm7693-glitch`** | `SessionManager`, `User`, `UserSession`, `UserPreferences`, `BookingEventManager`, `BookingEvent`, `BookingObserver` (3 observers) | **Singleton (#2)** + **Observer** | Session, preferences, waitlist, analytics & SSE REST endpoints (`/api/session`, `/api/events`, `/api/traces`); Web UI preferences/recommendations, multi-tab SSE sync & Live Pattern Trace drawer |

---

## 3. Code Quality & Commenting Rules (Required for Grading)

Every teammate must follow these conventions before merging a PR:
1. **Javadoc on every public class and method** explaining *purpose* and *contract*.
2. **Explicit pattern tag comments** on every class implementing a GoF role, e.g.:
   ```java
   // [Pattern: State - ConcreteState] HELD: release moves the seat to AVAILABLE, confirm to BOOKED.
   ```
3. **Unit tests per pattern**: Every pattern package (`state`, `strategy`, `decorator`, `observer`, `builder`, `movie`, `theater`, `service`) must have a dedicated `*Test.java` class in `src/test/java/com/cineverse/`.
4. **No business logic in JS**: All price math, state transitions, and validation happen in Java and are returned via JSON.
