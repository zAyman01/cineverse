package com.cineverse.service;

import com.cineverse.catalog.Catalog;
import com.cineverse.model.PaymentReceipt;
import com.cineverse.model.Seat;
import com.cineverse.model.SeatView;
import com.cineverse.model.Showtime;
import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingBuilder;
import com.cineverse.pattern.builder.BookingStatus;
import com.cineverse.pattern.decorator.AddOn;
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
import com.cineverse.util.Validate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * The heart of the application: holds, releases, sells and cancels seats.
 *
 * <p><b>Order of a purchase:</b> {@link #holdSeats} reserves the seats for a few minutes,
 * {@link #previewPrice} shows the price, and {@link #confirmBooking} pays and books.
 *
 * <p><b>Thread safety:</b> every change locks its {@link Showtime}. A request for several seats
 * therefore changes all of them or none, and two customers can never get the same seat. Other code
 * must change seats through this class and never through {@link Seat} directly.
 *
 * <p><b>Errors:</b> all methods use the same exceptions.
 * <ul>
 *   <li>{@link IllegalArgumentException}: a value is missing or invalid</li>
 *   <li>{@link NoSuchElementException}: the showtime, seat or booking does not exist</li>
 *   <li>{@link IllegalStateException}: the seat or booking is not in the right state</li>
 * </ul>
 */
// [Pattern: Singleton #1] The only owner of the catalog, seat holds and paid bookings.
public class TicketBookingSystem {

    /** How long a seat hold lasts before it expires. */
    public static final long HOLD_SECONDS = 300;

    private final Catalog catalog = SeedDataLoader.load();
    private final Map<String, BookingConfirmation> bookings = new ConcurrentHashMap<>();

    private final BookingEventManager eventManager = new BookingEventManager();
    private final LiveSeatBroadcastObserver liveSeatBroadcast = new LiveSeatBroadcastObserver();
    private final WaitlistNotificationObserver waitlist = new WaitlistNotificationObserver();
    private final AnalyticsAuditObserver analytics = new AnalyticsAuditObserver();

    /** Java loads this class on first use and only once, which makes the Singleton lazy and thread safe. */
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
     * Returns the only instance.
     *
     * @return the shared booking system
     */
    public static TicketBookingSystem getInstance() {
        return Holder.INSTANCE;
    }

    // ---------- Showtimes and seats ----------

    /**
     * Returns the catalog of movies, halls and showtimes.
     *
     * @return the shared catalog
     */
    public Catalog getCatalog() {
        return catalog;
    }

    /**
     * Returns every showtime, ordered by start time.
     *
     * @return all showtimes
     */
    public List<Showtime> getShowtimes() {
        return catalog.listShowtimes(null, null);
    }

    /**
     * Returns a showtime by its identifier.
     *
     * @param showtimeId showtime identifier
     * @return the showtime
     */
    public Showtime requireShowtime(String showtimeId) {
        return catalog.requireShowtime(showtimeId);
    }

    /**
     * Returns the current state of every seat, row by row.
     *
     * @param showtimeId showtime identifier
     * @return copies of the seats
     */
    public List<SeatView> getSeatMap(String showtimeId) {
        Showtime showtime = requireShowtime(showtimeId);
        synchronized (showtime) {
            return copyOf(showtime.getSeats());
        }
    }

    /**
     * Holds seats for a session for {@link #HOLD_SECONDS}. Seats the session already holds are
     * renewed. Publishes one {@code SEAT_HELD} event for each newly held seat.
     *
     * @param showtimeId showtime identifier
     * @param sessionId  session that wants the seats
     * @param seatIds    seat labels; repeated labels count once
     * @return copies of the held seats
     * @throws IllegalStateException if a seat is booked or held by another session; no seat is held then
     */
    public List<SeatView> holdSeats(String showtimeId, String sessionId, List<String> seatIds) {
        Showtime showtime = requireShowtime(showtimeId);
        String session = Validate.requireText(sessionId, "Session ID");
        List<Seat> seats = findSeats(showtime, seatIds);
        List<Seat> newlyHeldSeats;
        List<SeatView> heldSeats;
        synchronized (showtime) {
            newlyHeldSeats = seats.stream().filter(Seat::isAvailable).toList();
            for (Seat seat : seats) {
                if (!newlyHeldSeats.contains(seat) && !session.equals(seat.getHeldBySessionId())) {
                    throw new IllegalStateException(
                            "Seat " + seat.getSeatId() + " is already booked or held by another customer");
                }
            }
            seats.forEach(seat -> seat.hold(session, HOLD_SECONDS));
            heldSeats = copyOf(seats);
        }
        for (Seat seat : newlyHeldSeats) {
            publish(BookingEventType.SEAT_HELD, showtime, session, "Seat " + seat.getSeatId() + " held");
        }
        return heldSeats;
    }

    /**
     * Releases seats a session holds. Publishes one {@code SEAT_RELEASED} event.
     *
     * @param showtimeId showtime identifier
     * @param sessionId  session that holds the seats
     * @param seatIds    seat labels; repeated labels count once
     * @return copies of the released seats
     * @throws IllegalStateException if the session does not hold every seat; no seat is released then
     */
    public List<SeatView> releaseSeats(String showtimeId, String sessionId, List<String> seatIds) {
        Showtime showtime = requireShowtime(showtimeId);
        String session = Validate.requireText(sessionId, "Session ID");
        List<Seat> seats = findSeats(showtime, seatIds);
        List<SeatView> releasedSeats;
        synchronized (showtime) {
            requireHeldBy(session, seats);
            for (Seat seat : seats) {
                try {
                    seat.release(session);
                } catch (IllegalStateException ex) {
                    // The hold ran out after the check above, so the seat is already available.
                }
            }
            releasedSeats = copyOf(seats);
        }
        publish(BookingEventType.SEAT_RELEASED, showtime, session, "Released " + describe(seats));
        return releasedSeats;
    }

    // ---------- Pricing, payment and bookings ----------

    /**
     * Calculates the price of an order without holding or charging anything.
     *
     * @param showtimeId      showtime identifier
     * @param seatIds         seat labels; repeated labels count once
     * @param pricingStrategy pricing rule for every seat
     * @param addOnKeys       add-ons for every ticket, see {@link AddOn}; {@code null} means none
     * @return itemized price
     */
    public PriceQuote previewPrice(
            String showtimeId,
            List<String> seatIds,
            PricingStrategy pricingStrategy,
            List<String> addOnKeys) {
        Showtime showtime = requireShowtime(showtimeId);
        return priceOrder(showtime, findSeats(showtime, seatIds), pricingStrategy, addOnKeys).quote();
    }

    /**
     * Pays for seats the session holds and books them. The amount is always calculated here and
     * never taken from the customer. Publishes one {@code BOOKING_CONFIRMED} event.
     *
     * <p>If the payment fails, the seats stay held with the time they had left.
     *
     * @param showtimeId      showtime identifier
     * @param sessionId       session that holds the seats
     * @param customerName    name of the paying customer
     * @param seatIds         seat labels; repeated labels count once
     * @param pricingStrategy pricing rule for every seat
     * @param addOnKeys       add-ons for every ticket, see {@link AddOn}; {@code null} means none
     * @param paymentStrategy payment method to charge
     * @return the confirmed booking with its receipt
     * @throws IllegalArgumentException if a value is invalid or the payment is refused
     * @throws IllegalStateException    if the session does not hold every seat
     */
    public BookingConfirmation confirmBooking(
            String showtimeId,
            String sessionId,
            String customerName,
            List<String> seatIds,
            PricingStrategy pricingStrategy,
            List<String> addOnKeys,
            PaymentStrategy paymentStrategy) {
        Showtime showtime = requireShowtime(showtimeId);
        String session = Validate.requireText(sessionId, "Session ID");
        String customer = Validate.requireText(customerName, "Customer name");
        Validate.requirePresent(paymentStrategy, "Payment strategy");
        List<Seat> seats = findSeats(showtime, seatIds);

        BookingConfirmation confirmation;
        synchronized (showtime) {
            requireHeldBy(session, seats);
            PricingService.PricedOrder order = priceOrder(showtime, seats, pricingStrategy, addOnKeys);
            Booking booking = new BookingBuilder()
                    .customerName(customer)
                    .ticket(order.ticket())
                    .paymentMethod(paymentStrategy.getMethodName())
                    .status(BookingStatus.CONFIRMED)
                    .build();
            PaymentReceipt receipt = bookAndPay(seats, session, customer, order.quote().total(), paymentStrategy);
            confirmation = new BookingConfirmation(booking, showtime.getId(), session,
                    seats.stream().map(Seat::getSeatId).toList(), receipt);
            bookings.put(booking.getBookingId(), confirmation);
        }

        analytics.recordRevenue(confirmation.receipt().amount());
        publish(BookingEventType.BOOKING_CONFIRMED, showtime, session,
                "Booking " + confirmation.booking().getBookingId() + " confirmed for " + describe(seats));
        return confirmation;
    }

    /**
     * Cancels a paid booking and makes its seats available again. Publishes
     * {@code BOOKING_CANCELLED}, and {@code WAITLIST_ALERT} when somebody waits for the showtime.
     *
     * <p>No money is returned, because {@link PaymentStrategy} has no refund operation.
     *
     * @param bookingId booking identifier
     * @return the cancelled booking
     * @throws IllegalStateException if the booking is already cancelled
     */
    public BookingConfirmation cancelBooking(String bookingId) {
        Showtime showtime = requireShowtime(requireBooking(bookingId).showtimeId());
        BookingConfirmation cancelled;
        List<Seat> seats;
        synchronized (showtime) {
            // Read again under the lock, because another request may have cancelled it meanwhile.
            cancelled = requireBooking(bookingId).cancel();
            seats = findSeats(showtime, cancelled.seatIds());
            seats.forEach(Seat::cancelBooking);
            bookings.put(cancelled.booking().getBookingId(), cancelled);
        }
        publish(BookingEventType.BOOKING_CANCELLED, showtime, cancelled.sessionId(),
                "Booking " + cancelled.booking().getBookingId() + " cancelled, freeing " + describe(seats));
        int waiting = waitlist.waitlistSize(showtime.getId());
        if (waiting > 0) {
            publish(BookingEventType.WAITLIST_ALERT, showtime, null,
                    "Available again: " + describe(seats) + "; waiting sessions: " + waiting);
        }
        return cancelled;
    }

    /**
     * Looks for a paid booking.
     *
     * @param bookingId booking identifier
     * @return the booking, or empty if the identifier is missing or unknown
     */
    public Optional<BookingConfirmation> findBooking(String bookingId) {
        return bookingId == null ? Optional.empty() : Optional.ofNullable(bookings.get(bookingId.trim()));
    }

    /**
     * Returns a paid booking.
     *
     * @param bookingId booking identifier
     * @return the booking
     */
    public BookingConfirmation requireBooking(String bookingId) {
        return findBooking(Validate.requireText(bookingId, "Booking ID"))
                .orElseThrow(() -> new NoSuchElementException("Booking not found: " + bookingId));
    }

    /**
     * Returns every paid booking, oldest first.
     *
     * @return all paid bookings, including cancelled ones
     */
    public List<BookingConfirmation> getBookings() {
        return bookings.values().stream()
                .sorted(Comparator.comparing(confirmation -> confirmation.receipt().timestamp()))
                .toList();
    }

    // ---------- Observers ----------

    /**
     * Adds a session to the waitlist of a showtime.
     *
     * @param showtimeId showtime identifier
     * @param sessionId  waiting session
     * @return {@code true} if the session was added, {@code false} if it was already waiting
     */
    public boolean joinWaitlist(String showtimeId, String sessionId) {
        return waitlist.join(requireShowtime(showtimeId).getId(), sessionId);
    }

    /**
     * Returns the subject that publishes booking events, so more observers can subscribe.
     *
     * @return booking event manager
     */
    public BookingEventManager getEventManager() {
        return eventManager;
    }

    /**
     * Returns the observer that forwards events to open browser pages.
     *
     * @return live broadcast observer
     */
    public LiveSeatBroadcastObserver getLiveSeatBroadcast() {
        return liveSeatBroadcast;
    }

    /**
     * Returns the observer that keeps the waitlists and their alerts.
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

    /** Call this outside the showtime lock, so a slow observer cannot block other customers. */
    private void publish(BookingEventType type, Showtime showtime, String sessionId, String message) {
        eventManager.notifyObservers(BookingEvent.of(type, showtime.getId(), sessionId, message));
    }

    // ---------- Helpers ----------

    private static PricingService.PricedOrder priceOrder(
            Showtime showtime, List<Seat> seats, PricingStrategy pricingStrategy, List<String> addOnKeys) {
        List<AddOn> addOns = addOnKeys == null ? List.of() : addOnKeys.stream().map(AddOn::fromKey).toList();
        return new PricingService(pricingStrategy).priceOrder(showtime, seats, addOns);
    }

    /**
     * Books the seats first and charges second, so a hold cannot run out during the payment. If
     * anything fails, every seat goes back to the hold it had.
     */
    private static PaymentReceipt bookAndPay(
            List<Seat> seats, String sessionId, String customerName, double amount, PaymentStrategy paymentStrategy) {
        Map<Seat, Instant> holdEndBySeat = new LinkedHashMap<>();
        boolean paid = false;
        try {
            for (Seat seat : seats) {
                Instant holdExpiresAt = seat.getHoldExpiresAt();
                seat.confirmBooking(sessionId);
                holdEndBySeat.put(seat, holdExpiresAt);
            }
            PaymentReceipt receipt = paymentStrategy.pay(amount, customerName);
            if (receipt == null) {
                throw new IllegalStateException("Payment did not return a receipt");
            }
            paid = true;
            return receipt;
        } finally {
            if (!paid) {
                holdEndBySeat.forEach((seat, holdExpiresAt) -> restoreHold(seat, sessionId, holdExpiresAt));
            }
        }
    }

    private static void restoreHold(Seat seat, String sessionId, Instant holdExpiresAt) {
        seat.cancelBooking();
        seat.hold(sessionId, HOLD_SECONDS);
        // Put the original end back, so a failed payment never extends the hold.
        seat.assignHold(sessionId, holdExpiresAt);
    }

    private static List<Seat> findSeats(Showtime showtime, List<String> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("At least one seat is required");
        }
        return seatIds.stream().map(showtime::requireSeat).distinct().toList();
    }

    private static void requireHeldBy(String sessionId, List<Seat> seats) {
        for (Seat seat : seats) {
            if (!sessionId.equals(seat.getHeldBySessionId())) {
                throw new IllegalStateException("Seat " + seat.getSeatId() + " is not held by this session");
            }
        }
    }

    private static List<SeatView> copyOf(Collection<Seat> seats) {
        List<SeatView> copies = new ArrayList<>();
        seats.forEach(seat -> copies.add(SeatView.of(seat)));
        return List.copyOf(copies);
    }

    private static String describe(List<Seat> seats) {
        return seats.stream().map(Seat::getSeatId).collect(Collectors.joining(", ", "seats ", ""));
    }
}
