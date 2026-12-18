/** Draws the header that every page shares. */
import { create } from "./dom.js";

const PAGES = [
  ["/", "Home"],
  ["/movies.html", "Movies"],
  ["/halls.html", "Halls"],
  ["/bookings.html", "My Bookings"],
  ["/profile.html", "Profile"],
  ["/dashboard.html", "Dashboard"],
];

/** Pages without their own link in the header, and the link they belong to. */
const PARENT_PAGES = { "/movie.html": "/movies.html", "/seats.html": "/movies.html" };

const currentPage = PARENT_PAGES[location.pathname] ?? location.pathname;

document.body.prepend(create("header", { className: "site-header" },
  create("a", { className: "brand", href: "/" }, "CineVerse"),
  create("nav", { ariaLabel: "Main" }, ...PAGES.map(([path, label]) =>
    create("a", { href: path, ariaCurrent: path === currentPage ? "page" : null }, label))),
  create("button", { className: "button", id: "inspector-toggle", type: "button", ariaExpanded: "false" },
    "Under the hood")));
