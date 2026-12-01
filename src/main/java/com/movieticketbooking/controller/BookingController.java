package com.movieticketbooking.controller;

import com.movieticketbooking.dto.ApiResponse;
import com.movieticketbooking.dto.CreateBookingRequest;
import com.movieticketbooking.model.Booking;
import com.movieticketbooking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Booking Confirmation & Payment Flow")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping({"", "/confirm"})
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Confirm ticket booking and generate booking reference")
    public ApiResponse<Booking> createBooking(@Valid @RequestBody CreateBookingRequest request) {
        Booking booking = bookingService.createBooking(request);
        return ApiResponse.ok(booking, "Booking confirmed successfully");
    }
}
