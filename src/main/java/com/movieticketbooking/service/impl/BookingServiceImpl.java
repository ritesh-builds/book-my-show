package com.movieticketbooking.service.impl;

import com.movieticketbooking.dto.CreateBookingRequest;
import com.movieticketbooking.exception.BadRequestException;
import com.movieticketbooking.exception.ConflictException;
import com.movieticketbooking.exception.ResourceNotFoundException;
import com.movieticketbooking.integrations.NotificationService;
import com.movieticketbooking.integrations.PaymentGateway;
import com.movieticketbooking.integrations.PaymentGatewayRegistry;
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
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final ShowRepository showRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final SeatLockService seatLockService;
    private final PaymentGatewayRegistry paymentGatewayRegistry;
    private final List<NotificationService> notificationServices;
    private final Map<String, Object> showBookingMonitors = new ConcurrentHashMap<>();

    @Override
    public Booking createBooking(CreateBookingRequest request) {
        if (request.getSeatIds() == null || request.getSeatIds().isEmpty()) {
            throw new BadRequestException("At least one seat must be selected for booking");
        }
        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found: " + request.getShowId()));

        String bookingRef = "MTB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        int basePrice = show.getPrice() != null ? show.getPrice() : 250;
        int totalAmount = request.getSeatIds().stream()
                .mapToInt(seatId -> ShowServiceImpl.resolveSeatPrice(seatId, basePrice))
                .sum();

        PaymentGateway gateway = paymentGatewayRegistry.resolve(request.getGateway());
        if (!gateway.verifyPayment(request.getOrderId(), request.getPaymentId(), request.getSignature(), totalAmount)) {
            throw new BadRequestException("Payment verification or amount check failed");
        }

        Booking saved;
        Object monitor = showBookingMonitors.computeIfAbsent(request.getShowId(), k -> new Object());
        synchronized (monitor) {
            Set<String> alreadyBooked = bookingRepository.getBookedSeats(request.getShowId());
            for (String seatId : request.getSeatIds()) {
                if (alreadyBooked.contains(seatId)) {
                    throw new ConflictException("Seat " + seatId + " is already booked");
                }
            }

            Map<String, String> lockOwners = seatLockService.getSeatLockStatus(request.getShowId(), request.getSeatIds());
            for (String seatId : request.getSeatIds()) {
                String owner = lockOwners.get(seatId);
                if (owner == null) {
                    throw new ConflictException("Seat " + seatId + " lock has expired or was not locked");
                }
                if (!owner.equals(request.getUserId())) {
                    throw new ConflictException("Seat " + seatId + " is currently locked by another user");
                }
            }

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
                    .paymentGateway(gateway.getGatewayId())
                    .orderId(request.getOrderId())
                    .paymentId(request.getPaymentId())
                    .bookedAt(LocalDateTime.now())
                    .build();

            bookingRepository.markSeatsBooked(request.getShowId(), request.getSeatIds());
            seatLockService.unlockSeats(request.getShowId(), request.getSeatIds(), request.getUserId());
            saved = bookingRepository.save(booking);
        }

        User user = userRepository.findById(request.getUserId()).orElse(null);
        String recipient = user != null ? user.getEmail() : "customer@movieticketbooking.com";

        for (NotificationService notifier : notificationServices) {
            notifier.sendBookingConfirmation(recipient, bookingRef, show.getMovie(), totalAmount);
        }

        log.info("Booking confirmed: {} for movie: {}", bookingRef, show.getMovie());
        return saved;
    }
}
