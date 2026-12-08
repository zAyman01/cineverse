package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.service.BookingService;
import com.cineverse.service.CancellationService;
import com.cineverse.service.BookingConfirmationService;
import com.cineverse.service.BookingRepository;

public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository repository;
    private final CancellationService cancellationService;
    private final BookingConfirmationService confirmationService;

    public BookingController() {
        repository = new BookingRepository();
        bookingService = new BookingService();
        cancellationService = new CancellationService(repository);
        confirmationService = new BookingConfirmationService(repository);
    }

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

    public Booking confirmBooking(String bookingId) {
        return confirmationService.confirmBooking(bookingId);
    }

    public Booking cancelBooking(String bookingId) {
        return cancellationService.cancelBooking(bookingId);
    }

    public Booking getBooking(String bookingId) {
        return repository.findById(bookingId);
    }
}
