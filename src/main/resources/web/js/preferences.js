/** Recommended showtimes, the preferences behind them, switching customers and joining the waitlist. */
import { api, sessionId, switchSession } from "./api.js";
import { byId, create, formatStart, showError, showMessage } from "./dom.js";
import { SEAT_TIERS } from "./labels.js";
import { selectedShowtimeId } from "./seatMap.js";

const CUSTOMERS_KEY = "cineverse.sessions";
const RECOMMENDATION_COUNT = 4;

const form = byId("preferences-form");
const message = byId("preferences-message");

// ---------- Preferences and recommendations ----------

async function loadPreferences() {
  try {
    const [{ genres }, { types }, session] = await Promise.all([api.movies(), api.theaters(), api.session()]);
    byId("genre-options").append(...genres.map((genre) => create("label", {},
      create("input", { type: "checkbox", name: "favoriteGenres", value: genre.name }), genre.label)));
    form.preferredTheaterType.append(...types.map((type) => new Option(type.label, type.name)));
    form.preferredSeatTier.append(
      ...Object.entries(SEAT_TIERS).map(([tier, label]) => new Option(label, tier)));
    drawSession(session);
  } catch (error) {
    showError(message, error);
  }
}

function drawSession({ preferences, recommendedShowtimes }) {
  for (const checkbox of form.querySelectorAll("[name=favoriteGenres]")) {
    checkbox.checked = preferences.favoriteGenres.includes(checkbox.value);
  }
  form.preferredTheaterType.value = preferences.preferredTheaterType ?? "";
  form.preferredSeatTier.value = preferences.preferredSeatTier ?? "";

  byId("recommendations").replaceChildren(...recommendedShowtimes.slice(0, RECOMMENDATION_COUNT)
    .map((showtime) => create("a", { className: "recommendation", href: `/?showtime=${showtime.id}` },
      create("strong", {}, showtime.movieTitle),
      create("span", {}, showtime.theaterName),
      create("span", {}, formatStart(showtime.startsAt)))));
}

async function savePreferences(event) {
  event.preventDefault();
  const data = new FormData(form);
  try {
    drawSession(await api.savePreferences({
      favoriteGenres: data.getAll("favoriteGenres"),
      preferredTheaterType: data.get("preferredTheaterType") || null,
      preferredSeatTier: data.get("preferredSeatTier") || null,
    }));
    showMessage(message, "Preferences saved. The recommendations are updated.");
  } catch (error) {
    showError(message, error);
  }
}

// ---------- Customers ----------

/** Returns the customers created in this browser. Their names stay here and are not sent to the server. */
function loadCustomers() {
  let customers = [];
  try {
    customers = JSON.parse(localStorage.getItem(CUSTOMERS_KEY)) ?? [];
  } catch (error) {
    // Damaged data only loses the names, so an empty list is fine.
  }
  if (!customers.some((customer) => customer.id === sessionId())) {
    customers.push({ id: sessionId(), name: `Guest ${sessionId().slice(0, 4)}` });
    saveCustomers(customers);
  }
  return customers;
}

function saveCustomers(customers) {
  localStorage.setItem(CUSTOMERS_KEY, JSON.stringify(customers));
}

function addCustomer(event) {
  event.preventDefault();
  const name = byId("session-name").value.trim();
  if (name) {
    const customer = { id: crypto.randomUUID(), name };
    saveCustomers([...loadCustomers(), customer]);
    switchSession(customer.id);
  }
}

// ---------- Waitlist ----------

async function joinWaitlist() {
  const waitlistMessage = byId("waitlist-message");
  try {
    const { added } = await api.joinWaitlist(selectedShowtimeId());
    waitlistMessage.textContent = added
      ? "You are on the waitlist. Keep this page open and we will tell you when a seat becomes free."
      : "You are already on this waitlist.";
  } catch (error) {
    waitlistMessage.textContent = error.message;
  }
}

// ---------- Start ----------

const customerSelect = byId("session-select");
customerSelect.append(...loadCustomers().map((customer) => new Option(customer.name, customer.id)));
customerSelect.value = sessionId();
customerSelect.addEventListener("change", () => switchSession(customerSelect.value));
byId("session-form").addEventListener("submit", addCustomer);
form.addEventListener("submit", savePreferences);
byId("join-waitlist").addEventListener("click", joinWaitlist);
loadPreferences();
