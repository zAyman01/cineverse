package com.cineverse.service;

import com.cineverse.catalog.Catalog;
import com.cineverse.catalog.ShowtimeView;
import com.cineverse.model.PaymentReceipt;
import com.cineverse.model.Seat;
import com.cineverse.model.SeatView;
import com.cineverse.model.Showtime;
import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingBuilder;
import com.cineverse.pattern.builder.BookingStatus;
import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.pattern.decorator.PopcornAddon;
import com.cineverse.pattern.decorator.PremiumSeatAddon;
import com.cineverse.pattern.decorator.SnackAddon;
import com.cineverse.pattern.decorator.ThreeDAddon;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.pattern.decorator.VipAddon;
import com.cineverse.pattern.observer.AnalyticsAuditObserver;
import com.cineverse.pattern.observer.BookingEvent;
import com.cineverse.pattern.observer.BookingEventManager;
import com.cineverse.pattern.observer.BookingEventType;
import com.cineverse.pattern.observer.LiveSeatBroadcastObserver;
import com.cineverse.pattern.observer.WaitlistNotificationObserver;
import com.cineverse.pattern.strategy.PaymentStrategy;
import com.cineverse.pattern.strategy.PricingStrategy;
import com.cineverse.util.PatternTraceLogger;
import com.cineverse.util.SeedDataLoader;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * Thread-safe Singleton that owns the live showtimes, seat holds and paid bookings.
 *
 * <p>Every seat operation locks the target {@link Showtime}, so a request for several seats either
 * succeeds for all of them or changes none, and two sessions can never hold or book the same seat.
 * Other code must change seats through this class rather than through {@link Seat} directly.
 *
 * <p>Methods report problems with the same exceptions throughout:
 * <ul>
 *   <li>{@link IllegalArgumentException} for missing or invalid input</li>
 *   <li>{@link NoSuchElementException} for an unknown showtime, seat or booking</li>
 *   <li>{@link IllegalStateException} when the seat or booking state does not allow the operation</li>
 * </ul>
 */
// [Pattern: Singleton #1] Single application-wide owner of showtimes, seat holds and bookings.
public class TicketBookingSystem {

    /** How long a seat hold lasts before it expires. */
    public static final long HOLD_SECONDS = 300;

    private static final Map<String, UnaryOperator<TicketComponent>> ADD_ONS = Map.of(
            "popcorn", PopcornAddon::new,
            "3d", ThreeDAddon::new,
            "vip", VipAddon::new,
            "premium-seat", PremiumSeatAddon::new,
            "snack", SnackAddon::new
    );

    private final Catalog catalog = SeedDataLoader.load();
    private final Map<String, Showtime> showtimes = new ConcurrentHashMap<>();
    private final Map<String, BookingConfirmation> bookings = new ConcurrentHashMap<>();
    private final BookingLifecycle lifecycle = new BookingLifecycle();

    private final BookingEventManager eventManager = new BookingEventManager();
    private final LiveSeatBroadcastObserver liveSeatBroadcast = new LiveSeatBroadcastObserver();
    private final WaitlistNotificationObserver waitlist = new WaitlistNotificationObserver();
    private final AnalyticsAuditObserver analytics = new AnalyticsAuditObserver();

    private static final class Holder {
        private static final TicketBookingSystem INSTANCE = new TicketBookingSystem();
    }

    private TicketBookingSystem() {
        eventManager.subscribe(liveSeatBroadcast);
        eventManager.subscribe(waitlist);
        eventManager.subscribe(analytics);
        SessionManager.getInstance().setShowtimeSource(this::getShowtimes);
        PatternTraceLogger.getInstance().record("Singleton", "TicketBookingSystem",
                "TicketBookingSystem instance created with " + catalog.getShowtimeCount() + " showtimes");
    }

    /**
     * Returns the shared application-wide booking system.
     *
     * @return the single instance
     */
    public static TicketBookingSystem getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Returns the catalog that defines the movies, halls and scheduled showtimes. A showtime added
     * to this catalog becomes bookable immediately.
     *
     * @return the shared catalog
     */
    public Catalog getCatalog() {
        return catalog;
    }

    /**
     * Returns every scheduled showtime with its live seats, ordered by start time.
     *
     * @return immutable list of live showtimes
     */
    public List<Showtime> getShowtimes() {
        return catalog.listShowtimes(null, null).stream().map(this::liveShowtime).toList();
    }

    /**
     * Returns the live showtime with the given identifier. Repeated calls return the same instance.
     *
     * @param showtimeId showtime identifier
     * @return the live showtime
     * @throws IllegalArgumentException if the identifier is blank
     * @throws NoSuchElementException   if the showtime is not scheduled
     */
    public Showtime requireShowtime(String showtimeId) {
        String id = requireText(showtimeId, "Showtime ID");
        return catalog.findShowtime(id)
                .map(this::liveShowtime)
                .orElseThrow(() -> new NoSuchElementException("Unknown showtime: " + id));
    }

    /**
     * Returns a consistent snapshot of the seat grid in row-major order.
     *
     * @param showtimeId showtime identifier
     * @return immutable seat snapshots
     * @throws IllegalArgumentException if the identifier is blank
     * @throws NoSuchElementException   if the showtime is unknown
     */
    public List<SeatView> getSeatMap(String showtimeId) {
        Showtime showtime = requireShowtime(showtimeId);
        synchronized (showtime) {
            return snapshot(showtime.getSeatList());
        }
    }

    /**
     * Holds seats for a session for {@link #HOLD_SECONDS}. Either every seat is held or none is.
     * Seats the session already holds have their hold renewed. Publishes one {@code SEAT_HELD}
     * event for each newly held seat.
     *
     * @param showtimeId showtime identifier
     * @param sessionId  session that will own the hold
     * @param seatIds    seat labels; repeated labels count once
     * @return snapshots of the held seats
     * @throws IllegalArgumentException if the session or seat list is missing
     * @throws NoSuchElementException   if the showtime or a seat is unknown
     * @throws IllegalStateException    if a seat is booked or held by another session
     */
    public List<SeatView> holdSeats(String showtimeId, String sessionId, List<String> seatIds) {
        Showtime showtime = requireShowtime(showtimeId);
        String session = requireText(sessionId, "Session ID");
        List<Seat> seats = resolveSeats(showtime, seatIds);
        List<Seat> newlyHeld = new ArrayList<>();
        List<SeatView> held;
        synchronized (showtime) {
            for (Seat seat : seats) {
                SeatView view = SeatView.of(seat);
                if ("BOOKED".equals(view.state())) {
                    throw new IllegalStateException("Seat " + view.seatId() + " is already booked");
                }
                if (view.heldBySessionId() == null) {
                    newlyHeld.add(seat);
                } else if (!session.equals(view.heldBySessionId())) {
                    throw new IllegalStateException(
                            "Seat " + view.seatId() + " is currently held by another session");
                }
            }
            seats.forEach(seat -> seat.hold(session, HOLD_SECONDS));
            held = snapshot(seats);
        }
        for (Seat seat : newlyHeld) {
            publish(BookingEventType.SEAT_HELD, showtime, session, "Seat " + seat.getSeatId() + " held");
        }
        return held;
    }

    /**
     * Releases seats held by a session. Either every seat is released or none is. Publishes one
     * {@code SEAT_RELEASED} event for the whole request.
     *
     * @param showtimeId showtime identifier
     * @param sessionId  session that owns the hold
     * @param seatIds    seat labels; repeated labels count once
     * @return snapshots of the released seats
     * @throws IllegalArgumentException if the session or seat list is missing
     * @throws NoSuchElementException   if the showtime or a seat is unknown
     * @throws IllegalStateException    if the session does not hold every seat
     */
    public List<SeatView> releaseSeats(String showtimeId, String sessionId, List<String> seatIds) {
        Showtime showtime = requireShowtime(showtimeId);
        String session = requireText(sessionId, "Session ID");
        List<Seat> seats = resolveSeats(showtime, seatIds);
        List<SeatView> released;
        synchronized (showtime) {
            requireHeldBy(session, seats);
            for (Seat seat : seats) {
                try {
                    seat.release(session);
                } catch (IllegalStateException ex) {
                    // The hold ran out after the check above, so the seat is already available.
                }
            }
            released = snapshot(seats);
        }
        publish(BookingEventType.SEAT_RELEASED, showtime, session, "Released " + describe(seats));
        return released;
    }

    /**
     * Prices a seat selection without holding or charging anything.
     *
     * @param showtimeId      showtime identifier
     * @param seatIds         seat labels; repeated labels count once
     * @param pricingStrategy pricing rule to apply to every seat
     * @param addOns          add-on keys applied to every ticket ({@code popcorn}, {@code 3d}, {@code vip},
     *                        {@code premium-seat}, {@code snack}); a repeated key is charged each time;
     *                        {@code null} means none
     * @return itemized price
     * @throws IllegalArgumentException if the input is missing or an add-on key is unknown
     * @throws NoSuchElementException   if the showtime or a seat is unknown
     */
    public PriceQuote previewPrice(
            String showtimeId,
            List<String> seatIds,
            PricingStrategy pricingStrategy,
            List<String> addOns) {
        Showtime showtime = requireShowtime(showtimeId);
        return price(showtime, resolveSeats(showtime, seatIds), pricingStrategy, addOns).quote();
    }

    /**
     * Books and pays for seats the session currently holds. The amount is calculated here from the
     * seats, pricing strategy and add-ons. Publishes one {@code BOOKING_CONFIRMED} event.
     *
     * <p>The seats are booked before the payment runs, so a hold cannot expire while the customer is
     * being charged. If the payment fails, the seats go back to the session's hold with the time it
     * had left and the payment exception is rethrown.
     *
     * @param showtimeId      showtime identifier
     * @param sessionId       session that holds the seats
     * @param customerName    name of the paying customer
     * @param seatIds         seat labels; repeated labels count once
     * @param pricingStrategy pricing rule to apply to every seat
     * @param addOns          add-on keys, as in {@link #previewPrice}
     * @param paymentStrategy payment method to charge
     * @return the confirmed booking and its payment receipt
     * @throws IllegalArgumentException if the input is invalid or the payment is rejected
     * @throws NoSuchElementException   if the showtime or a seat is unknown
     * @throws IllegalStateException    if the session does not hold every seat
     */
    public BookingConfirmation confirmBooking(
            String showtimeId,
            String sessionId,
            String customerName,
            List<String> seatIds,
            PricingStrategy pricingStrategy,
            List<String> addOns,
            PaymentStrategy paymentStrategy) {
        Showtime showtime = requireShowtime(showtimeId);
        String session = requireText(sessionId, "Session ID");
        String customer = requireText(customerName, "Customer name");
        if (paymentStrategy == null) {
            throw new IllegalArgumentException("Payment strategy is required");
        }
        List<Seat> seats = resolveSeats(showtime, seatIds);
        BookingConfirmation confirmation;
        synchronized (showtime) {
            requireHeldBy(session, seats);
            PricedOrder order = price(showtime, seats, pricingStrategy, addOns);
            Booking booking = lifecycle.confirm(new BookingBuilder()
                    .customerName(customer)
                    .ticket(order.ticket())
                    .paymentMethod(paymentStrategy.getMethodName())
                    .build());
            PaymentReceipt receipt = bookAndPay(seats, session, customer, order.quote().total(), paymentStrategy);
            confirmation = new BookingConfirmation(booking, showtime.getId(), session,
                    seats.stream().map(Seat::getSeatId).toList(), receipt);
            bookings.put(booking.getBookingId(), confirmation);
        }
        analytics.recordRevenue(confirmation.receipt().getAmount());
        publish(BookingEventType.BOOKING_CONFIRMED, showtime, session,
                "Booking " + confirmation.booking().getBookingId() + " confirmed for " + describe(seats));
        return confirmation;
    }

    /**
     * Cancels a booking and makes its seats available again. Publishes {@code BOOKING_CANCELLED},
     * followed by {@code WAITLIST_ALERT} when sessions are waiting for the showtime.
     *
     * <p>No money is returned, because {@link PaymentStrategy} has no refund operation; recorded
     * revenue is therefore left unchanged.
     *
     * @param bookingId booking identifier
     * @return the booking with status {@link BookingStatus#CANCELLED}
     * @throws IllegalArgumentException if the identifier is blank
     * @throws NoSuchElementException   if the booking is unknown
     * @throws IllegalStateException    if the booking is already cancelled
     */
    public BookingConfirmation cancelBooking(String bookingId) {
        String id = requireText(bookingId, "Booking ID");
        Showtime showtime = requireShowtime(requireBooking(id).showtimeId());
        BookingConfirmation cancelled;
        List<Seat> seats;
        synchronized (showtime) {
            // Read again under the lock, because another request may have cancelled it meanwhile.
            BookingConfirmation current = requireBooking(id);
            cancelled = new BookingConfirmation(lifecycle.cancel(current.booking()), current.showtimeId(),
                    current.sessionId(), current.seatIds(), current.receipt());
            seats = resolveSeats(showtime, current.seatIds());
            seats.forEach(Seat::cancelBooking);
            bookings.put(id, cancelled);
        }
        publish(BookingEventType.BOOKING_CANCELLED, showtime, cancelled.sessionId(),
                "Booking " + id + " cancelled, freeing " + describe(seats));
        int waiting = waitlist.waitlistSize(showtime.getId());
        if (waiting > 0) {
            publish(BookingEventType.WAITLIST_ALERT, showtime, null,
                    "Available again: " + describe(seats) + "; waiting sessions: " + waiting);
        }
        return cancelled;
    }

    /**
     * Looks up a booking made through this system.
     *
     * @param bookingId booking identifier
     * @return the booking, or empty if the identifier is blank or unknown
     */
    public Optional<BookingConfirmation> findBooking(String bookingId) {
        return bookingId == null ? Optional.empty() : Optional.ofNullable(bookings.get(bookingId.trim()));
    }

    /**
     * Returns every booking made through this system, oldest payment first.
     *
     * @return immutable list of bookings, including cancelled ones
     */
    public List<BookingConfirmation> getBookings() {
        return bookings.values().stream()
                .sorted(Comparator.comparing(confirmation -> confirmation.receipt().getTimestamp()))
                .toList();
    }

    /**
     * Adds a session to a showtime's waitlist.
     *
     * @param showtimeId showtime identifier
     * @param sessionId  waiting session
     * @return {@code true} if the session was added, {@code false} if it was already waiting
     * @throws IllegalArgumentException if the showtime or session identifier is blank
     * @throws NoSuchElementException   if the showtime is unknown
     */
    public boolean joinWaitlist(String showtimeId, String sessionId) {
        return waitlist.join(requireShowtime(showtimeId).getId(), sessionId);
    }

    /**
     * Returns the subject that publishes booking events, for subscribing further observers.
     *
     * @return booking event manager
     */
    public BookingEventManager getEventManager() {
        return eventManager;
    }

    /**
     * Returns the observer that forwards events to live listeners such as SSE connections.
     *
     * @return live broadcast observer
     */
    public LiveSeatBroadcastObserver getLiveSeatBroadcast() {
        return liveSeatBroadcast;
    }

    /**
     * Returns the observer that keeps the waitlists and queued alerts.
     *
     * @return waitlist observer
     */
    public WaitlistNotificationObserver getWaitlist() {
        return waitlist;
    }

    /**
     * Returns the observer that counts holds, bookings, cancellations and revenue.
     *
     * @return analytics observer
     */
    public AnalyticsAuditObserver getAnalytics() {
        return analytics;
    }

    private Showtime liveShowtime(ShowtimeView view) {
        return showtimes.computeIfAbsent(view.id(), id -> new Showtime(
                id,
                catalog.requireMovie(view.movieId()),
                catalog.requireTheater(view.theaterId()),
                LocalDateTime.parse(view.startsAt())));
    }

    private BookingConfirmation requireBooking(String bookingId) {
        return findBooking(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Booking not found: " + bookingId));
    }

    private static List<Seat> resolveSeats(Showtime showtime, List<String> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("At least one seat is required");
        }
        return seatIds.stream()
                .map(seatId -> showtime.requireSeat(requireText(seatId, "Seat ID")))
                .distinct()
                .toList();
    }

    private static void requireHeldBy(String sessionId, List<Seat> seats) {
        for (Seat seat : seats) {
            if (!sessionId.equals(seat.getHeldBySessionId())) {
                throw new IllegalStateException("Seat " + seat.getSeatId() + " is not held by this session");
            }
        }
    }

    private static PaymentReceipt bookAndPay(
            List<Seat> seats,
            String sessionId,
            String customerName,
            double amount,
            PaymentStrategy paymentStrategy) {
        Map<Seat, Instant> booked = new LinkedHashMap<>();
        boolean paid = false;
        try {
            for (Seat seat : seats) {
                Instant holdExpiresAt = seat.getHoldExpiresAt();
                seat.confirmBooking(sessionId);
                booked.put(seat, holdExpiresAt);
            }
            PaymentReceipt receipt = paymentStrategy.pay(amount, customerName);
            if (receipt == null) {
                throw new IllegalStateException("Payment did not return a receipt");
            }
            paid = true;
            return receipt;
        } finally {
            if (!paid) {
                booked.forEach((seat, holdExpiresAt) -> restoreHold(seat, sessionId, holdExpiresAt));
            }
        }
    }

    private static void restoreHold(Seat seat, String sessionId, Instant holdExpiresAt) {
        seat.cancelBooking();
        seat.hold(sessionId, HOLD_SECONDS);
        // Put the original expiry back, so a failed payment never extends the hold.
        seat.assignHold(sessionId, holdExpiresAt);
    }

    private static PricedOrder price(
            Showtime showtime,
            List<Seat> seats,
            PricingStrategy pricingStrategy,
            List<String> addOns) {
        if (pricingStrategy == null) {
            throw new IllegalArgumentException("Pricing strategy is required");
        }
        PricingService pricing = new PricingService(pricingStrategy);
        List<TicketComponent> tickets = new ArrayList<>();
        List<PriceQuote.TicketLine> lines = new ArrayList<>();
        for (Seat seat : seats) {
            double seatPrice = pricing.calculateShowtimeSeatPrice(showtime, seat);
            TicketComponent ticket =
                    new BaseMovieTicket(showtime.getMovie().getTitle(), seat.getSeatId(), seatPrice);
            List<PriceQuote.AddOnLine> addOnLines = new ArrayList<>();
            for (String addOn : addOns == null ? List.<String>of() : addOns) {
                String key = requireText(addOn, "Add-on").toLowerCase(Locale.ROOT);
                UnaryOperator<TicketComponent> decorator = ADD_ONS.get(key);
                if (decorator == null) {
                    throw new IllegalArgumentException("Unsupported add-on: " + addOn);
                }
                TicketComponent decorated = decorator.apply(ticket);
                addOnLines.add(new PriceQuote.AddOnLine(
                        key, roundToCents(decorated.getPrice() - ticket.getPrice())));
                ticket = decorated;
            }
            tickets.add(ticket);
            lines.add(new PriceQuote.TicketLine(seat.getSeatId(), seat.getTier(), seatPrice, addOnLines,
                    roundToCents(ticket.getPrice()), ticket.getDescription()));
        }
        TicketComponent groupTicket = new GroupTicket(List.copyOf(tickets));
        return new PricedOrder(groupTicket, new PriceQuote(
                showtime.getId(), pricingStrategy.getStrategyName(), lines, groupTicket.getPrice()));
    }

    private static List<SeatView> snapshot(Iterable<Seat> seats) {
        List<SeatView> views = new ArrayList<>();
        seats.forEach(seat -> views.add(SeatView.of(seat)));
        return List.copyOf(views);
    }

    private static String describe(List<Seat> seats) {
        return seats.stream().map(Seat::getSeatId).collect(Collectors.joining(", ", "seats ", ""));
    }

    // Called outside the showtime lock so a slow observer cannot block seat operations.
    private void publish(BookingEventType type, Showtime showtime, String sessionId, String message) {
        eventManager.notifyObservers(BookingEvent.of(type, showtime.getId(), sessionId, message));
    }

    private static double roundToCents(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }

    private record PricedOrder(TicketComponent ticket, PriceQuote quote) {
    }

    /** Presents the tickets of a multi-seat booking as the single ticket a {@link Booking} holds. */
    private record GroupTicket(List<TicketComponent> tickets) implements TicketComponent {

        @Override
        public String getDescription() {
            return tickets.stream().map(TicketComponent::getDescription).collect(Collectors.joining("; "));
        }

        @Override
        public double getPrice() {
            return roundToCents(tickets.stream().mapToDouble(TicketComponent::getPrice).sum());
        }
    }
}
