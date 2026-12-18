/** Home page: the newest movie, recommendations and the next showtimes. */
import { api } from "./api.js";
import { createMovieCard, createMovieHero, createShowtimeLink } from "./cards.js";
import { byId, create, formatStart, showError } from "./dom.js";

const RECOMMENDED_MOVIES = 6;
const NEXT_SHOWTIMES = 8;

async function loadHome() {
  const [{ movies }, { showtimes }, { recommendedShowtimes }] =
    await Promise.all([api.movies(), api.showtimes(), api.session()]);
  const moviesById = new Map(movies.map((movie) => [movie.id, movie]));

  // The newest movie has the lowest identifier.
  const [featured] = [...movies].sort((a, b) => a.id.localeCompare(b.id));
  byId("featured").replaceChildren(...createMovieHero(featured,
    create("a", { className: "button primary", href: `/movie.html?id=${featured.id}` }, "Trailer and showtimes")));

  // A movie has several showtimes, but is recommended only once.
  const recommendedIds = [...new Set(recommendedShowtimes.map((showtime) => showtime.movieId))]
    .filter((id) => id !== featured.id);
  byId("recommended").replaceChildren(...recommendedIds.slice(0, RECOMMENDED_MOVIES)
    .map((id) => createMovieCard(moviesById.get(id))));

  byId("next-showtimes").replaceChildren(...showtimes.slice(0, NEXT_SHOWTIMES).map((showtime) =>
    createShowtimeLink(showtime, showtime.movieTitle, `${formatStart(showtime.startsAt)}, ${showtime.theaterName}`)));
}

loadHome().catch((error) => showError(byId("home-message"), error));
