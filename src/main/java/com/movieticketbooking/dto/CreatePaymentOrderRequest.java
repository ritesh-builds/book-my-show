package com.movieticketbooking.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaymentOrderRequest {
    @NotNull(message = "showId is required")
    private String showId;

    @JsonAlias("seatNumbers")
    @NotEmpty(message = "seatIds cannot be empty")
    private List<String> seatIds;

    // Optional provider ID (e.g. RAZORPAY, STRIPE); defaults to configured active gateway
    @JsonAlias("paymentGateway")
    private String gateway;
}
