/**
 * Seat map. The server decides the state of every seat. This module draws the seats, sends hold and
 * release requests, and counts down the holds of this customer.
 */
import { api, sessionId } from "./api.js";
import { byId, create, formatClock, formatPrice, formatStart, showError, showMessage } from "./dom.js";
import { SEAT_TIERS } from "./labels.js";
import { onConnected, onLiveEvent } from "./liveEvents.js";

/** What a seat looks like to this customer. Also used as CSS class `seat-<status>`. */
const STATUS_LABELS = {
  available: "available",
  mine: "held by you",
  other: "held by someone else",
  booked: "booked",
};

const showtimeSelect = byId("showtime-select");
const seatMessage = byId("seat-message");

let showtimes = [];
let showtimeId = "";
let seats = [];
let latestRefresh = 0;
let lastSelection = "";
const seatButtons = new Map();
const seatsBeingChanged = new Set();
const selectionListeners = [];

/** Calls the listener with `{ showtimeId, seatIds }` whenever the seats of this customer change. */
export function onSelectionChange(listener) {
  selectionListeners.push(listener);
}

/** Loads the seats again. When several loads overlap, only the newest one is drawn. */
export async function refreshSeats() {
  if (!showtimeId) {
    return;
  }
  const refresh = ++latestRefresh;
  try {
    const answer = await api.seats(showtimeId);
    if (refresh === latestRefresh) {
      seats = answer.seats;
      drawSeats();
    }
  } catch (error) {
    if (refresh === latestRefresh) {
      showError(seatMessage, error);
    }
  }
}

// ---------- Choosing a showtime ----------

async function loadShowtimes() {
  try {
    showtimes = (await api.showtimes()).showtimes;
  } catch (error) {
    byId("showtime-details").textContent = error.message;
    return;
  }
  if (showtimes.length === 0) {
    byId("showtime-details").textContent = "No showtimes yet. Schedule one on the Dashboard.";
    return;
  }
  showtimeSelect.replaceChildren(...showtimes.map((showtime) =>
    new Option(`${showtime.movieTitle}, ${formatStart(showtime.startsAt)}`, showtime.id)));
  const linkedId = new URLSearchParams(location.search).get("showtime");
  await selectShowtime(showtimes.find((showtime) => showtime.id === linkedId) ?? showtimes[0]);
}

async function selectShowtime(showtime) {
  showtimeId = showtime.id;
  showtimeSelect.value = showtime.id;
  byId("showtime-title").textContent = showtime.movieTitle;
  byId("showtime-details").textContent = `${formatStart(showtime.startsAt)} in ${showtime.theaterName} `
    + `(${showtime.theaterTypeLabel}), ${showtime.location}. Seats from ${formatPrice(showtime.price)}.`;
  byId("movie-link").href = `/movie.html?id=${showtime.movieId}`;
  showMessage(seatMessage, "");
  // Keeps the choice when the page is reloaded.
  history.replaceState(null, "", `?showtime=${showtime.id}${location.hash}`);

  seats = [];
  drawSeats();
  await refreshSeats();
}

// ---------- Drawing ----------

function seatStatus(seat) {
  if (seat.state === "HELD") {
    return seat.heldBySessionId === sessionId() ? "mine" : "other";
  }
  return seat.state === "BOOKED" ? "booked" : "available";
}

const mySeats = () => seats.filter((seat) => seatStatus(seat) === "mine");

function drawSeats() {
  const sameSeats = seats.length === seatButtons.size && seats.every((seat) => seatButtons.has(seat.seatId));
  if (!sameSeats) {
    createSeatButtons();
  }
  // Existing buttons are only updated, so a refresh never moves the keyboard focus.
  for (const seat of seats) {
    const status = seatStatus(seat);
    const button = seatButtons.get(seat.seatId);
    const label = `Seat ${seat.seatId}, ${SEAT_TIERS[seat.tier]}, ${STATUS_LABELS[status]}`;
    button.className = `seat tier-${seat.tier} seat-${status}`;
    button.title = label;
    button.setAttribute("aria-label", label);
    button.setAttribute("aria-pressed", status === "mine");
    button.setAttribute("aria-disabled", status === "other" || status === "booked");
  }
  drawMySeats();
  reportSelection();
}

function createSeatButtons() {
  seatButtons.clear();
  const rows = new Map();
  for (const seat of seats) {
    if (!rows.has(seat.row)) {
      rows.set(seat.row, create("div", { className: "seat-row" },
        create("span", { className: "seat-row-label" }, seat.row)));
    }
    const button = create("button", { type: "button", onclick: () => toggleSeat(seat.seatId) }, seat.column);
    seatButtons.set(seat.seatId, button);
    rows.get(seat.row).append(button);
  }
  byId("seat-grid").replaceChildren(...rows.values());
}

function drawMySeats() {
  const items = mySeats().map((seat) => create("li", { className: "held-seat" }, seat.seatId, createTimer(seat)));
  byId("hold-list").replaceChildren(...(items.length > 0
    ? items
    : [create("li", { className: "hint" }, "Click a seat to hold it for five minutes. Click it again to release it.")]));
}

function createTimer(seat) {
  const seconds = secondsLeft(seat);
  return create("time", { className: seconds <= 60 ? "expiring" : "" }, formatClock(seconds));
}

function secondsLeft(seat) {
  return Math.max(0, Math.ceil((Date.parse(seat.holdExpiresAt) - Date.now()) / 1000));
}

// ---------- Changing seats ----------

async function toggleSeat(seatId) {
  const status = seatStatus(seats.find((seat) => seat.seatId === seatId));
  if (seatsBeingChanged.has(seatId) || status === "other" || status === "booked") {
    return;
  }
  seatsBeingChanged.add(seatId);
  showMessage(seatMessage, "");
  try {
    await (status === "mine" ? api.releaseSeat(showtimeId, seatId) : api.holdSeat(showtimeId, seatId));
  } catch (error) {
    showError(seatMessage, error);
  } finally {
    seatsBeingChanged.delete(seatId);
  }
  // Also after an error, because it usually means someone else took the seat.
  await refreshSeats();
}

function reportSelection() {
  const selection = { showtimeId, seatIds: mySeats().map((seat) => seat.seatId) };
  const text = JSON.stringify(selection);
  if (text !== lastSelection) {
    lastSelection = text;
    selectionListeners.forEach((listener) => listener(selection));
  }
}

function updateTimers() {
  const held = mySeats();
  if (held.length > 0) {
    drawMySeats();
  }
  if (held.some((seat) => secondsLeft(seat) === 0)) {
    showError(seatMessage, new Error("Your hold ran out. Please choose your seats again."));
  }
  // The server sends no event when a hold runs out, so the page reloads the seats itself.
  if (seats.some((seat) => seat.state === "HELD" && secondsLeft(seat) === 0)) {
    refreshSeats();
  }
}

// ---------- Waitlist ----------

async function joinWaitlist() {
  const waitlistMessage = byId("waitlist-message");
  try {
    const { added } = await api.joinWaitlist(showtimeId);
    waitlistMessage.textContent = added
      ? "You are on the waitlist. Keep this page open and we will tell you when a seat becomes free."
      : "You are already on this waitlist.";
  } catch (error) {
    waitlistMessage.textContent = error.message;
  }
}

// ---------- Start ----------

byId("join-waitlist").addEventListener("click", joinWaitlist);
showtimeSelect.addEventListener("change", () =>
  selectShowtime(showtimes.find((showtime) => showtime.id === showtimeSelect.value)));
onConnected(refreshSeats);
onLiveEvent("seat-update", (event) => {
  if (event.showtimeId === showtimeId) {
    refreshSeats();
  }
});
setInterval(updateTimers, 1000);
loadShowtimes();
