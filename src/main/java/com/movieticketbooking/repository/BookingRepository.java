package com.movieticketbooking.repository;

import com.movieticketbooking.model.Booking;

import java.util.Optional;

public interface BookingRepository {
    Booking save(Booking booking);
    Optional<Booking> findById(String bookingId);
}
