/** Movies page: movies with their showtimes, the filters, and the forms that extend the catalog. */
import { api } from "./api.js";
import {
  byId, create, fillSelect, formatCount, formatDuration, formatPrice, formatStart, showError, showMessage,
} from "./dom.js";

const titleFilter = byId("title-filter");
const genreFilter = byId("genre-filter");
const hallFilter = byId("hall-filter");
const summary = byId("movie-summary");

let movies = [];
let showtimes = [];

// ---------- Movies ----------

async function loadCatalog() {
  const [movieAnswer, theaterAnswer, showtimeAnswer] =
    await Promise.all([api.movies(), api.theaters(), api.showtimes()]);
  movies = movieAnswer.movies;
  showtimes = showtimeAnswer.showtimes;

  const genres = movieAnswer.genres.map((genre) => [genre.name, genre.label]);
  const hallTypes = theaterAnswer.types.map((type) => [type.name, type.label]);
  fillSelect(genreFilter, [["", "All genres"], ...genres]);
  fillSelect(hallFilter, [["", "All halls"], ...hallTypes]);
  fillSelect(byId("movie-form").genre, genres);
  fillSelect(byId("theater-form").type, hallTypes);
  fillSelect(byId("showtime-form").movieId, movies.map((movie) => [movie.id, movie.title]));
  fillSelect(byId("showtime-form").theaterId,
    theaterAnswer.theaters.map((hall) => [hall.id, `${hall.name} (${hall.typeLabel})`]));
  drawMovies();
}

function drawMovies() {
  const title = titleFilter.value.trim().toLowerCase();
  const visibleMovies = movies.filter((movie) =>
    movie.title.toLowerCase().includes(title)
    && (!genreFilter.value || movie.genre === genreFilter.value)
    && (!hallFilter.value || showtimesOf(movie).length > 0));

  summary.textContent = `${formatCount(visibleMovies.length, "movie")}. Pick a showtime to choose your seats.`;
  byId("movie-list").replaceChildren(...visibleMovies.map(createMovie));
  if (visibleMovies.length === 0) {
    summary.textContent = "No movie matches these filters.";
  }
}

function showtimesOf(movie) {
  return showtimes.filter((showtime) => showtime.movieId === movie.id
    && (!hallFilter.value || showtime.theaterType === hallFilter.value));
}

function createMovie(movie) {
  const facts = [`Rated ${movie.ageRating}`, formatDuration(movie.durationMinutes)];
  if (movie.familyFriendly) {
    facts.push("good for families");
  }
  if (movie.largeFormatPreferred) {
    facts.push("best on a large screen");
  }
  const links = showtimesOf(movie).map(createShowtimeLink);
  return create("article", { className: "movie" },
    create("div", { className: `poster genre-${movie.genre}` },
      create("h2", {}, movie.title), create("span", {}, movie.genreLabel)),
    create("div", { className: "movie-info" },
      create("p", { className: "movie-facts" }, facts.join(", ")),
      create("div", { className: "showtime-list" }, ...(links.length > 0 ? links : ["No showtimes yet."]))));
}

function createShowtimeLink(showtime) {
  return create("a", { className: "showtime", href: `/?showtime=${showtime.id}` },
    create("strong", {}, formatStart(showtime.startsAt)),
    create("strong", {}, formatPrice(showtime.price)),
    create("span", {}, `${showtime.theaterName} (${showtime.theaterTypeLabel}), ${showtime.location}`));
}

// ---------- Forms ----------

/** Sends a form as JSON, shows the result under its button and loads the catalog again. */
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
      await loadCatalog();
      showMessage(message, describeResult(result));
    } catch (error) {
      showError(message, error);
    }
  });
}

connectForm("movie-form", api.addMovie, (movie) => `${movie.title} was added.`);
connectForm("theater-form", api.addTheater, (hall) => `${hall.name} was added.`);
connectForm("showtime-form", api.addShowtime,
  (showtime) => `${showtime.movieTitle} was scheduled in ${showtime.theaterName}.`);

// ---------- Start ----------

byId("open-admin").addEventListener("click", () => byId("admin-dialog").showModal());
byId("filter-form").addEventListener("input", drawMovies);
byId("filter-form").addEventListener("submit", (event) => event.preventDefault());
loadCatalog().catch((error) => {
  summary.textContent = error.message;
});
