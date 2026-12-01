package com.movieticketbooking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    private String id;
    private String bookingId;
    private String bookingRef;
    private String showId;
    private String userId;
    private List<String> seatIds;
    private Integer totalAmount;
    private String status; // CONFIRMED, CANCELLED
    private String paymentMethod;
    private LocalDateTime bookedAt;
}
