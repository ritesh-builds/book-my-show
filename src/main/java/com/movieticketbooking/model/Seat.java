package com.movieticketbooking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seat {
    private String seatNumber;
    private String row;
    private Integer number;
    private String category; // NORMAL, EXECUTIVE, VIP
    private Integer price;
    private String status;   // AVAILABLE, LOCKED, BOOKED
    private String lockedBy;
    private String lockedUntil;
}
