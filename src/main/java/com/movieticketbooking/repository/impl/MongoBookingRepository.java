package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.Booking;
import com.movieticketbooking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Primary
@Repository
@RequiredArgsConstructor
public class MongoBookingRepository implements BookingRepository {

    private final MongoResilienceSupport mongo;
    private final InMemoryBookingRepository fallback;

    @Override
    public Booking save(Booking booking) {
        fallback.save(booking);
        return mongo.executeOrFallback(
                template -> template.save(booking),
                () -> booking
        );
    }

    @Override
    public Optional<Booking> findById(String bookingId) {
        return mongo.executeOrFallback(
                template -> Optional.ofNullable(template.findById(bookingId, Booking.class)),
                () -> fallback.findById(bookingId)
        );
    }

    @Override
    public Set<String> getBookedSeats(String showId) {
        Set<String> inMemorySeats = fallback.getBookedSeats(showId);
        return mongo.executeOrFallback(
                template -> {
                    Query q = Query.query(Criteria.where("showId").is(showId).and("status").is("CONFIRMED"));
                    List<Booking> bookings = template.find(q, Booking.class);
                    Set<String> booked = new HashSet<>(inMemorySeats);
                    for (Booking b : bookings) {
                        if (b.getSeatIds() != null) {
                            booked.addAll(b.getSeatIds());
                        }
                    }
                    return booked;
                },
                () -> inMemorySeats
        );
    }

    @Override
    public void markSeatsBooked(String showId, List<String> seatNumbers) {
        fallback.markSeatsBooked(showId, seatNumbers);
    }
}
