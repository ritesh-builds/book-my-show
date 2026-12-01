package com.movieticketbooking.integrations.email;

import com.movieticketbooking.integrations.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Email notification provider implementing NotificationService.
 */
@Slf4j
@Service
public class EmailService implements NotificationService {

    @Override
    public void sendBookingConfirmation(String recipient, String bookingRef, String movieTitle, int amount) {
        log.info("[Email Integration] Sending Booking Confirmation to: {} | Ref: {} | Movie: {} | Amount: INR {}",
                recipient, bookingRef, movieTitle, amount);
    }

    @Override
    public void sendOtp(String recipient, String otp) {
        log.info("[Email Integration] Sending One-Time Password to: {} | OTP: {}", recipient, otp);
    }

    public void sendCancellationConfirmation(String recipient, String bookingRef) {
        log.info("[Email Integration] Sending Cancellation notice to: {} | Ref: {}", recipient, bookingRef);
    }
}
