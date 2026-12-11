package com.movieticketbooking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "bookings")
public class Booking {
    @Id
    private String id;
    private String bookingId;
    private String bookingRef;
    @Indexed
    private String showId;
    @Indexed
    private String userId;
    private List<String> seatIds;
    private Integer totalAmount;
    private String status; // CONFIRMED, CANCELLED
    private String paymentMethod;
    private String paymentGateway;
    private String orderId;
    private String paymentId;
    private LocalDateTime bookedAt;
}
