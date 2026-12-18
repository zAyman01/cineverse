/** Dashboard: sales totals, how full every showtime is, and the forms that extend the catalog. */
import { api } from "./api.js";
import { byId, create, fillSelect, formatDay, formatPrice, formatStart, showError, showMessage, toIsoDay } from "./dom.js";
import { onLiveEvent } from "./liveEvents.js";

const SCHEDULE_DAYS = 14;
const FIRST_START_HOUR = 10;
const LAST_START_HOUR = 23;

// ---------- Numbers ----------

async function loadNumbers() {
  const [totals, { showtimes }] = await Promise.all([api.analytics(), api.showtimes()]);
  const tiles = [
    ["Revenue", formatPrice(totals.revenue)],
    ["Bookings paid", totals.bookings],
    ["Bookings cancelled", totals.cancellations],
    ["Showtimes", showtimes.length],
  ];
  byId("totals").replaceChildren(...tiles.map(([label, value]) =>
    create("div", { className: "panel" }, create("dt", {}, label), create("dd", {}, value))));
  byId("dashboard-summary").textContent = "These numbers update while customers book.";

  const takenSeats = (showtime) => showtime.capacity - showtime.availableSeats;
  byId("occupancy").replaceChildren(...showtimes
    .sort((a, b) => takenSeats(b) - takenSeats(a))
    .map((showtime) => create("tr", {},
      create("td", {}, create("a", { href: `/seats.html?showtime=${showtime.id}` }, showtime.movieTitle)),
      create("td", {}, formatStart(showtime.startsAt)),
      create("td", {}, showtime.theaterName),
      create("td", {}, create("progress", { max: showtime.capacity, value: takenSeats(showtime) }),
        ` ${takenSeats(showtime)} of ${showtime.capacity}`))));
}

// ---------- Forms ----------

async function fillForms() {
  const [{ movies, genres }, { theaters, types }] = await Promise.all([api.movies(), api.theaters()]);
  fillSelect(byId("movie-form").genre, genres.map((genre) => [genre.name, genre.label]));
  fillSelect(byId("theater-form").type, types.map((type) => [type.name, type.label]));
  fillSelect(byId("showtime-form").movieId, movies.map((movie) => [movie.id, movie.title]));
  fillSelect(byId("showtime-form").theaterId, theaters.map((hall) => [hall.id, `${hall.name} (${hall.typeLabel})`]));
}

/** Sends a form as JSON, shows the result under its button and updates the page. */
function connectForm(formId, send, describeResult) {
  const form = byId(formId);
  const message = form.querySelector(".message");
  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const values = Object.fromEntries(new FormData(form));
    for (const input of form.querySelectorAll("[type=number]")) {
      values[input.name] = input.valueAsNumber;
    }
    try {
      const result = await send(values);
      form.reset();
      await loadPage();
      showMessage(message, describeResult(result));
    } catch (error) {
      showError(message, error);
    }
  });
}

/** Fills the day and time lists. They replace a date picker, which the desktop window does not support. */
function fillStartTimes() {
  const days = Array.from({ length: SCHEDULE_DAYS }, (_, index) => {
    const day = new Date();
    day.setDate(day.getDate() + index + 1);
    return [toIsoDay(day), formatDay(day)];
  });
  const times = [];
  for (let hour = FIRST_START_HOUR; hour <= LAST_START_HOUR; hour++) {
    times.push(`${hour}:00`, `${hour}:30`);
  }
  fillSelect(byId("showtime-form").day, days);
  fillSelect(byId("showtime-form").time, times.map((time) => [time, time]));
}

connectForm("movie-form", api.addMovie, (movie) => `${movie.title} was added.`);
connectForm("theater-form", api.addTheater, (hall) => `${hall.name} was added.`);
connectForm("showtime-form",
  ({ day, time, ...showtime }) => api.addShowtime({ ...showtime, startsAt: `${day}T${time}` }),
  (showtime) => `${showtime.movieTitle} was scheduled in ${showtime.theaterName}.`);

// ---------- Start ----------

const loadPage = () => Promise.all([loadNumbers(), fillForms()]);

fillStartTimes();
loadPage().catch((error) => {
  byId("dashboard-summary").textContent = error.message;
});
onLiveEvent("seat-update", () => loadNumbers().catch(() => { /* The next event loads them again. */ }));
