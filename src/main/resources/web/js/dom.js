/** Small helpers for reading, creating and formatting page content. */

export const byId = (id) => document.getElementById(id);

/**
 * Creates an element, for example `create("p", { className: "hint" }, "Hello")`.
 * Texts are added as plain text, so data from the server can never run as HTML.
 */
export function create(tag, properties = {}, ...children) {
  const element = Object.assign(document.createElement(tag), properties);
  element.append(...children);
  return element;
}

/** Replaces the options of a select with `[value, label]` pairs and keeps the chosen value if possible. */
export function fillSelect(select, options) {
  const chosen = select.value;
  select.replaceChildren(...options.map(([value, label]) => new Option(label, value)));
  if (options.some(([value]) => value === chosen)) {
    select.value = chosen;
  }
}

export function showMessage(element, text) {
  element.textContent = text;
  element.classList.remove("error");
}

export function showError(element, error) {
  element.textContent = error.message;
  element.classList.add("error");
}

export const formatPrice = (amount) => `${Number(amount).toFixed(2)} EGP`;

export const formatCount = (count, noun) => `${count} ${noun}${count === 1 ? "" : "s"}`;

/** Formats a start time such as "Fri, 18 Dec, 19:30". */
export function formatStart(startsAt) {
  return new Date(startsAt).toLocaleString("en-GB", {
    weekday: "short", day: "numeric", month: "short", hour: "2-digit", minute: "2-digit",
  });
}

/** Formats a date such as "Fri 18 Dec". */
export function formatDay(date) {
  return date.toLocaleDateString("en-GB", { weekday: "short", day: "numeric", month: "short" });
}

/** Formats a date as the server expects it, such as "2026-12-18", in the local time zone. */
export function toIsoDay(date) {
  const twoDigits = (number) => String(number).padStart(2, "0");
  return `${date.getFullYear()}-${twoDigits(date.getMonth() + 1)}-${twoDigits(date.getDate())}`;
}

/** Formats seconds as minutes and seconds, such as "2:05". */
export function formatClock(seconds) {
  return `${Math.floor(seconds / 60)}:${String(Math.floor(seconds % 60)).padStart(2, "0")}`;
}

export function formatDuration(minutes) {
  return `${Math.floor(minutes / 60)} h ${minutes % 60} min`;
}
