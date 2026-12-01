package com.movieticketbooking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonAlias;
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

    @NotNull(message = "userId is required")
    private String userId;

    @JsonAlias("seatNumbers")
    @NotEmpty(message = "seatIds cannot be empty")
    private List<String> seatIds;

    private String paymentMethod;
}
