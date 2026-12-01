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
    private String id;
    private String row;
    private Integer number;
    private String tier;   // RECLINER, PRIME, CLASSIC
    private Integer price;
    private String status; // AVAILABLE, LOCKED, BOOKED
    private String lockedBy;
}
