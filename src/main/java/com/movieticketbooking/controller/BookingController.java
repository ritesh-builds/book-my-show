package com.movieticketbooking.controller;

import com.movieticketbooking.dto.ApiResponse;
import com.movieticketbooking.dto.CreateBookingRequest;
import com.movieticketbooking.dto.CreatePaymentOrderRequest;
import com.movieticketbooking.integrations.PaymentGateway;
import com.movieticketbooking.integrations.PaymentGatewayRegistry;
import com.movieticketbooking.model.Booking;
import com.movieticketbooking.model.Show;
import com.movieticketbooking.model.User;
import com.movieticketbooking.service.AuthService;
import com.movieticketbooking.service.BookingService;
import com.movieticketbooking.service.ShowService;
import com.movieticketbooking.service.impl.ShowServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Payment Gateways, Order Creation & Authenticated Booking Confirmation")
public class BookingController {

    private final BookingService bookingService;
    private final AuthService authService;
    private final ShowService showService;
    private final PaymentGatewayRegistry paymentGatewayRegistry;

    @GetMapping("/gateways")
    @Operation(summary = "List configured payment gateway providers")
    public ApiResponse<List<PaymentGateway.GatewayInfo>> getPaymentGateways() {
        return ApiResponse.ok(paymentGatewayRegistry.listAvailableGateways());
    }

    @PostMapping("/order")
    @Operation(summary = "Create a payment gateway order for selected seats")
    public ApiResponse<PaymentGateway.PaymentOrder> createPaymentOrder(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CreatePaymentOrderRequest request) {
        User authenticatedUser = authService.getUserFromToken(authHeader);
        Show show = showService.getShowById(request.getShowId());
        int basePrice = show.getPrice() != null ? show.getPrice() : 250;
        int totalAmount = request.getSeatIds().stream()
                .mapToInt(seatId -> ShowServiceImpl.resolveSeatPrice(seatId, basePrice))
                .sum();

        PaymentGateway gateway = paymentGatewayRegistry.resolve(request.getGateway());
        String receipt = "rcpt_" + authenticatedUser.getId() + "_" + System.currentTimeMillis();
        PaymentGateway.PaymentOrder order = gateway.createOrder(totalAmount, receipt);
        return ApiResponse.ok(order, "Payment order created");
    }

    @PostMapping({"", "/confirm"})
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Verify payment & lock ownership, then confirm ticket booking")
    public ApiResponse<Booking> createBooking(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CreateBookingRequest request) {
        User authenticatedUser = authService.getUserFromToken(authHeader);
        request.setUserId(authenticatedUser.getId());
        Booking booking = bookingService.createBooking(request);
        return ApiResponse.ok(booking, "Booking confirmed successfully");
    }
}
