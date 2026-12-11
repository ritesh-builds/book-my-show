package com.movieticketbooking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnlockSeatsRequest {
    // Optional for backwards compatibility; ignored when authenticated JWT user is resolved
    private String userId;

    @JsonAlias("seatNumbers")
    @NotEmpty(message = "seatIds cannot be empty")
    private List<String> seatIds;
}
