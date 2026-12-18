package com.cineverse.util;

import com.cineverse.model.movie.MovieDetails;
import com.cineverse.model.movie.MovieFactory;
import com.cineverse.model.movie.MovieGenre;
import com.cineverse.model.theater.TheaterFactory;
import com.cineverse.model.theater.TheaterType;
import com.cineverse.pattern.builder.BookingBuilder;
import com.cineverse.pattern.decorator.BaseMovieTicket;
import com.cineverse.pattern.decorator.PopcornAddon;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies that the creational and structural patterns appear in the pattern trace. */
class PatternTraceCoverageTest {

    @Test
    @DisplayName("Factories, decorators and the builder record a trace")
    void recordsCreationTraces() {
        List<PatternTraceLogger.TraceEntry> before = PatternTraceLogger.getInstance().getRecentEntries();
        long last = before.isEmpty() ? 0 : before.get(before.size() - 1).sequence();

        MovieFactory.createMovie("MV-T",
                new MovieDetails(MovieGenre.DRAMA, "Trace", 90, null), 100);
        TheaterFactory.createTheater(TheaterType.IMAX, "TH-T", "Trace Hall", "Cairo");
        new BookingBuilder()
                .bookingId("BK-T")
                .customerName("Mona")
                .ticket(new PopcornAddon(new BaseMovieTicket("Trace", "A1", 100)))
                .paymentMethod("Credit Card")
                .build();

        List<String> recorded = PatternTraceLogger.getInstance().getRecentEntries().stream()
                .filter(entry -> entry.sequence() > last)
                .map(entry -> entry.pattern() + " | " + entry.role() + " | " + entry.message())
                .toList();
        assertEquals(List.of(
                "Factory Method | MovieFactory | Created DramaMovie MV-T",
                "Factory Method | TheaterFactory | Created IMAXHall TH-T",
                "Decorator | PopcornAddon | Wrapped BaseMovieTicket",
                "Builder | BookingBuilder | Built PENDING booking BK-T"), recorded);
    }
}
