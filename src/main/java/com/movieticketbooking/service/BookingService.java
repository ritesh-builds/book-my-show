package com.movieticketbooking.service;

import com.movieticketbooking.dto.CreateBookingRequest;
import com.movieticketbooking.model.Booking;

public interface BookingService {
    Booking createBooking(CreateBookingRequest request);
}
