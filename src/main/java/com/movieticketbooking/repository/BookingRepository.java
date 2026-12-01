package com.movieticketbooking.repository;

import com.movieticketbooking.model.Booking;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface BookingRepository {
    Booking save(Booking booking);
    Optional<Booking> findById(String bookingId);
    Set<String> getBookedSeats(String showId);
    void markSeatsBooked(String showId, List<String> seatNumbers);
}
