/** Movie and showtime elements that several pages use. */
import { create, formatDuration, formatPrice } from "./dom.js";

/** Shows the color of the genre until the whole image is loaded. Without internet, the color stays. */
export function createPoster(movie) {
  const poster = create("div", { className: `poster genre-${movie.genre}` });
  if (movie.posterUrl) {
    const image = create("img", { src: movie.posterUrl, alt: "" });
    image.addEventListener("load", () => poster.append(image));
  }
  return poster;
}

/** A poster with the title. Clicking anywhere on it opens the page of the movie. */
export function createMovieCard(movie) {
  return create("a", { className: "movie-card", href: `/movie.html?id=${movie.id}` },
    createPoster(movie),
    create("strong", {}, movie.title),
    create("span", {}, `${movie.genreLabel}, ${formatDuration(movie.durationMinutes)}`));
}

/** The poster, title and facts of one movie in large, followed by the given buttons. */
export function createMovieHero(movie, ...buttons) {
  const facts = [movie.genreLabel, `rated ${movie.ageRating}`, formatDuration(movie.durationMinutes)];
  if (movie.releaseYear) {
    facts.push(`released ${movie.releaseYear}`);
  }
  if (movie.largeFormatPreferred) {
    facts.push("best on a large screen");
  }
  return [createPoster(movie), create("div", { className: "hero-text" },
    create("h1", {}, movie.title),
    create("p", {}, facts.join(", ")),
    create("p", { className: "story" }, movie.description),
    create("p", {}, movie.director ? `Directed by ${movie.director}` : ""),
    create("div", { className: "button-row" }, ...buttons))];
}

/** A link to the seat map of a showtime. */
export function createShowtimeLink(showtime, title, details) {
  return create("a", { className: "showtime", href: `/seats.html?showtime=${showtime.id}` },
    create("strong", {}, title),
    create("strong", {}, formatPrice(showtime.price)),
    create("span", {}, details),
    create("span", {}, showtime.availableSeats > 0 ? `${showtime.availableSeats} seats left` : "Sold out"));
}
