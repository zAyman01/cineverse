package com.cineverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cineverse.model.SeatTier;
import com.cineverse.model.UserPreferences;
import com.cineverse.model.UserSession;
import com.cineverse.model.Showtime;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterType;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SessionManagerTest {

    private static String newId() {
        return "test-" + UUID.randomUUID();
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
        UserSession second = manager.createOrGetSession(id, "Someone Else");

        assertSame(first, second);
        assertEquals("Mona", second.getUser().name());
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
    void unknownSessionThrows() {
        SessionManager manager = SessionManager.getInstance();

        assertThrows(NoSuchElementException.class, () -> manager.requireSession("does-not-exist"));
        assertThrows(NoSuchElementException.class,
                () -> manager.updatePreferences("does-not-exist", UserPreferences.none()));
    }

    @Test
    void blankSessionIdIsRejectedAndEmptyShowtimeListGivesEmptyRecommendations() {
        SessionManager manager = SessionManager.getInstance();
        String id = newId();
        manager.createOrGetSession(id, "Mona");

        assertThrows(IllegalArgumentException.class, () -> manager.createOrGetSession("  ", "Mona"));
        List<Showtime> none = manager.getRecommendedShowtimes(id, List.of());
        assertTrue(none.isEmpty());
    }
}