package com.cineverse.server;

import com.cineverse.pattern.builder.Booking;
import com.cineverse.pattern.builder.BookingBuilder;
import com.cineverse.pattern.decorator.TicketComponent;
import com.cineverse.service.AddOnCustomizer;
import com.cineverse.service.BookingRepository;

import java.util.List;

public class BookingApi {

    private final BookingRepository repository;
    private final BookingController bookingController;
    private final MyBookingsController myBookingsController;
    private final PrintableTicketController printableTicketController;
    private final AddOnCustomizer addOnCustomizer;

    public BookingApi() {
        repository = new BookingRepository();

        bookingController = new BookingController(repository);
        myBookingsController = new MyBookingsController(repository);
        printableTicketController = new PrintableTicketController();
        addOnCustomizer = new AddOnCustomizer();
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
            throw new IllegalArgumentException(
                    "Booking not found"
            );
        }

        return printableTicketController.printTicket(booking);
    }

    public Booking addPopcorn(String bookingId) {
        return addAddon(
                bookingId,
                addOnCustomizer.addPopcorn(
                        getTicket(bookingId)
                )
        );
    }

    public Booking addThreeD(String bookingId) {
        return addAddon(
                bookingId,
                addOnCustomizer.addThreeD(
                        getTicket(bookingId)
                )
        );
    }

    public Booking addVip(String bookingId) {
        return addAddon(
                bookingId,
                addOnCustomizer.addVip(
                        getTicket(bookingId)
                )
        );
    }

    public Booking addPremiumSeat(String bookingId) {
        return addAddon(
                bookingId,
                addOnCustomizer.addPremiumSeat(
                        getTicket(bookingId)
                )
        );
    }

    public Booking addSnack(String bookingId) {
        return addAddon(
                bookingId,
                addOnCustomizer.addSnack(
                        getTicket(bookingId)
                )
        );
    }

    private TicketComponent getTicket(String bookingId) {

        Booking booking = getBooking(bookingId);

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking not found"
            );
        }

        return booking.getTicket();
    }

    private Booking addAddon(
            String bookingId,
            TicketComponent updatedTicket) {

        Booking booking = getBooking(bookingId);

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking not found"
            );
        }

        Booking updatedBooking =
                new BookingBuilder()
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
