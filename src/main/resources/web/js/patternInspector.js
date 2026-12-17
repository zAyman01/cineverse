/**
 * Live Pattern Trace Inspector: a collapsible drawer with the analytics counters and the design
 * pattern calls the server records while the application is used.
 */
import { api, formatPrice, textElement } from "./api.js";
import { onConnected, onLiveEvent } from "./liveSync.js";

const MAX_ENTRIES = 100;

const drawer = document.getElementById("inspector");
const toggle = document.getElementById("inspector-toggle");
const traceList = document.getElementById("trace-list");
const analytics = document.getElementById("analytics-cards");

// Keyed by sequence number, because the history and the live stream can deliver the same entry.
let traces = new Map();
let latestAnalytics = 0;

function addTraces(entries) {
  entries.forEach((entry) => traces.set(entry.sequence, entry));
  const newest = [...traces.values()].sort((a, b) => b.sequence - a.sequence).slice(0, MAX_ENTRIES);
  traces = new Map(newest.map((entry) => [entry.sequence, entry]));
  if (!drawer.hidden) {
    renderTraces(newest);
  }
}

function renderTraces(entries) {
  traceList.replaceChildren(...entries.map((entry) => {
    const item = document.createElement("li");
    const head = document.createElement("div");
    head.className = "trace-head";
    head.append(
      textElement("strong", entry.pattern),
      textElement("span", entry.role),
      textElement("time", new Date(entry.timestamp).toLocaleTimeString("en-GB"))
    );
    item.append(head, textElement("p", entry.message));
    return item;
  }));
}

async function loadHistory() {
  // The server numbers its entries from 1 again after a restart.
  traces = new Map();
  try {
    addTraces((await api.traces()).traces);
  } catch (error) {
    // The stream reconnects by itself and loads the history again.
  }
}

async function loadAnalytics() {
  const load = ++latestAnalytics;
  try {
    const totals = await api.analytics();
    if (load !== latestAnalytics) {
      return;
    }
    const cards = [
      ["Holds", totals.holds],
      ["Bookings", totals.bookings],
      ["Cancellations", totals.cancellations],
      ["Revenue", formatPrice(totals.revenue)],
    ];
    analytics.replaceChildren(...cards.map(([label, value]) => {
      const card = document.createElement("div");
      card.className = "telemetry-item";
      card.append(textElement("span", label, "telemetry-label"), textElement("strong", value));
      return card;
    }));
  } catch (error) {
    // Keep the last known totals until the next update.
  }
}

function setOpen(open) {
  drawer.hidden = !open;
  toggle.setAttribute("aria-expanded", String(open));
  if (open) {
    addTraces([]);
  }
}

toggle.addEventListener("click", () => setOpen(drawer.hidden));
document.getElementById("inspector-close").addEventListener("click", () => {
  setOpen(false);
  toggle.focus();
});
onConnected(() => {
  loadHistory();
  loadAnalytics();
});
onLiveEvent("trace", (entry) => addTraces([entry]));
onLiveEvent("seat-update", loadAnalytics);
