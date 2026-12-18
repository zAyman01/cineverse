# 05 — IDE Setup, Git Workflow & NetBeans ZIP Export Guide

CineVerse is structured as a **standard Maven project** (`pom.xml`) so teammates can freely use **IntelliJ IDEA** or **Apache NetBeans** on the exact same repository with zero project-file conflicts.

---

## 1. Prerequisites (Every Teammate)

- **JDK 17 or newer** (JDK 17, 21, or 25 all work because `pom.xml` sets `<maven.compiler.release>17</maven.compiler.release>`).
- **Git** (`git --version`).
- **No global Maven installation needed** — the repository includes the Maven Wrapper (`mvnw` / `mvnw.cmd`).

---

## 2. Running in IntelliJ IDEA

1. Open IntelliJ IDEA -> **File -> Open...**
2. Select `cineverse/pom.xml` -> click **Open as Project** (do *not* open as a plain folder without importing Maven).
3. Wait for Maven sync to finish downloading `gson`, `javafx-web` and `junit-jupiter`.
4. Verify SDK: **File -> Project Structure -> Project -> SDK** = JDK 17 (or 21/25), **Language level** = 17.
5. **Run app**: Right-click `src/main/java/com/cineverse/Main.java` -> **Run 'Main.main()'**. The CineVerse window opens.
6. **Run tests**: Right-click `src/test/java` -> **Run 'All Tests'**.

---

## 3. Running in Apache NetBeans (Teammates)

1. Open Apache NetBeans -> **File -> Open Project...**
2. Navigate to the `cineverse` folder (it shows the Maven `M` icon automatically). Click **Open Project**.
3. Wait for NetBeans to resolve dependencies (right-click project -> **Build with Dependencies** on first open if prompted).
4. **Check JDK**: Right-click project -> **Properties -> Build -> Compile -> Java Platform** -> ensure JDK 17+.
5. **Run app**: Press **F6** (or click the green **Run Project** button). NetBeans reads `nbactions.xml` automatically and launches `com.cineverse.Main`.
6. **Run tests**: Press **Alt + F6** (or right-click project -> **Test**).

> **Important:** NetBeans may generate a local `nb-configuration.xml` on your PC. It is already listed in `.gitignore` so it will never clutter Git commits. Do **not** delete `nbactions.xml` — that file is intentionally tracked for all NetBeans teammates.

---

## 4. Command Line (Maven Wrapper)

From the `cineverse` root folder:

```powershell
# Run all JUnit 5 tests
.\mvnw.cmd test

# Compile and run the application
.\mvnw.cmd compile exec:java

# Use a fixed port and start only the server, without the window
.\mvnw.cmd compile exec:java "-Dexec.args=--port 9090 --no-window"
```

*(On macOS/Linux/Git Bash, replace `.\mvnw.cmd` with `./mvnw`.)*

---

## 5. Git & GitHub Team Workflow

Keep `main` always buildable and runnable!

1. **Always pull before starting new work**:
   ```bash
   git checkout main
   git pull origin main
   ```
2. **Create a feature branch per task**:
   ```bash
   git checkout -b feature/ahmed-seat-state
   ```
3. **Use clear commit messages**:
   - `feat(state): implement AvailableState, HeldState, and BookedState`
   - `test(decorator): add unit tests for stacked ticket add-ons`
   - `docs(patterns): update Builder sequence details`
4. **Verify tests pass before pushing**:
   ```powershell
   .\mvnw.cmd test
   git push -u origin feature/ahmed-seat-state
   ```
5. **Open a Pull Request -> merge to `main`** after at least one teammate reviews.

---

## 6. Final Submission: Exporting from Apache NetBeans

The assignment requires: *"تسليم فولدر الكود كاملًا بعد عمل Export من NetBeans."*

Before the deadline:
1. Pull the final tested `main` branch.
2. Open the project in **Apache NetBeans** and run **Clean and Build** (`Shift + F11`) and **Test** (`Alt + F6`) to confirm 100% pass.
3. Click **File -> Export Project -> To ZIP...**
4. Choose the output `.zip` path (e.g., `CineVerse-TeamName.zip`).
5. **Verification check**: Extract that ZIP into a brand-new folder on another machine (or Desktop), open it in NetBeans, and press **F6** to verify it runs cleanly with all `docs/` and tests intact.
