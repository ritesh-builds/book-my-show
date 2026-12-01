package com.movieticketbooking.integrations.whatsapp;

import com.movieticketbooking.integrations.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * WhatsApp Business notification provider implementing NotificationService.
 */
@Slf4j
@Service
public class WhatsAppService implements NotificationService {

    @Override
    public void sendBookingConfirmation(String recipient, String bookingRef, String movieTitle, int amount) {
        log.info("[WhatsApp Integration] Sending e-Ticket to user: {} | Ref: {} | Movie: {} | Amount: INR {}",
                recipient, bookingRef, movieTitle, amount);
    }

    @Override
    public void sendOtp(String recipient, String otp) {
        log.info("[WhatsApp Integration] Sending OTP WhatsApp message to: {} | OTP: {}", recipient, otp);
    }
}
