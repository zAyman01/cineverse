/** Profile page: the preferences behind the recommendations, and switching customers. */
import { api, sessionId, switchSession } from "./api.js";
import { byId, create, showError, showMessage } from "./dom.js";
import { SEAT_TIERS } from "./labels.js";

const CUSTOMERS_KEY = "cineverse.sessions";

const form = byId("preferences-form");
const message = byId("preferences-message");

// ---------- Preferences ----------

async function loadPreferences() {
  try {
    const [{ genres }, { types }, session] = await Promise.all([api.movies(), api.theaters(), api.session()]);
    byId("genre-options").append(...genres.map((genre) => create("label", {},
      create("input", { type: "checkbox", name: "favoriteGenres", value: genre.name }), genre.label)));
    form.preferredTheaterType.append(...types.map((type) => new Option(type.label, type.name)));
    form.preferredSeatTier.append(
      ...Object.entries(SEAT_TIERS).map(([tier, label]) => new Option(label, tier)));
    drawPreferences(session);
  } catch (error) {
    showError(message, error);
  }
}

function drawPreferences({ preferences }) {
  for (const checkbox of form.querySelectorAll("[name=favoriteGenres]")) {
    checkbox.checked = preferences.favoriteGenres.includes(checkbox.value);
  }
  form.preferredTheaterType.value = preferences.preferredTheaterType ?? "";
  form.preferredSeatTier.value = preferences.preferredSeatTier ?? "";
}

async function savePreferences(event) {
  event.preventDefault();
  const data = new FormData(form);
  try {
    drawPreferences(await api.savePreferences({
      favoriteGenres: data.getAll("favoriteGenres"),
      preferredTheaterType: data.get("preferredTheaterType") || null,
      preferredSeatTier: data.get("preferredSeatTier") || null,
    }));
    showMessage(message, "Preferences saved. The Home page shows your new recommendations.");
  } catch (error) {
    showError(message, error);
  }
}

// ---------- Customers ----------

/** Returns the customers created on this computer. Their names stay here and are not sent to the server. */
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

// ---------- Start ----------

const customerSelect = byId("session-select");
const customers = loadCustomers();
byId("profile-name").textContent = customers.find((customer) => customer.id === sessionId()).name;
customerSelect.append(...customers.map((customer) => new Option(customer.name, customer.id)));
customerSelect.value = sessionId();
customerSelect.addEventListener("change", () => switchSession(customerSelect.value));
byId("session-form").addEventListener("submit", addCustomer);
form.addEventListener("submit", savePreferences);
loadPreferences();
