package com.cineverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cineverse.model.SeatTier;
import com.cineverse.model.Showtime;
import com.cineverse.model.User;
import com.cineverse.model.UserPreferences;
import com.cineverse.model.UserSession;
import com.cineverse.model.movie.Movie;
import com.cineverse.model.movie.MovieDetails;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterHall;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.util.PatternTraceLogger;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class SessionManagerTest {

    private final List<String> createdSessionIds = new ArrayList<>();

    private String newId() {
        String id = "test-" + UUID.randomUUID();
        createdSessionIds.add(id);
        return id;
    }

    @AfterEach
    void cleanupSessions() {
        SessionManager manager = SessionManager.getInstance();
        for (String id : createdSessionIds) {
            manager.removeSession(id);
        }
        createdSessionIds.clear();
        // Give back the live showtimes, because other test classes share this singleton.
        manager.setShowtimeSource(TicketBookingSystem.getInstance()::getShowtimes);
    }

    @Test
    void getInstanceAlwaysReturnsTheSameObject() {
        assertSame(SessionManager.getInstance(), SessionManager.getInstance());
    }

    @Test
    void createOrGetSessionReusesTheExistingSession() {
        SessionManager manager = SessionManager.getInstance();
        String id = newId();

        UserSession first = manager.createOrGetSession(id, "Mona");
        UserSession second = manager.createOrGetSession(" " + id + " ", "Someone Else");

        assertSame(first, second);
        assertEquals("Mona", second.getUser().name());
    }

    @Test
    void concurrentCreateOrGetSessionReturnsSameInstance() throws Exception {
        SessionManager manager = SessionManager.getInstance();
        String id = newId();
        int threads = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<UserSession>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                final String userName = "User-" + i;
                futures.add(pool.submit(() -> {
                    start.await();
                    return manager.createOrGetSession(id, userName);
                }));
            }
            start.countDown();

            UserSession first = futures.get(0).get();
            for (Future<UserSession> future : futures) {
                assertSame(first, future.get());
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void updatePreferencesStoresThemOnTheSession() {
        SessionManager manager = SessionManager.getInstance();
        String id = newId();
        manager.createOrGetSession(id, "Mona");

        manager.updatePreferences(id,
                new UserPreferences(Set.of(MovieGenre.SCI_FI), TheaterType.IMAX, SeatTier.VIP_RECLINER));

        UserPreferences saved = manager.requireSession(id).getPreferences();
        assertEquals(Set.of(MovieGenre.SCI_FI), saved.favoriteGenres());
        assertEquals(TheaterType.IMAX, saved.preferredTheaterType());
        assertEquals(SeatTier.VIP_RECLINER, saved.preferredSeatTier());
    }

    @Test
    void newSessionStartsWithEmptyPreferences() {
        SessionManager manager = SessionManager.getInstance();
        UserSession session = manager.createOrGetSession(newId(), "Mona");

        assertTrue(session.getPreferences().isEmpty());
    }

    @Test
    void findRemoveAndUnknownSessionBehavior() {
        SessionManager manager = SessionManager.getInstance();
        String id = newId();
        manager.createOrGetSession(id, "  Mona  ");

        assertTrue(manager.findSession(" " + id + " ").isPresent());
        assertEquals("Mona", manager.findSession(id).orElseThrow().getUser().name());
        assertTrue(manager.findSession(null).isEmpty());
        assertTrue(manager.findSession("  ").isEmpty());
        assertTrue(manager.findSession("does-not-exist").isEmpty());

        assertThrows(NoSuchElementException.class, () -> manager.requireSession("does-not-exist"));
        assertThrows(NoSuchElementException.class,
                () -> manager.updatePreferences("does-not-exist", UserPreferences.none()));

        assertTrue(manager.removeSession(" " + id + " "));
        assertFalse(manager.removeSession(id));
        assertFalse(manager.removeSession(null));
        assertTrue(manager.findSession(id).isEmpty());
    }

    @Test
    void blankSessionIdIsRejectedAndEmptyShowtimeListGivesEmptyRecommendations() {
        SessionManager manager = SessionManager.getInstance();
        String id = newId();
        manager.createOrGetSession(id, "Mona");

        assertThrows(IllegalArgumentException.class, () -> manager.createOrGetSession("  ", "Mona"));
        assertThrows(IllegalArgumentException.class, () -> new User("  "));
        List<Showtime> none = manager.getRecommendedShowtimes(id, List.of());
        assertTrue(none.isEmpty());
    }

    @Test
    void userPreferencesDefensivelyCopiesAndRejectsNullGenreElements() {
        Set<MovieGenre> mutable = new HashSet<>(Set.of(MovieGenre.ACTION));
        UserPreferences prefs = new UserPreferences(mutable, TheaterType.STANDARD, SeatTier.STANDARD);
        mutable.add(MovieGenre.COMEDY);

        assertEquals(Set.of(MovieGenre.ACTION), prefs.favoriteGenres());
        assertThrows(UnsupportedOperationException.class,
                () -> prefs.favoriteGenres().add(MovieGenre.DRAMA));

        Set<MovieGenre> withNull = new HashSet<>();
        withNull.add(null);
        assertThrows(NullPointerException.class,
                () -> new UserPreferences(withNull, null, null));
    }

    @Test
    void recommendationsRankByGenreTheaterSeatTierAndTieBreakDeterministically() {
        SessionManager manager = SessionManager.getInstance();
        String id = newId();
        manager.createOrGetSession(id, "Mona");

        Movie sciFi = MovieFactory.createMovie("MV-1",
                new MovieDetails(MovieGenre.SCI_FI, "Orbital", 130, null), 140.0);
        Movie comedy = MovieFactory.createMovie("MV-2",
                new MovieDetails(MovieGenre.COMEDY, "Laughs", 100, null), 95.0);
        TheaterHall imax = TheaterFactory.createTheater(TheaterType.IMAX, "TH-1", "IMAX Dome", "Cairo");
        TheaterHall standard = TheaterFactory.createTheater(TheaterType.STANDARD, "TH-2", "Hall 1", "Cairo");
        TheaterHall vip = TheaterFactory.createTheater(TheaterType.VIP, "TH-3", "Royal", "Cairo");

        LocalDateTime t1 = LocalDateTime.of(2026, 12, 15, 18, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 12, 15, 20, 0);

        // Genre + Theater + SeatTier (IMAX has VIP_RECLINER row) -> 3 + 2 + 1 = 6
        Showtime best = new Showtime("ST-BEST", sciFi, imax, t2);
        // Genre + SeatTier -> 3 + 1 = 4
        Showtime genreAndSeat = new Showtime("ST-GENRE", sciFi, standard, t1);
        // Theater + SeatTier -> 2 + 1 = 3
        Showtime theaterAndSeat = new Showtime("ST-THEATER", comedy, imax, t1);
        // SeatTier only -> 1
        Showtime seatOnly = new Showtime("ST-SEAT", comedy, vip, t1);

        manager.updatePreferences(id,
                new UserPreferences(Set.of(MovieGenre.SCI_FI), TheaterType.IMAX, SeatTier.VIP_RECLINER));
        manager.setShowtimeSource(() -> List.of(seatOnly, theaterAndSeat, genreAndSeat, best));

        List<Showtime> ranked = manager.getRecommendedShowtimes(id);
        assertEquals(List.of(best, genreAndSeat, theaterAndSeat, seatOnly), ranked);

        // Verify COUPLE preference gives bonus to non-VIP halls that actually have COUPLE seats, not VIP halls
        manager.updatePreferences(id, new UserPreferences(Set.of(), null, SeatTier.COUPLE));
        Showtime vipLater = new Showtime("ST-VIP-LATE", comedy, vip, t2);
        Showtime stdSameTime = new Showtime("ST-STD-LATE", comedy, standard, t2);
        List<Showtime> coupleRanked = manager.getRecommendedShowtimes(id, List.of(vipLater, stdSameTime));
        assertEquals(List.of(stdSameTime, vipLater), coupleRanked);

        // Verify live seat availability: if all ACCESSIBLE seats (A1, A2) in one showtime are booked,
        // another showtime with available ACCESSIBLE seats outranks it.
        Showtime accessibleExhausted = new Showtime("ST-NO-ACC", comedy, standard, t1);
        accessibleExhausted.requireSeat("A1").hold("holder", 120);
        accessibleExhausted.requireSeat("A1").confirmBooking("holder");
        accessibleExhausted.requireSeat("A2").hold("holder", 120);
        accessibleExhausted.requireSeat("A2").confirmBooking("holder");
        Showtime accessibleAvailable = new Showtime("ST-HAS-ACC", comedy, imax, t2);

        manager.updatePreferences(id, new UserPreferences(Set.of(), null, SeatTier.ACCESSIBLE));
        List<Showtime> accRanked = manager.getRecommendedShowtimes(
                id, List.of(accessibleExhausted, accessibleAvailable));
        assertEquals(List.of(accessibleAvailable, accessibleExhausted), accRanked);

        // Tie-breaker: equal score orders by startsAt ascending, then id ascending
        manager.updatePreferences(id, UserPreferences.none());
        Showtime tieB = new Showtime("ST-B", comedy, standard, t1);
        Showtime tieA = new Showtime("ST-A", comedy, standard, t1);
        Showtime tieLater = new Showtime("ST-C", comedy, standard, t2);
        assertEquals(List.of(tieA, tieB, tieLater),
                manager.getRecommendedShowtimes(id, List.of(tieLater, tieB, tieA)));
    }

    @Test
    void nullShowtimeEntryIsRejectedAndNullSourceYieldsEmptyList() {
        SessionManager manager = SessionManager.getInstance();
        String id = newId();
        manager.createOrGetSession(id, "Mona");

        manager.setShowtimeSource(() -> null);
        assertTrue(manager.getRecommendedShowtimes(id).isEmpty());

        List<Showtime> withNull = new ArrayList<>();
        withNull.add(null);
        assertThrows(NullPointerException.class, () -> manager.getRecommendedShowtimes(id, withNull));

        assertTrue(PatternTraceLogger.getInstance().getRecentEntries().stream()
                .anyMatch(e -> "Singleton".equals(e.pattern()) && "SessionManager".equals(e.role())));
    }
}
