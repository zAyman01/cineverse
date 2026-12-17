package com.cineverse.service;

import com.cineverse.model.Showtime;
import com.cineverse.model.User;
import com.cineverse.model.UserPreferences;
import com.cineverse.model.UserSession;
import com.cineverse.util.PatternTraceLogger;
import com.cineverse.util.Validate;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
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

    private static final Comparator<ScoredShowtime> BEST_MATCH_FIRST =
            Comparator.comparingInt(ScoredShowtime::points).reversed()
                    .thenComparing(scored -> scored.showtime().getStartsAt())
                    .thenComparing(scored -> scored.showtime().getId());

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
        String id = Validate.requireText(sessionId, "Session ID");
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
     * Returns the session with the given id, if present.
     *
     * @param sessionId session identifier
     * @return matching {@link UserSession}, or empty if blank or unknown
     */
    public Optional<UserSession> findSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(sessions.get(sessionId.trim()));
    }

    /**
     * Returns the session with the given id.
     *
     * @param sessionId session identifier
     * @return the session
     * @throws NoSuchElementException if the session does not exist
     */
    public UserSession requireSession(String sessionId) {
        return findSession(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Unknown session '" + sessionId + "'"));
    }

    /**
     * Removes a session from the registry if present.
     *
     * @param sessionId session identifier
     * @return {@code true} if a session was removed
     */
    public boolean removeSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return false;
        }
        return sessions.remove(sessionId.trim()) != null;
    }

    /**
     * Sets where {@link #getRecommendedShowtimes(String)} reads showtimes from.
     * {@link TicketBookingSystem} sets this to its live showtimes when it is created.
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
        Collection<Showtime> supplied = showtimeSource.get();
        return getRecommendedShowtimes(sessionId, supplied == null ? List.of() : supplied);
    }

    /**
     * Ranks the given showtimes by preference match for a session. Ties are ordered by start time,
     * then by showtime identifier.
     *
     * @param sessionId session identifier
     * @param showtimes showtimes to rank, must not be null and contain no null entries
     * @return an immutable list ordered best match first
     * @throws NoSuchElementException if the session does not exist
     */
    public List<Showtime> getRecommendedShowtimes(String sessionId, Collection<Showtime> showtimes) {
        Objects.requireNonNull(showtimes, "Showtimes are required");
        UserSession session = requireSession(sessionId);
        // Scores are calculated once, because another customer may take a seat while the list is sorted.
        List<ScoredShowtime> scored = new ArrayList<>();
        for (Showtime showtime : showtimes) {
            Objects.requireNonNull(showtime, "Showtime entry must not be null");
            scored.add(new ScoredShowtime(showtime, score(showtime, session.getPreferences())));
        }
        scored.sort(BEST_MATCH_FIRST);
        PatternTraceLogger.getInstance().record("Singleton", "SessionManager",
                "Ranked " + scored.size() + " showtimes for session " + session.getSessionId());
        return scored.stream().map(ScoredShowtime::showtime).toList();
    }

    /** A showtime with the points it earned for one user. */
    private record ScoredShowtime(Showtime showtime, int points) {
    }

    private static int score(Showtime showtime, UserPreferences preferences) {
        int points = 0;
        if (preferences.favoriteGenres().contains(showtime.getMovie().getGenre())) {
            points += GENRE_MATCH_POINTS;
        }
        if (preferences.preferredTheaterType() == showtime.getTheaterHall().getTheaterType()) {
            points += THEATER_MATCH_POINTS;
        }
        boolean preferredSeatAvailable = showtime.getSeats().stream()
                .anyMatch(seat -> seat.getTier() == preferences.preferredSeatTier() && seat.isAvailable());
        if (preferredSeatAvailable) {
            points += SEAT_MATCH_POINTS;
        }
        return points;
    }
}
