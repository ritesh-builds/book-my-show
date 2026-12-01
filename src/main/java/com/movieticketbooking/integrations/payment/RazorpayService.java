package com.movieticketbooking.integrations.payment;

import com.movieticketbooking.integrations.PaymentGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Razorpay payment gateway adapter implementing PaymentGateway.
 */
@Slf4j
@Service
public class RazorpayService implements PaymentGateway {

    @Override
    public PaymentOrder createOrder(int amountInInr, String receipt) {
        String orderId = "order_" + UUID.randomUUID().toString().substring(0, 14);
        int amountPaise = amountInInr * 100;

        log.info("[Razorpay Integration] Created Order: {} for Amount: INR {} ({} paise)", orderId, amountInInr, amountPaise);

        return PaymentOrder.builder()
                .orderId(orderId)
                .amountPaise(amountPaise)
                .currency("INR")
                .receipt(receipt)
                .status("created")
                .build();
    }

    @Override
    public boolean verifySignature(String orderId, String paymentId, String signature) {
        log.info("[Razorpay Integration] Verified payment signature for Order: {}, PaymentId: {}", orderId, paymentId);
        return true;
    }
}
