/**
 * Session panel: switches between customer sessions, saves UserPreferences, shows the showtimes the
 * server recommends for them and joins the waitlist of the selected showtime.
 */
import { api, sessionId, switchSession, textElement } from "./api.js";
import { formatStart, selectedShowtimeId, TIER_LABELS } from "./seatMap.js";

const SESSIONS_KEY = "cineverse.sessions";
const RECOMMENDATION_COUNT = 4;

const byId = (id) => document.getElementById(id);
const form = byId("preferences-form");

/** Session names are only labels for this browser, so they are not sent to the server. */
function knownSessions() {
  let sessions = [];
  try {
    sessions = JSON.parse(localStorage.getItem(SESSIONS_KEY)) ?? [];
  } catch (error) {
    // Unreadable data only loses the labels.
  }
  if (!sessions.some((session) => session.id === sessionId())) {
    sessions.push({ id: sessionId(), name: `Guest ${sessionId().slice(0, 4)}` });
    localStorage.setItem(SESSIONS_KEY, JSON.stringify(sessions));
  }
  return sessions;
}

function addSession(name) {
  const session = { id: crypto.randomUUID(), name };
  localStorage.setItem(SESSIONS_KEY, JSON.stringify([...knownSessions(), session]));
  openSession(session.id);
}

// A reload gives every module the new session, including the live event stream.
function openSession(id) {
  switchSession(id);
  location.reload();
}

function fillOptions(genres, types) {
  byId("genre-options").append(...genres.map((genre) => {
    const label = document.createElement("label");
    const input = document.createElement("input");
    input.type = "checkbox";
    input.name = "favoriteGenres";
    input.value = genre.name;
    label.append(input, ` ${genre.label}`);
    return label;
  }));
  form.elements.preferredTheaterType.append(...types.map((type) => new Option(type.label, type.name)));
  form.elements.preferredSeatTier.append(
    ...Object.entries(TIER_LABELS).map(([tier, label]) => new Option(label, tier)));
}

function showSession(session) {
  const { favoriteGenres, preferredTheaterType, preferredSeatTier } = session.preferences;
  form.querySelectorAll("[name=favoriteGenres]").forEach((input) => {
    input.checked = favoriteGenres.includes(input.value);
  });
  form.elements.preferredTheaterType.value = preferredTheaterType ?? "";
  form.elements.preferredSeatTier.value = preferredSeatTier ?? "";

  byId("recommendations").replaceChildren(
    ...session.recommendedShowtimes.slice(0, RECOMMENDATION_COUNT).map((showtime) => {
      const link = document.createElement("a");
      link.className = "recommendation";
      link.href = `/?showtime=${encodeURIComponent(showtime.id)}`;
      link.append(
        textElement("strong", showtime.movieTitle),
        textElement("span", showtime.theaterName),
        textElement("span", formatStart(showtime.startsAt))
      );
      return link;
    }));
}

async function savePreferences(event) {
  event.preventDefault();
  const data = new FormData(form);
  try {
    showSession(await api.savePreferences({
      favoriteGenres: data.getAll("favoriteGenres"),
      preferredTheaterType: data.get("preferredTheaterType") || null,
      preferredSeatTier: data.get("preferredSeatTier") || null,
    }));
    byId("preferences-message").textContent = "Preferences saved. Recommendations updated.";
  } catch (error) {
    byId("preferences-message").textContent = error.message;
  }
}

async function joinWaitlist() {
  const message = byId("waitlist-message");
  try {
    const result = await api.joinWaitlist(selectedShowtimeId());
    message.textContent = result.added
      ? "You joined the waitlist. We will alert you here when a seat becomes available."
      : "You are already on this waitlist.";
  } catch (error) {
    message.textContent = error.message;
  }
}

async function init() {
  const select = byId("session-select");
  select.replaceChildren(...knownSessions().map((session) => new Option(session.name, session.id)));
  select.value = sessionId();
  select.addEventListener("change", () => openSession(select.value));
  byId("session-form").addEventListener("submit", (event) => {
    event.preventDefault();
    const name = byId("session-name").value.trim();
    if (name) {
      addSession(name);
    }
  });
  form.addEventListener("submit", savePreferences);
  byId("join-waitlist").addEventListener("click", joinWaitlist);

  try {
    const [{ genres }, { types }, session] = await Promise.all([api.movies(), api.theaters(), api.session()]);
    fillOptions(genres, types);
    showSession(session);
  } catch (error) {
    byId("preferences-message").textContent = error.message;
  }
}

init();
