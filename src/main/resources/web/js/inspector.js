/**
 * "Under the hood" panel, available on every page. It shows the booking totals, the design pattern
 * calls the server records while the application is used, and what each pattern does.
 */
import { api } from "./api.js";
import { byId, create, formatPrice } from "./dom.js";
import { onConnected, onLiveEvent } from "./liveEvents.js";

const MAX_TRACES = 100;

const toggleButton = byId("inspector-toggle");
const totalsList = create("dl", { className: "totals" });
const traceList = create("ol");
const patternList = create("ul");
const serverInfo = create("p", { className: "hint" }, "Connecting to the server");
const panel = create("aside", { className: "inspector", id: "inspector", hidden: true, ariaLabel: "Under the hood" },
  create("div", { className: "dialog-heading" },
    create("h2", {}, "Under the hood"),
    create("button", { className: "button", type: "button", onclick: () => setOpen(false) }, "Close")),
  serverInfo,
  create("details", {}, create("summary", {}, "Design patterns in this project"), patternList),
  create("h3", {}, "Totals"),
  totalsList,
  create("h3", {}, "Live pattern calls"),
  traceList);
document.body.append(panel);

/** Trace entries by sequence number, because the history and the live events can contain the same entry. */
let traces = new Map();

function setOpen(open) {
  panel.hidden = !open;
  toggleButton.setAttribute("aria-expanded", open);
  if (open) {
    loadEverything();
    panel.querySelector("button").focus();
  } else {
    toggleButton.focus();
  }
}

function addTraces(entries) {
  entries.forEach((entry) => traces.set(entry.sequence, entry));
  const newestFirst = [...traces.values()].sort((a, b) => b.sequence - a.sequence).slice(0, MAX_TRACES);
  traces = new Map(newestFirst.map((entry) => [entry.sequence, entry]));
  drawTraces();
}

function drawTraces() {
  traceList.replaceChildren(...[...traces.values()].map((entry) => create("li", {},
    create("time", {}, new Date(entry.timestamp).toLocaleTimeString("en-GB")),
    create("strong", {}, entry.pattern), ` in ${entry.role}`,
    create("p", {}, entry.message))));
}

async function loadTotals() {
  const totals = await api.analytics();
  const rows = [
    ["Seats held", totals.holds],
    ["Bookings paid", totals.bookings],
    ["Bookings cancelled", totals.cancellations],
    ["Revenue", formatPrice(totals.revenue)],
  ];
  totalsList.replaceChildren(...rows.flatMap(([label, value]) =>
    [create("dt", {}, label), create("dd", {}, value)]));
}

async function loadServerInfo() {
  const health = await api.health();
  serverInfo.textContent = `Server running on Java ${health.javaVersion}. ${health.phase}.`;
  patternList.replaceChildren(...health.patterns.map((pattern) => create("li", {},
    create("strong", {}, pattern.name), ` (${pattern.category})`,
    create("p", {}, pattern.role),
    create("code", {}, pattern.package))));
}

async function loadEverything() {
  // A restarted server counts its traces from 1 again, so the old ones are dropped.
  traces = new Map();
  try {
    addTraces((await api.traces()).traces);
    await Promise.all([loadTotals(), loadServerInfo()]);
  } catch (error) {
    serverInfo.textContent = error.message;
  }
}

toggleButton.addEventListener("click", () => setOpen(panel.hidden));
panel.addEventListener("keydown", (event) => {
  if (event.key === "Escape") {
    setOpen(false);
  }
});

/** Calls the action only while the panel is open, so a closed panel costs no time. */
const whileOpen = (action) => (event) => {
  if (!panel.hidden) {
    action(event);
  }
};
onConnected(whileOpen(loadEverything));
onLiveEvent("trace", whileOpen((entry) => addTraces([entry])));
onLiveEvent("seat-update", whileOpen(() => loadTotals().catch(() => { /* The next event loads them again. */ })));
