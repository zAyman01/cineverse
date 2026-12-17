/**
 * Interactive seat map. The server owns every seat state (SeatState pattern); this module only draws
 * the latest grid, sends hold and release requests, and counts down the holds of this session.
 */
import { api, formatPrice, sessionId, textElement } from "./api.js";

export const TIER_LABELS = {
  STANDARD: "Standard",
  VIP_RECLINER: "VIP recliner",
  ACCESSIBLE: "Accessible",
  COUPLE: "Couple loveseat",
};

const STATE_LABELS = {
  available: "available",
  mine: "held by you",
  other: "held by another customer",
  booked: "booked",
};

const view = {
  showtime: document.getElementById("showtime-select"),
  grid: document.getElementById("seat-grid"),
  holds: document.getElementById("hold-list"),
  message: document.getElementById("seat-message"),
};

let showtimeId = "";
let seats = [];
let selectionKey = "";
let latestRefresh = 0;
const seatButtons = new Map();
const busySeats = new Set();
const selectionListeners = [];

/** Calls the listener with `{ showtimeId, seatIds }` whenever the seats held by this session change. */
export function onSelectionChange(listener) {
  selectionListeners.push(listener);
}

/** Returns the ID of the showtime whose seats are shown, or an empty string before one is loaded. */
export function selectedShowtimeId() {
  return showtimeId;
}

/** Reloads the grid from the server. Only the newest of several overlapping reloads is drawn. */
export async function refreshSeats() {
  if (!showtimeId) {
    return;
  }
  const refresh = ++latestRefresh;
  const requested = showtimeId;
  try {
    const payload = await api.seats(requested);
    if (refresh === latestRefresh) {
      seats = payload.seats;
      render();
    }
  } catch (error) {
    if (refresh === latestRefresh) {
      showMessage(error.message);
    }
  }
}

function seatState(seat) {
  if (seat.state === "HELD") {
    return seat.heldBySessionId === sessionId() ? "mine" : "other";
  }
  return seat.state === "BOOKED" ? "booked" : "available";
}

function heldByMe() {
  return seats.filter((seat) => seatState(seat) === "mine");
}

function buildGrid() {
  seatButtons.clear();
  const rows = new Map();
  for (const seat of seats) {
    if (!rows.has(seat.row)) {
      const row = document.createElement("div");
      row.className = "seat-row";
      row.append(textElement("span", seat.row, "seat-row-label"));
      rows.set(seat.row, row);
    }
    const button = textElement("button", seat.column);
    button.type = "button";
    button.addEventListener("click", () => toggleSeat(seat.seatId));
    seatButtons.set(seat.seatId, button);
    rows.get(seat.row).append(button);
  }
  view.grid.replaceChildren(...rows.values());
}

// Existing buttons are updated in place, so a refresh never moves the keyboard focus.
function render() {
  if (seats.length !== seatButtons.size || seats.some((seat) => !seatButtons.has(seat.seatId))) {
    buildGrid();
  }
  for (const seat of seats) {
    const state = seatState(seat);
    const button = seatButtons.get(seat.seatId);
    const label = `Seat ${seat.seatId}, ${TIER_LABELS[seat.tier] ?? seat.tier}, ${STATE_LABELS[state]}`;
    button.className = `seat tier-${seat.tier} seat-${state}`;
    button.title = label;
    button.setAttribute("aria-label", label);
    button.setAttribute("aria-pressed", String(state === "mine"));
    button.setAttribute("aria-disabled", String(state === "other" || state === "booked"));
  }
  renderHolds();
  notifySelection();
}

function renderHolds() {
  const held = heldByMe();
  if (held.length === 0) {
    view.holds.replaceChildren(textElement("li", "No seats held. Click an available seat to hold it."));
    return;
  }
  view.holds.replaceChildren(...held.map((seat) => {
    const item = textElement("li", `${seat.seatId} `, "hold-chip");
    const timer = textElement("time", formatRemaining(seat));
    timer.dataset.seat = seat.seatId;
    item.append(timer);
    return item;
  }));
}

function remainingSeconds(seat) {
  return Math.max(0, Math.ceil((Date.parse(seat.holdExpiresAt) - Date.now()) / 1000));
}

function formatRemaining(seat) {
  const seconds = remainingSeconds(seat);
  return `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, "0")}`;
}

function tick() {
  const held = heldByMe();
  for (const seat of held) {
    const timer = view.holds.querySelector(`[data-seat="${CSS.escape(seat.seatId)}"]`);
    if (timer) {
      timer.textContent = formatRemaining(seat);
      timer.classList.toggle("expiring", remainingSeconds(seat) <= 60);
    }
  }
  if (held.some((seat) => remainingSeconds(seat) === 0)) {
    showMessage("Your hold expired. Please choose your seats again.");
  }
  // The server publishes no event when a hold runs out, so this also covers other customers' holds.
  if (seats.some((seat) => seat.state === "HELD" && remainingSeconds(seat) === 0)) {
    refreshSeats();
  }
}

async function toggleSeat(seatId) {
  const seat = seats.find((candidate) => candidate.seatId === seatId);
  const state = seatState(seat);
  if (busySeats.has(seatId) || state === "other" || state === "booked") {
    return;
  }
  busySeats.add(seatId);
  showMessage("");
  try {
    await (state === "mine" ? api.releaseSeats : api.holdSeats)(showtimeId, [seatId]);
  } catch (error) {
    showMessage(error.message);
  } finally {
    busySeats.delete(seatId);
  }
  // Also after a failure, because it usually means another customer changed the seat.
  await refreshSeats();
}

function notifySelection() {
  const selection = { showtimeId, seatIds: heldByMe().map((seat) => seat.seatId) };
  const key = JSON.stringify(selection);
  if (key !== selectionKey) {
    selectionKey = key;
    selectionListeners.forEach((listener) => listener(selection));
  }
}

function showMessage(text) {
  view.message.textContent = text;
}

export function formatStart(startsAt) {
  return new Date(startsAt).toLocaleString("en-GB", {
    weekday: "short", day: "2-digit", month: "short", hour: "2-digit", minute: "2-digit",
  });
}

function describeShowtime(showtime) {
  return `${showtime.movieTitle} · ${showtime.theaterName} · ${formatStart(showtime.startsAt)} · from ${formatPrice(showtime.price)}`;
}

async function selectShowtime(id) {
  showtimeId = id;
  seats = [];
  showMessage("");
  render();
  // Keeps the choice when the page is reloaded.
  const url = new URL(location.href);
  url.searchParams.set("showtime", id);
  history.replaceState(null, "", url);
  await refreshSeats();
}

async function init() {
  try {
    const { showtimes } = await api.showtimes();
    if (showtimes.length === 0) {
      view.showtime.replaceChildren(new Option("No showtimes scheduled", ""));
      return;
    }
    view.showtime.replaceChildren(
      ...showtimes.map((showtime) => new Option(describeShowtime(showtime), showtime.id)));
    const linked = new URLSearchParams(location.search).get("showtime");
    const selected = showtimes.find((showtime) => showtime.id === linked) ?? showtimes[0];
    view.showtime.value = selected.id;
    await selectShowtime(selected.id);
  } catch (error) {
    view.showtime.replaceChildren(new Option("Unable to load showtimes", ""));
    showMessage(error.message);
  }
}

view.showtime.addEventListener("change", () => selectShowtime(view.showtime.value));
document.addEventListener("visibilitychange", () => {
  if (!document.hidden) {
    refreshSeats();
  }
});
setInterval(tick, 1000);
init();
