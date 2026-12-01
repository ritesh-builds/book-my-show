package com.movieticketbooking.dto;

import com.movieticketbooking.model.Seat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatMapResponse {
    private String showId;
    private int totalSeats;
    private int availableSeats;
    private int lockedSeats;
    private int bookedSeats;
    private List<Seat> seats;
}
