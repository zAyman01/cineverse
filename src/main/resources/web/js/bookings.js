/**
 * Bookings & Ticket Customizer controller: delegates all creation, add-ons,
 * status transitions, and printable ticket rendering to the Java REST API.
 */
const ADDONS = [
  { key: "popcorn", label: "+ Popcorn" },
  { key: "3d", label: "+ 3D" },
  { key: "vip", label: "+ VIP" },
  { key: "premium-seat", label: "+ Premium Seat" },
  { key: "snack", label: "+ Snack" },
];

const state = {
  bookings: [],
  catalogMovies: [],
};

const view = {
  pill: document.getElementById("status-pill"),
  statusText: document.getElementById("status-text"),
  bookingForm: document.getElementById("booking-form"),
  movieInput: document.getElementById("movie-input"),
  catalogMovies: document.getElementById("catalog-movies"),
  basePriceInput: document.getElementById("base-price-input"),
  bookingMessage: document.getElementById("booking-message"),
  listMessage: document.getElementById("list-message"),
  bookingCount: document.getElementById("booking-count"),
  bookingList: document.getElementById("booking-list"),
  ticketModal: document.getElementById("ticket-modal"),
  ticketPreview: document.getElementById("ticket-preview"),
  printTicketBtn: document.getElementById("print-ticket-btn"),
};

async function request(path, options = {}) {
  const response = await fetch(path, { cache: "no-store", ...options });
  const text = await response.text();
  const contentType = response.headers.get("Content-Type") ?? "";
  if (contentType.includes("application/json")) {
    let payload = null;
    if (text) {
      try {
        payload = JSON.parse(text);
      } catch (error) {
        payload = null;
      }
    }
    if (!response.ok) {
      throw new Error(payload?.error ?? `Request failed with HTTP ${response.status}`);
    }
    return payload;
  }
  if (!response.ok) {
    throw new Error(text || `Request failed with HTTP ${response.status}`);
  }
  return text;
}

function setStatus(ok, message) {
  view.pill.classList.toggle("ok", ok);
  view.pill.classList.toggle("error", !ok);
  view.statusText.textContent = message;
}

function showMessage(element, text, ok) {
  element.textContent = text;
  element.classList.toggle("ok", ok);
  element.classList.toggle("error", !ok);
}

function formatPrice(value) {
  return `${Number(value).toFixed(2)} EGP`;
}

function renderBookings(bookings) {
  view.bookingList.replaceChildren();
  view.bookingCount.textContent = `${bookings.length} ${bookings.length === 1 ? "booking" : "bookings"}`;

  if (bookings.length === 0) {
    const empty = document.createElement("div");
    empty.className = "empty-state";
    empty.textContent = "No bookings yet. Create your first booking on the left.";
    view.bookingList.append(empty);
    return;
  }

  for (const booking of bookings) {
    const card = document.createElement("article");
    card.className = "booking-card";

    const head = document.createElement("div");
    head.className = "booking-head";

    const titleWrap = document.createElement("div");
    const customer = document.createElement("div");
    customer.className = "booking-customer";
    customer.textContent = booking.customerName;
    const id = document.createElement("div");
    id.className = "booking-id";
    id.textContent = booking.bookingId;
    titleWrap.append(customer, id);

    const status = document.createElement("span");
    status.className = `booking-status ${booking.status}`;
    status.textContent = booking.status;

    head.append(titleWrap, status);

    const description = document.createElement("div");
    description.className = "booking-description";
    description.textContent = booking.ticketDescription;

    const meta = document.createElement("div");
    meta.className = "booking-meta";
    const payment = document.createElement("span");
    payment.textContent = `Payment: ${booking.paymentMethod}`;
    const total = document.createElement("span");
    total.className = "booking-total";
    total.textContent = formatPrice(booking.totalPrice);
    meta.append(payment, total);

    const actions = document.createElement("div");
    actions.className = "booking-actions";

    const isCancelled = booking.status === "CANCELLED";
    const isPending = booking.status === "PENDING";

    for (const addon of ADDONS) {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "btn btn-small";
      btn.textContent = addon.label;
      btn.disabled = isCancelled || booking.paid;
      btn.addEventListener("click", () => applyAddon(booking.bookingId, addon.key));
      actions.append(btn);
    }

    const confirmBtn = document.createElement("button");
    confirmBtn.type = "button";
    confirmBtn.className = "btn btn-small btn-ok";
    confirmBtn.textContent = "Confirm";
    confirmBtn.disabled = !isPending;
    confirmBtn.addEventListener("click", () => transitionBooking(booking.bookingId, "confirm"));

    const cancelBtn = document.createElement("button");
    cancelBtn.type = "button";
    cancelBtn.className = "btn btn-small btn-danger";
    cancelBtn.textContent = "Cancel";
    cancelBtn.disabled = isCancelled;
    cancelBtn.addEventListener("click", () => transitionBooking(booking.bookingId, "cancel"));

    const printBtn = document.createElement("button");
    printBtn.type = "button";
    printBtn.className = "btn btn-small";
    printBtn.textContent = "Print Ticket";
    printBtn.addEventListener("click", () => openTicketModal(booking.bookingId));

    actions.append(confirmBtn, cancelBtn, printBtn);
    card.append(head, description, meta, actions);
    view.bookingList.append(card);
  }
}

async function loadBookings() {
  const payload = await request("/api/bookings");
  state.bookings = payload.bookings ?? [];
  renderBookings(state.bookings);
  setStatus(true, `Bookings online · ${state.bookings.length} total`);
}

async function loadCatalogMovies() {
  try {
    const payload = await request("/api/movies");
    state.catalogMovies = payload.movies ?? [];
    view.catalogMovies.replaceChildren();
    for (const movie of state.catalogMovies) {
      const option = document.createElement("option");
      option.value = movie.title;
      option.label = `${movie.title} (${movie.genreLabel} · ${formatPrice(movie.basePrice)})`;
      view.catalogMovies.append(option);
    }
  } catch (error) {
    // Optional catalog lookup; booking form still accepts any movie title.
  }
}

async function applyAddon(bookingId, addonKey) {
  try {
    await request(`/api/bookings/${encodeURIComponent(bookingId)}/addon/${addonKey}`, {
      method: "POST",
    });
    showMessage(view.listMessage, `Added ${addonKey} to booking.`, true);
    await loadBookings();
  } catch (error) {
    showMessage(view.listMessage, error.message, false);
  }
}

async function transitionBooking(bookingId, action) {
  try {
    const updated = await request(`/api/bookings/${encodeURIComponent(bookingId)}/${action}`, {
      method: "POST",
    });
    showMessage(view.listMessage, `Booking ${updated.bookingId} is now ${updated.status}.`, true);
    await loadBookings();
  } catch (error) {
    showMessage(view.listMessage, error.message, false);
  }
}

async function openTicketModal(bookingId) {
  try {
    const text = await request(`/api/bookings/${encodeURIComponent(bookingId)}/ticket`);
    view.ticketPreview.textContent = text;
    view.ticketModal.showModal();
  } catch (error) {
    showMessage(view.listMessage, error.message, false);
  }
}

view.movieInput.addEventListener("change", () => {
  const selected = state.catalogMovies.find(
    (movie) => movie.title.toLowerCase() === view.movieInput.value.trim().toLowerCase()
  );
  if (selected) {
    view.basePriceInput.value = String(selected.basePrice);
  }
});

view.bookingForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = new FormData(view.bookingForm);
  const body = {
    customerName: String(data.get("customerName") ?? "").trim(),
    movieName: String(data.get("movieName") ?? "").trim(),
    seatNumber: String(data.get("seatNumber") ?? "").trim(),
    basePrice: Number(data.get("basePrice")),
    paymentMethod: String(data.get("paymentMethod") ?? "").trim(),
  };

  try {
    const created = await request("/api/bookings", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    showMessage(view.bookingMessage, `Created booking ${created.bookingId} (${created.status}).`, true);
    view.bookingForm.reset();
    view.basePriceInput.value = "120";
    await loadBookings();
  } catch (error) {
    showMessage(view.bookingMessage, error.message, false);
  }
});

view.printTicketBtn.addEventListener("click", () => {
  window.print();
});

async function init() {
  try {
    await Promise.all([loadCatalogMovies(), loadBookings()]);
  } catch (error) {
    setStatus(false, `Bookings offline (${error.message})`);
    view.bookingList.replaceChildren();
    const empty = document.createElement("div");
    empty.className = "empty-state";
    empty.textContent = "Could not reach /api/bookings. Start Main.java and refresh.";
    view.bookingList.append(empty);
  }
}

init();
