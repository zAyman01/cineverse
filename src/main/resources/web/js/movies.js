/** Movies page: every movie as a poster, with filters and sorting. */
import { api } from "./api.js";
import { createMovieCard } from "./cards.js";
import { byId, fillSelect, formatCount } from "./dom.js";

const SORT_ORDERS = {
  // The newest movie has the lowest identifier.
  newest: (a, b) => a.id.localeCompare(b.id),
  title: (a, b) => a.title.localeCompare(b.title),
  duration: (a, b) => a.durationMinutes - b.durationMinutes,
};

const filters = byId("filter-form").elements;
const summary = byId("movie-summary");

let movies = [];
let showtimes = [];

async function loadMovies() {
  const [movieAnswer, theaterAnswer, showtimeAnswer] =
    await Promise.all([api.movies(), api.theaters(), api.showtimes()]);
  movies = movieAnswer.movies;
  showtimes = showtimeAnswer.showtimes;
  fillSelect(filters.genre, [["", "All genres"], ...movieAnswer.genres.map((genre) => [genre.name, genre.label])]);
  fillSelect(filters.hall, [["", "All halls"], ...theaterAnswer.types.map((type) => [type.name, type.label])]);
  drawMovies();
}

function drawMovies() {
  const title = filters.title.value.trim().toLowerCase();
  const visibleMovies = movies
    .filter((movie) => movie.title.toLowerCase().includes(title)
      && (!filters.genre.value || movie.genre === filters.genre.value)
      && (!filters.hall.value || isShownIn(movie, filters.hall.value)))
    .sort(SORT_ORDERS[filters.order.value]);
  byId("movie-grid").replaceChildren(...visibleMovies.map(createMovieCard));
  summary.textContent = visibleMovies.length > 0
    ? `${formatCount(visibleMovies.length, "movie")}. Click a poster for the trailer and showtimes.`
    : "No movie matches these filters.";
}

function isShownIn(movie, hallType) {
  return showtimes.some((showtime) => showtime.movieId === movie.id && showtime.theaterType === hallType);
}

byId("filter-form").addEventListener("input", drawMovies);
byId("filter-form").addEventListener("submit", (event) => event.preventDefault());
loadMovies().catch((error) => {
  summary.textContent = error.message;
});
