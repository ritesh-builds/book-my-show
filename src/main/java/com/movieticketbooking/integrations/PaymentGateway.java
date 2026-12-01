package com.movieticketbooking.integrations;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Decoupled payment gateway contract (Razorpay, Stripe, etc.).
 */
public interface PaymentGateway {

    PaymentOrder createOrder(int amountInInr, String receipt);
    boolean verifySignature(String orderId, String paymentId, String signature);

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class PaymentOrder {
        private String orderId;
        private int amountPaise;
        private String currency;
        private String receipt;
        private String status;
    }
}
