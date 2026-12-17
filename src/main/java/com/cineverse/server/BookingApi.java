package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingBuilder;
import com.cineverse.pattern.builder.BookingStatus;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.service.AddOnCustomizer;
import com.cineverse.service.BookingConfirmation;
import com.cineverse.service.BookingRepository;
import com.cineverse.service.TicketBookingSystem;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * Facade over booking controllers and services used by the HTTP transport layer.
 *
 * <p>It combines two kinds of bookings: those created here, which only describe a ticket, and those
 * paid at checkout, which {@link TicketBookingSystem} owns together with their seats. Paid bookings
 * can be listed, printed and cancelled, but no longer changed.
 */
public class BookingApi {

    private final TicketBookingSystem bookingSystem;
    private final BookingRepository repository;
    private final BookingController bookingController;
    private final MyBookingsController myBookingsController;
    private final PrintableTicketController printableTicketController;
    private final AddOnCustomizer addOnCustomizer;

    /**
     * Creates a {@link BookingApi} backed by a fresh thread-safe {@link BookingRepository} and the
     * given booking system.
     *
     * @param bookingSystem owner of the paid bookings, must not be {@code null}
     * @throws IllegalArgumentException if {@code bookingSystem} is {@code null}
     */
    public BookingApi(TicketBookingSystem bookingSystem) {
        if (bookingSystem == null) {
            throw new IllegalArgumentException("Booking system is required");
        }
        this.bookingSystem = bookingSystem;
        this.repository = new BookingRepository();
        this.bookingController = new BookingController(repository);
        this.myBookingsController = new MyBookingsController(repository);
        this.printableTicketController = new PrintableTicketController();
        this.addOnCustomizer = new AddOnCustomizer();
    }

    /**
     * Creates and stores a new {@link BookingStatus#PENDING} booking.
     *
     * @param customerName  customer name
     * @param movieName     movie title
     * @param seatNumber    seat label
     * @param basePrice     base ticket price
     * @param paymentMethod payment method label
     * @return created booking
     */
    public Booking createBooking(
            String customerName,
            String movieName,
            String seatNumber,
            double basePrice,
            String paymentMethod) {
        return bookingController.createBooking(
                customerName,
                movieName,
                seatNumber,
                basePrice,
                paymentMethod
        );
    }

    /**
     * Confirms an existing booking.
     *
     * @param bookingId booking identifier
     * @return confirmed booking
     * @throws IllegalStateException if the booking was already paid at checkout
     */
    public Booking confirmBooking(String bookingId) {
        if (isPaid(bookingId)) {
            throw new IllegalStateException("Booking was already paid at checkout");
        }
        return bookingController.confirmBooking(bookingId);
    }

    /**
     * Cancels an existing booking. Cancelling a paid booking also makes its seats available again.
     *
     * @param bookingId booking identifier
     * @return cancelled booking
     */
    public Booking cancelBooking(String bookingId) {
        if (isPaid(bookingId)) {
            return bookingSystem.cancelBooking(bookingId).booking();
        }
        return bookingController.cancelBooking(bookingId);
    }

    /**
     * Retrieves a booking by identifier, or {@code null} if not found.
     *
     * @param bookingId booking identifier
     * @return matching booking, or {@code null}
     */
    public Booking getBooking(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID is required");
        }
        return bookingSystem.findBooking(bookingId)
                .map(BookingConfirmation::booking)
                .orElseGet(() -> bookingController.getBooking(bookingId));
    }

    /**
     * Returns whether a booking was paid at checkout.
     *
     * @param bookingId booking identifier
     * @return {@code true} if {@link TicketBookingSystem} owns the booking
     */
    public boolean isPaid(String bookingId) {
        return bookingSystem.findBooking(bookingId).isPresent();
    }

    /**
     * Returns an immutable snapshot of all bookings, paid bookings last.
     *
     * @return list of bookings
     */
    public List<Booking> getAllBookings() {
        return Stream.concat(
                myBookingsController.getAllBookings().stream(),
                bookingSystem.getBookings().stream().map(BookingConfirmation::booking)
        ).toList();
    }

    /**
     * Renders a printable ticket receipt for an existing booking.
     *
     * @param bookingId booking identifier
     * @return formatted ticket receipt
     * @throws IllegalArgumentException if {@code bookingId} is null or blank
     * @throws NoSuchElementException   if no booking exists for {@code bookingId}
     */
    public String printTicket(String bookingId) {
        Booking booking = requireBooking(bookingId);
        return printableTicketController.printTicket(booking);
    }

    /**
     * Adds a popcorn add-on to an existing booking.
     *
     * @param bookingId booking identifier
     * @return updated booking
     */
    public Booking addPopcorn(String bookingId) {
        return applyAddon(bookingId, addOnCustomizer::addPopcorn);
    }

    /**
     * Adds a 3D viewing add-on to an existing booking.
     *
     * @param bookingId booking identifier
     * @return updated booking
     */
    public Booking addThreeD(String bookingId) {
        return applyAddon(bookingId, addOnCustomizer::addThreeD);
    }

    /**
     * Adds a VIP upgrade add-on to an existing booking.
     *
     * @param bookingId booking identifier
     * @return updated booking
     */
    public Booking addVip(String bookingId) {
        return applyAddon(bookingId, addOnCustomizer::addVip);
    }

    /**
     * Adds a premium seat upgrade add-on to an existing booking.
     *
     * @param bookingId booking identifier
     * @return updated booking
     */
    public Booking addPremiumSeat(String bookingId) {
        return applyAddon(bookingId, addOnCustomizer::addPremiumSeat);
    }

    /**
     * Adds a snack add-on to an existing booking.
     *
     * @param bookingId booking identifier
     * @return updated booking
     */
    public Booking addSnack(String bookingId) {
        return applyAddon(bookingId, addOnCustomizer::addSnack);
    }

    private Booking requireBooking(String bookingId) {
        Booking booking = getBooking(bookingId);
        if (booking == null) {
            throw new NoSuchElementException("Booking not found: " + bookingId);
        }
        return booking;
    }

    private Booking applyAddon(String bookingId, UnaryOperator<TicketComponent> customizer) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID is required");
        }
        if (isPaid(bookingId)) {
            throw new IllegalStateException("Cannot add add-ons to a booking that is already paid");
        }
        synchronized (repository) {
            Booking booking = requireBooking(bookingId);
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                throw new IllegalStateException("Cannot add add-ons to a cancelled booking");
            }
            TicketComponent updatedTicket = customizer.apply(booking.getTicket());
            Booking updatedBooking = new BookingBuilder()
                    .bookingId(booking.getBookingId())
                    .customerName(booking.getCustomerName())
                    .ticket(updatedTicket)
                    .paymentMethod(booking.getPaymentMethod())
                    .status(booking.getStatus())
                    .build();
            repository.save(updatedBooking);
            return updatedBooking;
        }
    }
}
