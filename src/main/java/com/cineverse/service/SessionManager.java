package com.cineverse.service;

import com.cineverse.model.Showtime;
import com.cineverse.model.User;
import com.cineverse.model.UserPreferences;
import com.cineverse.model.SeatTier;
import com.cineverse.model.UserSession;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.util.PatternTraceLogger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Thread-safe Singleton that owns every {@link UserSession} and ranks showtimes
 * by how well they match each user's {@link UserPreferences}.
 */
// [Pattern: Singleton #2] Single application-wide session registry.
public class SessionManager {

    private static final int GENRE_MATCH_POINTS = 3;
    private static final int THEATER_MATCH_POINTS = 2;
    private static final int SEAT_MATCH_POINTS = 1;

    private final Map<String, UserSession> sessions = new ConcurrentHashMap<>();
    private volatile Supplier<Collection<Showtime>> showtimeSource = () -> List.of();

    private static final class Holder {
        private static final SessionManager INSTANCE = new SessionManager();
    }

    private SessionManager() {
        PatternTraceLogger.getInstance().record("Singleton", "SessionManager",
                "SessionManager instance created");
    }

    /**
     * Returns the shared application-wide session manager.
     *
     * @return the single instance
     */
    public static SessionManager getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Returns the existing session for the id, or creates one for the given user name.
     *
     * @param sessionId session identifier, must not be blank
     * @param userName  display name used only when a new session is created, must not be blank
     * @return the existing or newly created session
     */
    public UserSession createOrGetSession(String sessionId, String userName) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session id is required");
        }
        String id = sessionId.trim();
        UserSession existing = sessions.get(id);
        if (existing != null) {
            return existing;
        }
        UserSession created = new UserSession(id, new User(userName));
        UserSession previous = sessions.putIfAbsent(id, created);
        if (previous != null) {
            return previous;
        }
        PatternTraceLogger.getInstance().record("Singleton", "SessionManager",
                "Created session " + id + " for " + created.getUser().name());
        return created;
    }

    /**
     * Stores new preferences for a session.
     *
     * @param sessionId session identifier
     * @param prefs     new preferences, must not be null
     * @throws NoSuchElementException if the session does not exist
     */
    public void updatePreferences(String sessionId, UserPreferences prefs) {
        Objects.requireNonNull(prefs, "Preferences are required");
        UserSession session = requireSession(sessionId);
        session.setPreferences(prefs);
        PatternTraceLogger.getInstance().record("Singleton", "SessionManager",
                "Updated preferences for session " + session.getSessionId());
    }

    /**
     * Returns the session with the given id.
     *
     * @param sessionId session identifier
     * @return the session
     * @throws NoSuchElementException if the session does not exist
     */
    public UserSession requireSession(String sessionId) {
        UserSession session = sessionId == null ? null : sessions.get(sessionId.trim());
        if (session == null) {
            throw new NoSuchElementException("Unknown session '" + sessionId + "'");
        }
        return session;
    }

    /**
     * Returns how many sessions are currently registered.
     *
     * @return session count
     */
    public int sessionCount() {
        return sessions.size();
    }

    /**
     * Sets where {@link #getRecommendedShowtimes(String)} reads showtimes from.
     * Once TicketBookingSystem exists, wire it here (for example from its showtime list).
     *
     * @param source supplier of all current showtimes, must not be null
     */
    public void setShowtimeSource(Supplier<Collection<Showtime>> source) {
        this.showtimeSource = Objects.requireNonNull(source, "Showtime source is required");
    }

    /**
     * Ranks the configured showtimes by preference match for a session.
     *
     * @param sessionId session identifier
     * @return showtimes ordered best match first
     */
    public List<Showtime> getRecommendedShowtimes(String sessionId) {
        return getRecommendedShowtimes(sessionId, showtimeSource.get());
    }

    /**
     * Ranks the given showtimes by preference match for a session. Ties are ordered by start time.
     *
     * @param sessionId session identifier
     * @param showtimes showtimes to rank, must not be null
     * @return a new list ordered best match first
     * @throws NoSuchElementException if the session does not exist
     */
    public List<Showtime> getRecommendedShowtimes(String sessionId, Collection<Showtime> showtimes) {
        Objects.requireNonNull(showtimes, "Showtimes are required");
        UserPreferences prefs = requireSession(sessionId).getPreferences();
        List<Showtime> ranked = new ArrayList<>(showtimes);
        ranked.sort(Comparator.comparingInt((Showtime s) -> score(s, prefs)).reversed()
                .thenComparing(Showtime::getStartsAt));
        PatternTraceLogger.getInstance().record("Singleton", "SessionManager",
                "Ranked " + ranked.size() + " showtimes for session " + sessionId.trim());
        return ranked;
    }

    private static int score(Showtime showtime, UserPreferences prefs) {
        int points = 0;
        if (prefs.favoriteGenres().contains(showtime.getMovie().getGenre())) {
            points += GENRE_MATCH_POINTS;
        }
        TheaterType hallType = showtime.getTheaterHall().getTheaterType();
        if (prefs.preferredTheaterType() != null && prefs.preferredTheaterType() == hallType) {
            points += THEATER_MATCH_POINTS;
        }
        // VIP halls are built entirely from VIP recliners (see Showtime.resolveTier).
        if (prefs.preferredSeatTier() == SeatTier.VIP_RECLINER && hallType == TheaterType.VIP) {
            points += SEAT_MATCH_POINTS;
        }
        return points;
    }
}
