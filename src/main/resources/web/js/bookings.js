/** My Bookings page: the list of bookings, their actions, the unpaid booking form and the printable ticket. */
import { api } from "./api.js";
import { byId, create, formatCount, formatPrice, showError, showMessage } from "./dom.js";
import { ADD_ONS } from "./labels.js";

const STATUS_LABELS = { PENDING: "Waiting for confirmation", CONFIRMED: "Confirmed", CANCELLED: "Cancelled" };

const listMessage = byId("list-message");
const bookingForm = byId("booking-form");

// ---------- List ----------

async function loadBookings() {
  const { bookings } = await api.bookings();
  byId("booking-summary").textContent = formatCount(bookings.length, "booking");
  byId("booking-list").replaceChildren(...bookings.map(createTicket));
  if (bookings.length === 0) {
    byId("booking-list").append(create("p", { className: "empty" },
      "Nothing booked yet. ", create("a", { href: "/catalog.html" }, "Find a movie")));
  }
}

function createTicket(booking) {
  const status = STATUS_LABELS[booking.status] + (booking.paid ? ", paid online" : "");
  // An order for several seats describes one ticket after the other.
  const tickets = booking.ticketDescription.split("; ").map((ticket) => create("li", {}, ticket));
  return create("article", { className: `ticket ${booking.status.toLowerCase()}` },
    create("div", { className: "ticket-main" },
      create("h2", {}, booking.customerName),
      create("ul", {}, ...tickets),
      create("p", { className: "ticket-id" }, `Booking ${booking.bookingId}`),
      createActions(booking)),
    create("div", { className: "ticket-stub" },
      create("p", { className: "ticket-price" }, formatPrice(booking.totalPrice)),
      create("p", {}, booking.paymentMethod),
      create("strong", {}, status)));
}

/** Shows only the actions the server allows for this booking. */
function createActions(booking) {
  const { bookingId, status, paid } = booking;
  const actions = create("div", { className: "ticket-actions" },
    createButton("Show ticket", () => showTicket(bookingId)));
  if (status === "PENDING") {
    actions.append(createButton("Confirm booking", () =>
      changeBooking(() => api.confirmBooking(bookingId), "Booking confirmed.")));
  }
  if (status !== "CANCELLED") {
    actions.append(createButton("Cancel booking", () => cancelBooking(booking)));
  }
  if (status !== "CANCELLED" && !paid) {
    const extras = create("select", { ariaLabel: "Extra to add" },
      ...Object.entries(ADD_ONS).map(([key, label]) => new Option(label, key)));
    actions.append(extras, createButton("Add extra", () =>
      changeBooking(() => api.addAddOn(bookingId, extras.value), `${ADD_ONS[extras.value]} added.`)));
  }
  return actions;
}

function createButton(label, onclick) {
  return create("button", { className: "button", type: "button", onclick }, label);
}

// ---------- Actions ----------

async function changeBooking(sendChange, successText) {
  try {
    await sendChange();
    await loadBookings();
    showMessage(listMessage, successText);
  } catch (error) {
    showError(listMessage, error);
  }
}

function cancelBooking({ bookingId, paid }) {
  const question = paid
    ? "Cancel this booking? Your seats go back on sale and the payment is not returned."
    : "Cancel this booking?";
  if (confirm(question)) {
    changeBooking(() => api.cancelBooking(bookingId), "Booking cancelled.");
  }
}

async function showTicket(bookingId) {
  try {
    byId("ticket-text").textContent = await api.ticketText(bookingId);
    byId("ticket-dialog").showModal();
  } catch (error) {
    showError(listMessage, error);
  }
}

// ---------- New unpaid booking ----------

async function loadMovieTitles() {
  const { movies } = await api.movies();
  byId("movie-titles").append(...movies.map((movie) => new Option(movie.title)));
  // Choosing a known movie fills in its price.
  bookingForm.movieName.addEventListener("change", () => {
    const movie = movies.find((candidate) => candidate.title === bookingForm.movieName.value);
    if (movie) {
      bookingForm.basePrice.value = movie.basePrice;
    }
  });
}

async function createBooking(event) {
  event.preventDefault();
  const values = Object.fromEntries(new FormData(bookingForm));
  try {
    await api.createBooking({ ...values, basePrice: Number(values.basePrice) });
    bookingForm.reset();
    byId("booking-dialog").close();
    await loadBookings();
    showMessage(listMessage, "Booking created. Confirm it when the customer has paid.");
  } catch (error) {
    showError(bookingForm.querySelector(".message"), error);
  }
}

// ---------- Start ----------

byId("open-booking-form").addEventListener("click", () => byId("booking-dialog").showModal());
byId("print-ticket").addEventListener("click", () => window.print());
bookingForm.addEventListener("submit", createBooking);
loadBookings().catch((error) => {
  byId("booking-summary").textContent = error.message;
});
loadMovieTitles().catch(() => { /* The form also accepts a typed title. */ });
