package com.movieticketbooking.service.impl;

import com.movieticketbooking.dto.CreateBookingRequest;
import com.movieticketbooking.exception.ResourceNotFoundException;
import com.movieticketbooking.integrations.NotificationService;
import com.movieticketbooking.model.Booking;
import com.movieticketbooking.model.Show;
import com.movieticketbooking.model.User;
import com.movieticketbooking.repository.BookingRepository;
import com.movieticketbooking.repository.ShowRepository;
import com.movieticketbooking.repository.UserRepository;
import com.movieticketbooking.service.BookingService;
import com.movieticketbooking.service.SeatLockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final ShowRepository showRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final SeatLockService seatLockService;
    private final List<NotificationService> notificationServices;

    @Override
    public Booking createBooking(CreateBookingRequest request) {
        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found: " + request.getShowId()));

        int basePrice = show.getPrice() != null ? show.getPrice() : 250;
        int totalAmount = request.getSeatIds().size() * basePrice;
        String bookingRef = "MTB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Booking booking = Booking.builder()
                .id(UUID.randomUUID().toString())
                .bookingId(bookingRef)
                .bookingRef(bookingRef)
                .showId(request.getShowId())
                .userId(request.getUserId())
                .seatIds(request.getSeatIds())
                .totalAmount(totalAmount)
                .status("CONFIRMED")
                .paymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "UPI")
                .bookedAt(LocalDateTime.now())
                .build();

        bookingRepository.markSeatsBooked(request.getShowId(), request.getSeatIds());
        seatLockService.unlockSeats(request.getShowId(), request.getSeatIds(), request.getUserId());
        Booking saved = bookingRepository.save(booking);

        User user = userRepository.findById(request.getUserId()).orElse(null);
        String recipient = user != null ? user.getEmail() : "customer@movieticketbooking.com";

        for (NotificationService notifier : notificationServices) {
            notifier.sendBookingConfirmation(recipient, bookingRef, show.getMovie(), totalAmount);
        }

        log.info("Booking confirmed: {} for movie: {}", bookingRef, show.getMovie());
        return saved;
    }
}
