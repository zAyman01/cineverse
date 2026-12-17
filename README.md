# CineVerse — Smart Movie Ticket Booking & Theater Management System

> **Idea #10 Upgraded** | **7 GoF Design Patterns** (2 Mandatory + 5 Supporting) | **Java 17+ & Maven** | **Modern Web GUI** | **IntelliJ IDEA & Apache NetBeans Ready**

CineVerse upgrades the classic **Movie Ticket Booking System** into a production-inspired cinema platform featuring multi-format theaters (Standard, IMAX, VIP, 4DX), personalized recommendations, timed seat locking to prevent double-booking, dynamic pricing & payment strategies, recursive ticket add-ons, real-time seat synchronization, and a built-in **"Under the hood" panel** that shows live design pattern calls during project demos and the oral defense.

---

## Design Patterns Overview (7 Patterns)

| # | Pattern | Category | Requirement | CineVerse Role | Package |
|---|---------|----------|-------------|----------------|---------|
| 1 | **Singleton** | Creational | **Mandatory (x2)** | `TicketBookingSystem` (central booking engine) & `SessionManager` (sessions, preferences, recommendations) | `com.cineverse.service` |
| 2 | **Factory Method** | Creational | **Mandatory (x2)** | `MovieFactory` (Action, Comedy, Drama, Sci-Fi, Animation) & `TheaterFactory` (Standard, IMAX, VIP, 4DX) | `com.cineverse.model.movie`, `com.cineverse.model.theater` |
| 3 | **State** | Behavioral | Added | `SeatState` (`AvailableState`, `HeldState`, `BookedState`) enforcing timed seat locks | `com.cineverse.pattern.state` |
| 4 | **Strategy** | Behavioral | Added | Interchangeable `PricingStrategy` (Standard, Matinee, Weekend Surge, Student, Loyalty) & `PaymentStrategy` | `com.cineverse.pattern.strategy` |
| 5 | **Decorator** | Structural | Added | Recursive `TicketComponent` add-ons (Popcorn, 3D, VIP, Premium Seat, Snack) | `com.cineverse.pattern.decorator` |
| 6 | **Observer** | Behavioral | Added | `BookingEventManager` pushing real-time seat changes, waitlist alerts & audit analytics | `com.cineverse.pattern.observer` |
| 7 | **Builder** | Creational | Added | `BookingBuilder` for fluent, step-by-step validated `Booking` assembly | `com.cineverse.pattern.builder` |

---

## Quick Start

### Option A: IntelliJ IDEA
1. Choose **File -> Open...** and select `pom.xml` (choose **Open as Project**).
2. Ensure **Project SDK** is **JDK 17 or newer** (`File -> Project Structure -> Project`).
3. Run `src/main/java/com/cineverse/Main.java`.
4. Open `http://localhost:8080` (auto-opens in your browser).

### Option B: Apache NetBeans (Also Used for Final ZIP Export)
1. Choose **File -> Open Project...** and select the `cineverse` folder (recognized automatically as a Maven project).
2. Press **F6** (or click **Run Project**) — `nbactions.xml` is preconfigured to launch `com.cineverse.Main`.
3. Press **Alt + F6** (or right-click -> **Test**) to run the JUnit 5 test suite.
4. For final submission: **File -> Export Project -> To ZIP...**

### Option C: Command Line (Maven Wrapper)
```powershell
# Windows PowerShell / CMD
.\mvnw.cmd test
.\mvnw.cmd compile exec:java
```
```bash
# macOS / Linux / Git Bash
./mvnw test
./mvnw compile exec:java
```
Optional CLI flags:
- `--port 9090` — run on a custom port (default: `8080`)
- `--no-browser` — start server without auto-opening the browser

---

## Repository Structure

```text
cineverse/
├── pom.xml                          # Maven build (Java 17 target, Gson, JUnit 5)
├── nbactions.xml                    # Preconfigured NetBeans Run/Debug/Profile actions
├── mvnw / mvnw.cmd                  # Maven Wrapper scripts
├── .gitignore / .gitattributes      # Cross-IDE & OS ignore + line-ending rules
├── docs/                            # Complete project & academic documentation
│   ├── 01-project-vision-and-requirements.md
│   ├── 02-architecture-and-tech-stack.md
│   ├── 03-design-patterns-blueprint.md
│   ├── 04-team-roadmap-and-task-split.md
│   ├── 05-ide-and-git-guide.md
│   └── 06-defense-prep-qa.md
└── src/
    ├── main/
    │   ├── java/com/cineverse/
    │   │   ├── Main.java            # Application bootstrap & CLI flags
    │   │   ├── api/                 # REST API, one handler class per subject
    │   │   ├── catalog/             # Movies, halls & showtimes store
    │   │   ├── model/               # Core entities, MovieFactory & TheaterFactory
    │   │   ├── pattern/             # State, Strategy, Decorator, Observer, Builder
    │   │   ├── service/             # Business rules: TicketBookingSystem, SessionManager, BookingService, PricingService
    │   │   ├── server/              # Embedded JDK HttpServer and static file handler
    │   │   └── util/                # Validate, Money, JsonUtil, PatternTraceLogger, SeedDataLoader
    │   └── resources/web/           # Offline web UI: 3 pages, 1 stylesheet, small JS modules
    └── test/java/com/cineverse/     # JUnit 5 smoke, pattern, and integration tests
```

---

## How to Read the Code

Follow one purchase from the click to the booking:

1. `resources/web/js/seatMap.js`: a click on a seat sends `POST /api/seats/hold`.
2. `api/SeatApiHandler`: reads the request and calls the booking system.
3. `service/TicketBookingSystem`: locks the showtime, then changes the seats.
4. `model/Seat` and `pattern/state`: decide whether the seat may be held.
5. `service/PricingService`, `pattern/strategy` and `pattern/decorator`: calculate the price with the chosen price type and extras.
6. `pattern/builder/BookingBuilder`: creates the booking after the payment method is chosen.
7. `pattern/observer`: tells open pages, the waitlist and the totals what happened.

Every class that belongs to a design pattern has a `// [Pattern: ...]` comment, and every package has a `package-info.java` that explains its classes.

---

## Documentation Index

| Document | Audience | What It Covers |
|----------|----------|----------------|
| [01 — Project Vision & Requirements](docs/01-project-vision-and-requirements.md) | Team & Evaluators | Assignment checklist, upgraded CineVerse features, functional/non-functional specs |
| [02 — Architecture & Tech Stack](docs/02-architecture-and-tech-stack.md) | Developers & Evaluators | Layered diagram, why Web GUI over Swing, package layout, REST/SSE API reference |
| [03 — Design Patterns Blueprint](docs/03-design-patterns-blueprint.md) | Team & Evaluators | Full breakdown of all 7 patterns, Mermaid class diagrams, and runtime walkthroughs |
| [04 — Team Roadmap & Task Split](docs/04-team-roadmap-and-task-split.md) | Team | Phase 0–5 schedule + balanced 3, 4, and 5-student ownership plans |
| [05 — IDE & Git Guide](docs/05-ide-and-git-guide.md) | Team | IntelliJ IDEA, Apache NetBeans, Git branch workflow, and NetBeans ZIP export |
| [06 — Oral Defense Prep Q&A](docs/06-defense-prep-qa.md) | Team | 12 likely professor/TA questions with crisp, code-grounded answers |
