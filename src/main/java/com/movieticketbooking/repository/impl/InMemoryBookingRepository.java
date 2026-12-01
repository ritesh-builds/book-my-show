package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.Booking;
import com.movieticketbooking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class InMemoryBookingRepository implements BookingRepository {

    private final InMemorySeedStore store;

    @Override
    public Booking save(Booking booking) {
        store.getBookingsById().put(booking.getId(), booking);
        return booking;
    }

    @Override
    public Optional<Booking> findById(String bookingId) {
        return Optional.ofNullable(store.getBookingsById().get(bookingId));
    }
}
