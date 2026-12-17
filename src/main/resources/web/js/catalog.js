/**
 * Catalog page controller: loads movies, halls and showtimes from the REST API,
 * applies the filters and posts the admin forms.
 */
const state = {
  theaters: [],
  genres: [],
  types: [],
  movies: [],
  showtimes: [],
};

const view = {
  pill: document.getElementById("status-pill"),
  statusText: document.getElementById("status-text"),
  search: document.getElementById("search-input"),
  genreFilter: document.getElementById("genre-filter"),
  typeFilter: document.getElementById("type-filter"),
  movieGrid: document.getElementById("movie-grid"),
  movieSummary: document.getElementById("movie-summary"),
  showtimeList: document.getElementById("showtime-list"),
  adminModal: document.getElementById("admin-modal"),
  openAdmin: document.getElementById("open-admin"),
  movieForm: document.getElementById("movie-form"),
  theaterForm: document.getElementById("theater-form"),
  showtimeForm: document.getElementById("showtime-form"),
  movieGenre: document.getElementById("movie-genre"),
  theaterType: document.getElementById("theater-type"),
  showtimeMovie: document.getElementById("showtime-movie"),
  showtimeTheater: document.getElementById("showtime-theater"),
  movieMessage: document.getElementById("movie-message"),
  theaterMessage: document.getElementById("theater-message"),
  showtimeMessage: document.getElementById("showtime-message"),
};

async function request(path, options = {}) {
  const response = await fetch(path, { cache: "no-store", ...options });
  const text = await response.text();
  let payload = null;
  if (text) {
    try {
      payload = JSON.parse(text);
    } catch (error) {
      payload = null;
    }
  }
  if (!response.ok) {
    throw new Error(payload?.error ?? `Request failed with HTTP ${response.status}`);
  }
  return payload;
}

function setStatus(ok, message) {
  view.pill.classList.toggle("ok", ok);
  view.pill.classList.toggle("error", !ok);
  view.statusText.textContent = message;
}

function formatPrice(value) {
  return `${Number(value).toFixed(2)} EGP`;
}

function formatDuration(minutes) {
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  if (hours === 0) {
    return `${rest}m`;
  }
  return rest === 0 ? `${hours}h` : `${hours}h ${rest}m`;
}

function formatStart(startsAt) {
  const parsed = new Date(startsAt);
  if (Number.isNaN(parsed.getTime())) {
    return startsAt;
  }
  return parsed.toLocaleString("en-GB", {
    weekday: "short",
    day: "2-digit",
    month: "short",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function fillSelect(select, options, placeholder) {
  select.replaceChildren();
  if (placeholder) {
    const first = document.createElement("option");
    first.value = "";
    first.textContent = placeholder;
    select.append(first);
  }
  for (const option of options) {
    const item = document.createElement("option");
    item.value = option.value;
    item.textContent = option.label;
    select.append(item);
  }
}

function badge(text, extraClass) {
  const element = document.createElement("span");
  element.className = extraClass ? `badge ${extraClass}` : "badge";
  element.textContent = text;
  return element;
}

function renderMovies(movies) {
  view.movieGrid.replaceChildren();

  if (movies.length === 0) {
    const empty = document.createElement("div");
    empty.className = "empty-state";
    empty.textContent = "No movie matches these filters.";
    view.movieGrid.append(empty);
    view.movieSummary.textContent = "0 movies";
    return;
  }

  for (const movie of movies) {
    const card = document.createElement("article");
    card.className = "movie-card";

    const head = document.createElement("div");
    head.className = "movie-head";

    const title = document.createElement("h3");
    title.className = "movie-title";
    title.textContent = movie.title;

    const id = document.createElement("span");
    id.className = "movie-id";
    id.textContent = movie.id;

    head.append(title, id);

    const badges = document.createElement("div");
    badges.className = "badge-row";
    badges.append(badge(movie.genreLabel, "genre"), badge(movie.ageRating));
    if (movie.familyFriendly) {
      badges.append(badge("Family", "family"));
    }
    if (movie.largeFormatPreferred) {
      badges.append(badge("Large format", "large"));
    }

    const meta = document.createElement("div");
    meta.className = "movie-meta";

    const duration = document.createElement("span");
    duration.textContent = formatDuration(movie.durationMinutes);

    const price = document.createElement("span");
    price.className = "movie-price";
    price.textContent = formatPrice(movie.basePrice);

    meta.append(duration, price);
    card.append(head, badges, meta);
    view.movieGrid.append(card);
  }

  view.movieSummary.textContent = `${movies.length} ${movies.length === 1 ? "movie" : "movies"}`;
}

function renderShowtimes(showtimes) {
  view.showtimeList.replaceChildren();

  if (showtimes.length === 0) {
    const empty = document.createElement("div");
    empty.className = "empty-state";
    empty.textContent = "No showtime scheduled for this format yet.";
    view.showtimeList.append(empty);
    return;
  }

  for (const showtime of showtimes) {
    const row = document.createElement("article");
    row.className = "showtime-row";

    const titleCell = document.createElement("div");
    const title = document.createElement("div");
    title.className = "showtime-title";
    title.textContent = showtime.movieTitle;
    const sub = document.createElement("div");
    sub.className = "showtime-sub";
    sub.textContent = `${showtime.genreLabel} · ${formatDuration(showtime.durationMinutes)}`;
    titleCell.append(title, sub);

    const hallCell = document.createElement("div");
    const hall = document.createElement("div");
    hall.className = "showtime-title";
    hall.textContent = showtime.theaterName;
    const hallSub = document.createElement("div");
    hallSub.className = "showtime-sub";
    hallSub.textContent = `${showtime.theaterTypeLabel} · ${showtime.capacity} seats`;
    hallCell.append(hall, hallSub);

    const when = document.createElement("div");
    when.className = "showtime-when";
    when.textContent = formatStart(showtime.startsAt);

    const price = document.createElement("div");
    price.className = "showtime-price";
    price.textContent = formatPrice(showtime.price);

    const seats = document.createElement("a");
    seats.className = "btn showtime-seats";
    seats.href = `/?showtime=${encodeURIComponent(showtime.id)}#seats`;
    seats.textContent = "Choose seats";
    seats.setAttribute("aria-label", `Choose seats for ${showtime.movieTitle}, ${formatStart(showtime.startsAt)}`);

    row.append(titleCell, hallCell, when, price, seats);
    view.showtimeList.append(row);
  }
}

function visibleShowtimes() {
  const type = view.typeFilter.value;
  if (!type) {
    return state.showtimes;
  }
  return state.showtimes.filter((showtime) => showtime.theaterType === type);
}

async function loadMovies() {
  const query = new URLSearchParams();
  if (view.search.value.trim()) {
    query.set("q", view.search.value.trim());
  }
  if (view.genreFilter.value) {
    query.set("genre", view.genreFilter.value);
  }
  const suffix = query.toString() ? `?${query.toString()}` : "";
  const payload = await request(`/api/movies${suffix}`);
  state.genres = payload.genres ?? [];
  state.movies = payload.movies ?? [];
  renderMovies(state.movies);
}

async function loadTheaters() {
  const selectedType = view.typeFilter.value;
  const payload = await request("/api/theaters");
  state.types = payload.types ?? [];
  state.theaters = payload.theaters ?? [];
  fillSelect(view.typeFilter, state.types.map((type) => ({ value: type.name, label: type.label })), "All formats");
  if (selectedType && state.types.some((type) => type.name === selectedType)) {
    view.typeFilter.value = selectedType;
  }
  fillSelect(view.theaterType, state.types.map((type) => ({ value: type.name, label: type.label })), null);
  fillSelect(view.showtimeTheater, state.theaters.map((hall) => ({ value: hall.id, label: `${hall.name} · ${hall.typeLabel}` })), null);
  return payload;
}

async function loadShowtimes() {
  const payload = await request("/api/showtimes");
  state.showtimes = payload.showtimes ?? [];
  renderShowtimes(visibleShowtimes());
}

async function loadCatalog() {
  try {
    const [movies] = await Promise.all([request("/api/movies"), loadTheaters(), loadShowtimes()]);
    state.genres = movies.genres ?? [];
    fillSelect(view.genreFilter, state.genres.map((genre) => ({ value: genre.name, label: genre.label })), "All genres");
    fillSelect(view.movieGenre, state.genres.map((genre) => ({ value: genre.name, label: genre.label })), null);
    fillSelect(view.showtimeMovie, (movies.movies ?? []).map((movie) => ({ value: movie.id, label: `${movie.title} (${movie.genreLabel})` })), null);
    state.movies = movies.movies ?? [];
    renderMovies(state.movies);
    setStatus(true, `Catalog online · ${state.movies.length} movies`);
  } catch (error) {
    setStatus(false, `Catalog offline (${error.message})`);
    view.movieGrid.replaceChildren(emptyCard("Could not reach /api/movies. Start Main.java and refresh."));
    view.showtimeList.replaceChildren(emptyCard("Could not reach /api/showtimes."));
  }
}

function emptyCard(message) {
  const element = document.createElement("div");
  element.className = "empty-state";
  element.textContent = message;
  return element;
}

function showMessage(element, text, ok) {
  element.textContent = text;
  element.classList.toggle("ok", ok);
  element.classList.toggle("error", !ok);
}

let searchTimer = null;

view.search.addEventListener("input", () => {
  clearTimeout(searchTimer);
  searchTimer = setTimeout(() => {
    loadMovies().catch((error) => setStatus(false, error.message));
  }, 220);
});

view.genreFilter.addEventListener("change", () => {
  loadMovies().catch((error) => setStatus(false, error.message));
});

view.typeFilter.addEventListener("change", () => renderShowtimes(visibleShowtimes()));

view.openAdmin.addEventListener("click", () => {
  view.adminModal.showModal();
});

document.querySelectorAll(".tab").forEach((tab) => {
  tab.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach((item) => item.classList.toggle("active", item === tab));
    document.querySelectorAll(".admin-panel").forEach((panel) => {
      panel.classList.toggle("active", panel.id === tab.dataset.panel);
    });
  });
});

view.movieForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = new FormData(view.movieForm);
  const body = {
    title: data.get("title"),
    genre: data.get("genre"),
    durationMinutes: Number(data.get("durationMinutes")),
    basePrice: Number(data.get("basePrice")),
  };
  const rating = String(data.get("ageRating") ?? "").trim();
  if (rating) {
    body.ageRating = rating;
  }
  try {
    const created = await request("/api/movies", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    showMessage(view.movieMessage, `${created.title} added as ${created.id}.`, true);
    view.movieForm.reset();
    await refreshAll();
  } catch (error) {
    showMessage(view.movieMessage, error.message, false);
  }
});

view.theaterForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = new FormData(view.theaterForm);
  const body = {
    name: data.get("name"),
    type: data.get("type"),
    location: data.get("location"),
  };
  try {
    const created = await request("/api/theaters", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    showMessage(view.theaterMessage, `${created.name} added as ${created.id}.`, true);
    view.theaterForm.reset();
    await refreshAll();
  } catch (error) {
    showMessage(view.theaterMessage, error.message, false);
  }
});

view.showtimeForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const data = new FormData(view.showtimeForm);
  const body = {
    movieId: data.get("movieId"),
    theaterId: data.get("theaterId"),
    startsAt: data.get("startsAt"),
  };
  try {
    const created = await request("/api/showtimes", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    showMessage(view.showtimeMessage, `${created.movieTitle} scheduled in ${created.theaterName}.`, true);
    await refreshAll();
  } catch (error) {
    showMessage(view.showtimeMessage, error.message, false);
  }
});

async function refreshAll() {
  const allMoviesPayload = await request("/api/movies");
  const allMovies = allMoviesPayload.movies ?? [];
  fillSelect(view.showtimeMovie, allMovies.map((movie) => ({ value: movie.id, label: `${movie.title} (${movie.genreLabel})` })), null);
  await Promise.all([loadMovies(), loadTheaters(), loadShowtimes()]);
  setStatus(true, `Catalog online · ${allMovies.length} movies`);
}

loadCatalog();
