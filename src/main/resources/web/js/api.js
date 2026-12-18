/**
 * All requests to the Java server. Every function returns the parsed answer, or throws an Error
 * with the message the server sent.
 */

async function request(method, path, body) {
  const options = { method, cache: "no-store" };
  if (body) {
    options.headers = { "Content-Type": "application/json" };
    options.body = JSON.stringify(body);
  }
  let response;
  try {
    response = await fetch(path, options);
  } catch (error) {
    throw new Error("The server is not running. Start Main.java, then reload this page.");
  }
  const isJson = response.headers.get("Content-Type")?.includes("application/json");
  const answer = isJson ? await response.json() : await response.text();
  if (!response.ok) {
    throw new Error(answer.error ?? `Request failed with HTTP ${response.status}`);
  }
  return answer;
}

const get = (path) => request("GET", path);
const post = (path, body) => request("POST", path, body);

export const api = {
  // Catalog
  movies: () => get("/api/movies"),
  theaters: () => get("/api/theaters"),
  showtimes: () => get("/api/showtimes"),
  addMovie: (movie) => post("/api/movies", movie),
  addTheater: (theater) => post("/api/theaters", theater),
  addShowtime: (showtime) => post("/api/showtimes", showtime),

  // Seats
  seats: (showtimeId) => get(`/api/showtimes/${showtimeId}/seats`),
  holdSeat: (showtimeId, seatId) =>
    post("/api/seats/hold", { showtimeId, seatIds: [seatId], sessionId: sessionId() }),
  releaseSeat: (showtimeId, seatId) =>
    post("/api/seats/release", { showtimeId, seatIds: [seatId], sessionId: sessionId() }),
  joinWaitlist: (showtimeId) => post(`/api/showtimes/${showtimeId}/waitlist`, { sessionId: sessionId() }),

  // Checkout
  pricingStrategies: () => get("/api/pricing-strategies"),
  paymentMethods: () => get("/api/payment-methods"),
  previewPrice: (order) => post("/api/pricing/preview", order),
  pay: (payment) => post("/api/payments/pay", { ...payment, sessionId: sessionId() }),

  // Bookings
  bookings: () => get("/api/bookings"),
  createBooking: (booking) => post("/api/bookings", booking),
  confirmBooking: (bookingId) => post(`/api/bookings/${bookingId}/confirm`),
  cancelBooking: (bookingId) => post(`/api/bookings/${bookingId}/cancel`),
  addAddOn: (bookingId, addOnKey) => post(`/api/bookings/${bookingId}/addon/${addOnKey}`),
  ticketText: (bookingId) => get(`/api/bookings/${bookingId}/ticket`),

  // Session
  session: () => get(`/api/session?sessionId=${sessionId()}`),
  savePreferences: (preferences) =>
    request("PUT", "/api/session/preferences", { ...preferences, sessionId: sessionId() }),

  // Under the hood
  health: () => get("/api/health"),
  analytics: () => get("/api/analytics"),
  traces: () => get("/api/traces"),
};

const SESSION_KEY = "cineverse.session";

/** Identifies this browser tab, so two tabs compete for seats like two customers. */
export function sessionId() {
  let id = sessionStorage.getItem(SESSION_KEY);
  if (!id) {
    id = crypto.randomUUID();
    sessionStorage.setItem(SESSION_KEY, id);
  }
  return id;
}

/** Makes this tab act as another customer. The reload gives every module the new session. */
export function switchSession(id) {
  sessionStorage.setItem(SESSION_KEY, id);
  location.reload();
}
