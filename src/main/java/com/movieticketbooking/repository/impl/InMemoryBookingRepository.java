package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.Booking;
import com.movieticketbooking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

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

    @Override
    public Set<String> getBookedSeats(String showId) {
        Set<String> booked = store.getBookedSeatsByShow().get(showId);
        return booked != null ? Collections.unmodifiableSet(booked) : Collections.emptySet();
    }

    @Override
    public void markSeatsBooked(String showId, List<String> seatNumbers) {
        store.getBookedSeatsByShow()
                .computeIfAbsent(showId, key -> ConcurrentHashMap.newKeySet())
                .addAll(seatNumbers);
    }
}
