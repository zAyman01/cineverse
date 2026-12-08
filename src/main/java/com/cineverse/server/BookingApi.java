package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.service.BookingRepository;

import java.util.List;

public class BookingApi {

    private final BookingRepository repository;
    private final BookingController bookingController;
    private final MyBookingsController myBookingsController;
    private final PrintableTicketController printableTicketController;

    public BookingApi() {
        repository = new BookingRepository();

        bookingController = new BookingController(repository);
        myBookingsController = new MyBookingsController(repository);
        printableTicketController = new PrintableTicketController();
    }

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

    public Booking confirmBooking(String bookingId) {
        return bookingController.confirmBooking(bookingId);
    }

    public Booking cancelBooking(String bookingId) {
        return bookingController.cancelBooking(bookingId);
    }

    public Booking getBooking(String bookingId) {
        return bookingController.getBooking(bookingId);
    }

    public List<Booking> getAllBookings() {
        return myBookingsController.getAllBookings();
    }

    public String printTicket(String bookingId) {
        Booking booking = getBooking(bookingId);

        if (booking == null) {
            throw new IllegalArgumentException("Booking not found");
        }

        return printableTicketController.printTicket(booking);
    }
}
