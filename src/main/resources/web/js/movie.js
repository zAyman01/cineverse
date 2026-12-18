/** Page of one movie: story, trailer, showtimes and similar movies. */
import { api } from "./api.js";
import { createMovieCard, createMovieHero, createShowtimeLink } from "./cards.js";
import { byId, create, formatStart, showError } from "./dom.js";

const SIMILAR_MOVIES = 6;

async function loadMovie() {
  const movieId = new URLSearchParams(location.search).get("id");
  const [{ movies }, { showtimes }] = await Promise.all([api.movies(), api.showtimes()]);
  const movie = movies.find((candidate) => candidate.id === movieId);
  if (!movie) {
    throw new Error("This movie does not exist. Choose another one on the Movies page.");
  }
  document.title = `${movie.title} | CineVerse`;
  drawMovie(movie);
  drawShowtimes(showtimes.filter((showtime) => showtime.movieId === movieId));

  const others = movies.filter((candidate) => candidate !== movie);
  const sameGenreFirst = others.sort((a, b) => (b.genre === movie.genre) - (a.genre === movie.genre));
  byId("similar-movies").replaceChildren(...sameGenreFirst.slice(0, SIMILAR_MOVIES).map(createMovieCard));
}

function drawMovie(movie) {
  const buttons = [create("a", { className: "button primary", href: "#showtimes" }, "Book tickets")];
  if (movie.trailerUrl) {
    buttons.push(create("button", {
      className: "button", type: "button", onclick: () => playTrailer(movie),
    }, "Watch trailer"));
  }
  byId("movie-details").replaceChildren(...createMovieHero(movie, ...buttons));
}

function drawShowtimes(showtimes) {
  const links = showtimes.map((showtime) => createShowtimeLink(showtime, formatStart(showtime.startsAt),
    `${showtime.theaterName} (${showtime.theaterTypeLabel}), ${showtime.location}`));
  byId("showtime-list").replaceChildren(...(links.length > 0 ? links : ["No showtimes yet."]));
}

/** Uses the player of the desktop window. A normal browser opens the video in a new tab. */
function playTrailer(movie) {
  if (window.desktop) {
    window.desktop.playTrailer(movie.title, movie.trailerUrl);
  } else {
    window.open(movie.trailerUrl);
  }
}

loadMovie().catch((error) => showError(byId("movie-message"), error));
