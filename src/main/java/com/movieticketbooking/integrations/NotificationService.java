package com.movieticketbooking.integrations;

/**
 * Decoupled notification contract for Email, WhatsApp, SMS, or Push providers.
 */
public interface NotificationService {
    void sendBookingConfirmation(String recipient, String bookingRef, String movieTitle, int amount);
    void sendOtp(String recipient, String otp);
}
