/** Halls page: what each hall offers and what it shows next. */
import { api } from "./api.js";
import { createShowtimeLink } from "./cards.js";
import { byId, create, formatCount, formatStart } from "./dom.js";

const SHOWTIMES_PER_HALL = 6;

async function loadHalls() {
  const [{ theaters }, { showtimes }] = await Promise.all([api.theaters(), api.showtimes()]);
  byId("hall-summary").textContent = `${formatCount(theaters.length, "hall")}. Pick a showtime to choose your seats.`;
  byId("hall-list").replaceChildren(...theaters.map((hall) =>
    createHall(hall, showtimes.filter((showtime) => showtime.theaterId === hall.id))));
}

function createHall(hall, showtimes) {
  const links = showtimes.slice(0, SHOWTIMES_PER_HALL).map((showtime) =>
    createShowtimeLink(showtime, showtime.movieTitle, formatStart(showtime.startsAt)));
  return create("section", { className: "panel hall" },
    create("div", {},
      create("h2", {}, hall.name),
      create("p", {}, `${hall.typeLabel}, ${hall.location}`),
      create("p", { className: "hint" }, hall.screenSpec),
      create("p", { className: "hint" },
        `${hall.capacity} seats in ${hall.rows} rows. Ticket price x ${hall.priceMultiplier}.`)),
    create("div", { className: "showtime-grid" }, ...(links.length > 0 ? links : ["No showtimes yet."])));
}

loadHalls().catch((error) => {
  byId("hall-summary").textContent = error.message;
});
