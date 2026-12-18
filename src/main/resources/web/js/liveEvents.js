/**
 * Live connection to the server. The server pushes an event when a seat changes, when a waitlisted
 * seat becomes free and when a design pattern runs, so open pages stay up to date without polling.
 */
import { sessionId } from "./api.js";
import { create } from "./dom.js";

const TOAST_MILLISECONDS = 8000;

const source = new EventSource(`/api/events?sessionId=${sessionId()}`);

/** Calls the listener with the data of every event of one type: "seat-update", "waitlist-alert" or "trace". */
export function onLiveEvent(type, listener) {
  source.addEventListener(type, (event) => listener(JSON.parse(event.data)));
}

/** Calls the listener after every connect and reconnect, because events may have been missed. */
export function onConnected(listener) {
  source.addEventListener("open", listener);
}

const toasts = create("div", { className: "toasts", role: "status" });
document.body.append(toasts);

onLiveEvent("waitlist-alert", (alert) => {
  const toast = create("p", {}, alert.message);
  toasts.append(toast);
  setTimeout(() => toast.remove(), TOAST_MILLISECONDS);
});
