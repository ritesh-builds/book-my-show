package com.movieticketbooking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingRequest {
    @NotNull(message = "showId is required")
    private String showId;

    // Populated from JWT in controller; client-supplied value is never trusted
    private String userId;

    @JsonAlias("seatNumbers")
    @NotEmpty(message = "seatIds cannot be empty")
    private List<String> seatIds;

    @NotBlank(message = "orderId is required")
    private String orderId;

    @NotBlank(message = "paymentId is required")
    private String paymentId;

    @NotBlank(message = "signature is required")
    private String signature;

    @JsonAlias("paymentGateway")
    private String gateway;

    private String paymentMethod;
}
