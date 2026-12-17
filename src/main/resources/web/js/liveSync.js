/**
 * Live connection to the server (Observer pattern). One EventSource per tab receives seat updates,
 * waitlist alerts and pattern traces, so open tabs stay in sync without polling.
 */
import { sessionId, textElement } from "./api.js";
import { refreshSeats, selectedShowtimeId } from "./seatMap.js";

const TOAST_MILLISECONDS = 8000;

const source = new EventSource(`/api/events?sessionId=${encodeURIComponent(sessionId())}`);

/** Calls the listener with the parsed data of every live event of the given type. */
export function onLiveEvent(type, listener) {
  source.addEventListener(type, (event) => listener(JSON.parse(event.data)));
}

/** Calls the listener whenever the stream connects or reconnects, because events may have been missed. */
export function onConnected(listener) {
  source.addEventListener("open", listener);
}

function showToast(message) {
  const toast = textElement("div", message, "toast");
  document.getElementById("toasts").append(toast);
  setTimeout(() => toast.remove(), TOAST_MILLISECONDS);
}

onConnected(refreshSeats);
onLiveEvent("seat-update", (event) => {
  if (event.showtimeId === selectedShowtimeId()) {
    refreshSeats();
  }
});
onLiveEvent("waitlist-alert", (alert) => showToast(alert.message));
