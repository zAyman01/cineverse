package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.service.BookingConfirmationService;
import com.cineverse.service.BookingRepository;
import com.cineverse.service.BookingService;
import com.cineverse.service.CancellationService;

/**
 * Controller mediating booking creation, confirmation, cancellation, and lookup.
 */
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository repository;
    private final CancellationService cancellationService;
    private final BookingConfirmationService confirmationService;

    /**
     * Creates a controller with its own in-memory {@link BookingRepository}.
     */
    public BookingController() {
        this(new BookingRepository());
    }

    /**
     * Creates a controller backed by the given {@link BookingRepository}.
     *
     * @param repository booking repository, must not be {@code null}
     * @throws IllegalArgumentException if {@code repository} is {@code null}
     */
    public BookingController(BookingRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }
        this.repository = repository;
        this.bookingService = new BookingService();
        this.cancellationService = new CancellationService(repository);
        this.confirmationService = new BookingConfirmationService(repository);
    }

    /**
     * Creates and persists a new booking.
     *
     * @param customerName  customer name
     * @param movieName     movie title
     * @param seatNumber    seat label
     * @param basePrice     base ticket price
     * @param paymentMethod payment method label
     * @return stored booking
     */
    public Booking createBooking(
            String customerName,
            String movieName,
            String seatNumber,
            double basePrice,
            String paymentMethod) {
        Booking booking = bookingService.createBooking(
                customerName,
                movieName,
                seatNumber,
                basePrice,
                paymentMethod
        );
        repository.save(booking);
        return booking;
    }

    /**
     * Confirms a stored booking.
     *
     * @param bookingId booking identifier
     * @return confirmed booking
     */
    public Booking confirmBooking(String bookingId) {
        return confirmationService.confirmBooking(bookingId);
    }

    /**
     * Cancels a stored booking.
     *
     * @param bookingId booking identifier
     * @return cancelled booking
     */
    public Booking cancelBooking(String bookingId) {
        return cancellationService.cancelBooking(bookingId);
    }

    /**
     * Looks up a booking by identifier.
     *
     * @param bookingId booking identifier
     * @return matching booking, or {@code null} if not found
     */
    public Booking getBooking(String bookingId) {
        return repository.findById(bookingId);
    }
}
