package com.movieticketbooking.integrations;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Decoupled payment gateway contract (Razorpay, Stripe, Cashfree, etc.).
 * New providers simply implement this interface as a Spring @Service bean.
 */
public interface PaymentGateway {

    String getGatewayId();
    String getDisplayName();
    PaymentOrder createOrder(int amountInInr, String receipt);
    boolean verifySignature(String orderId, String paymentId, String signature);

    default boolean verifyPayment(String orderId, String paymentId, String signature, int expectedAmountInr) {
        return verifySignature(orderId, paymentId, signature);
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class PaymentOrder {
        private String gateway;
        private String orderId;
        private int amountPaise;
        private String currency;
        private String receipt;
        private String status;
        private String signature;
    }

    @Data
    @AllArgsConstructor
    class GatewayInfo {
        private String id;
        private String name;
    }
}
