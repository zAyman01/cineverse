/**
 * Small fetch wrapper shared by the Web UI modules. Every call resolves to the parsed JSON body and
 * rejects with the server's error message. The error's `status` is the HTTP status code.
 */
async function request(path, options = {}) {
  const response = await fetch(path, { cache: "no-store", ...options });
  const payload = await response.json().catch(() => null);
  if (!response.ok) {
    const error = new Error(payload?.error ?? `Request failed with HTTP ${response.status}`);
    error.status = response.status;
    throw error;
  }
  return payload;
}

function send(method, path, body) {
  return request(path, {
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
}

const post = (path, body) => send("POST", path, body);

export const api = {
  health: () => request("/api/health"),
  movies: () => request("/api/movies"),
  theaters: () => request("/api/theaters"),
  session: () => request(`/api/session?sessionId=${encodeURIComponent(sessionId())}`),
  savePreferences: (preferences) =>
    send("PUT", "/api/session/preferences", { ...preferences, sessionId: sessionId() }),
  joinWaitlist: (showtimeId) =>
    post(`/api/showtimes/${encodeURIComponent(showtimeId)}/waitlist`, { sessionId: sessionId() }),
  analytics: () => request("/api/analytics"),
  traces: () => request("/api/traces"),
  showtimes: () => request("/api/showtimes"),
  seats: (showtimeId) => request(`/api/showtimes/${encodeURIComponent(showtimeId)}/seats`),
  holdSeats: (showtimeId, seatIds) =>
    post("/api/seats/hold", { showtimeId, sessionId: sessionId(), seatIds }),
  releaseSeats: (showtimeId, seatIds) =>
    post("/api/seats/release", { showtimeId, sessionId: sessionId(), seatIds }),
  pricingStrategies: () => request("/api/pricing-strategies"),
  paymentMethods: () => request("/api/payment-methods"),
  previewPrice: (order) => post("/api/pricing/preview", order),
  pay: (payment) => post("/api/payments/pay", { ...payment, sessionId: sessionId() }),
};

const SESSION_KEY = "cineverse.session";

/** Identifies this browser tab, so two tabs compete for seats like two customers. */
export function sessionId() {
  let id = sessionStorage.getItem(SESSION_KEY);
  if (!id) {
    id = crypto.randomUUID();
    switchSession(id);
  }
  return id;
}

/** Makes this tab act as the given session. Modules that already loaded data must reload it. */
export function switchSession(id) {
  sessionStorage.setItem(SESSION_KEY, id);
}

export function formatPrice(value) {
  return `${Number(value).toFixed(2)} EGP`;
}

export function textElement(tag, text, className = "") {
  const element = document.createElement(tag);
  element.textContent = text;
  element.className = className;
  return element;
}
