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

export function formatDuration(minutes) {
  return `${Math.floor(minutes / 60)} h ${minutes % 60} min`;
}
