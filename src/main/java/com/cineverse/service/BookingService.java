package com.cineverse.service;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingBuilder;
import com.cineverse.pattern.decorator.AddOn;
import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.util.Validate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Manages everything on the My Bookings page. There are two kinds of bookings:
 * <ul>
 *   <li><b>Paid</b> bookings come from checkout and belong to {@link TicketBookingSystem}, because
 *       they own real seats. They can be listed, printed and cancelled, but not changed.</li>
 *   <li><b>Unpaid</b> bookings are created here and only describe a ticket. They can also be
 *       confirmed and extended with add-ons.</li>
 * </ul>
 */
public class BookingService {

    private final TicketBookingSystem bookingSystem;
    private final Map<String, Booking> unpaidBookings = new LinkedHashMap<>();

    /**
     * Creates the service.
     *
     * @param bookingSystem owner of the paid bookings
     * @throws IllegalArgumentException if the booking system is {@code null}
     */
    public BookingService(TicketBookingSystem bookingSystem) {
        this.bookingSystem = Validate.requirePresent(bookingSystem, "Booking system");
    }

    /**
     * Creates an unpaid booking with status {@code PENDING}.
     *
     * @param customerName  name of the customer
     * @param movieName     movie title
     * @param seatNumber    seat label
     * @param basePrice     ticket price before add-ons
     * @param paymentMethod name of the payment method
     * @return the new booking
     * @throws IllegalArgumentException if the movie, seat or price is invalid
     * @throws IllegalStateException    if the customer or payment method is missing
     */
    public Booking createBooking(
            String customerName, String movieName, String seatNumber, double basePrice, String paymentMethod) {
        return store(new BookingBuilder()
                .customerName(customerName)
                .ticket(new BaseMovieTicket(movieName, seatNumber, basePrice))
                .paymentMethod(paymentMethod)
                .build());
    }

    /**
     * Confirms a pending, unpaid booking.
     *
     * @param bookingId booking identifier
     * @return the confirmed booking
     * @throws NoSuchElementException if the booking does not exist
     * @throws IllegalStateException  if the booking is paid, already confirmed or cancelled
     */
    public synchronized Booking confirmBooking(String bookingId) {
        return store(requireUnpaidBooking(bookingId).confirm());
    }

    /**
     * Adds an add-on to an unpaid booking.
     *
     * @param bookingId booking identifier
     * @param addOn     add-on to add
     * @return the changed booking
     * @throws NoSuchElementException if the booking does not exist
     * @throws IllegalStateException  if the booking is paid or cancelled
     */
    public synchronized Booking addAddOn(String bookingId, AddOn addOn) {
        Booking booking = requireUnpaidBooking(bookingId);
        return store(booking.withTicket(addOn.addTo(booking.getTicket())));
    }

    /**
     * Cancels a booking. Cancelling a paid booking also frees its seats.
     *
     * @param bookingId booking identifier
     * @return the cancelled booking
     * @throws NoSuchElementException if the booking does not exist
     * @throws IllegalStateException  if the booking is already cancelled
     */
    public synchronized Booking cancelBooking(String bookingId) {
        if (isPaid(bookingId)) {
            return bookingSystem.cancelBooking(bookingId).booking();
        }
        return store(requireUnpaidBooking(bookingId).cancel());
    }

    /**
     * Returns a paid or unpaid booking.
     *
     * @param bookingId booking identifier
     * @return the booking
     * @throws IllegalArgumentException if the identifier is blank
     * @throws NoSuchElementException   if the booking does not exist
     */
    public synchronized Booking requireBooking(String bookingId) {
        String id = Validate.requireText(bookingId, "Booking ID");
        Booking unpaidBooking = unpaidBookings.get(id);
        return unpaidBooking != null ? unpaidBooking : bookingSystem.requireBooking(id).booking();
    }

    /**
     * Returns every booking: unpaid ones first, then paid ones, each oldest first.
     *
     * @return all bookings, including cancelled ones
     */
    public synchronized List<Booking> getBookings() {
        List<Booking> bookings = new ArrayList<>(unpaidBookings.values());
        bookingSystem.getBookings().forEach(confirmation -> bookings.add(confirmation.booking()));
        return List.copyOf(bookings);
    }

    /**
     * Returns whether a booking was paid at checkout.
     *
     * @param bookingId booking identifier
     * @return {@code true} for a paid booking
     */
    public boolean isPaid(String bookingId) {
        return bookingSystem.findBooking(bookingId).isPresent();
    }

    private Booking requireUnpaidBooking(String bookingId) {
        if (isPaid(bookingId)) {
            throw new IllegalStateException("Booking was already paid at checkout and can no longer be changed");
        }
        return requireBooking(bookingId);
    }

    private synchronized Booking store(Booking booking) {
        unpaidBookings.put(booking.getBookingId(), booking);
        return booking;
    }
}
