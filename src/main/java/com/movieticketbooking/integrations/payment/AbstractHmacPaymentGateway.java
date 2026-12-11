package com.movieticketbooking.integrations.payment;

import com.movieticketbooking.integrations.PaymentGateway;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared HMAC-SHA256 order creation and signature verification logic across pluggable
 * payment gateway adapters (Razorpay, Stripe, etc.).
 */
@Slf4j
public abstract class AbstractHmacPaymentGateway implements PaymentGateway {

    private final String orderPrefix;
    private final byte[] signingSecret;
    private final boolean liveSecretConfigured;
    private final Map<String, Integer> issuedOrderAmounts = new ConcurrentHashMap<>();

    protected AbstractHmacPaymentGateway(String orderPrefix, String configuredSecret) {
        this.orderPrefix = orderPrefix;
        if (configuredSecret != null && !configuredSecret.isBlank()) {
            this.signingSecret = configuredSecret.getBytes(StandardCharsets.UTF_8);
            this.liveSecretConfigured = true;
        } else {
            byte[] ephemeral = new byte[32];
            new SecureRandom().nextBytes(ephemeral);
            this.signingSecret = ephemeral;
            this.liveSecretConfigured = false;
        }
    }

    @Override
    public PaymentOrder createOrder(int amountInInr, String receipt) {
        String orderId = orderPrefix + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        int amountPaise = amountInInr * 100;
        issuedOrderAmounts.put(orderId, amountInInr);

        String signature = liveSecretConfigured ? null : computeHmacHex(orderId);
        log.info("[Payment:{}] Created order {} for INR {} ({} paise)",
                getGatewayId(), orderId, amountInInr, amountPaise);

        return PaymentOrder.builder()
                .gateway(getGatewayId())
                .orderId(orderId)
                .amountPaise(amountPaise)
                .currency("INR")
                .receipt(receipt)
                .status("created")
                .signature(signature)
                .build();
    }

    @Override
    public boolean verifySignature(String orderId, String paymentId, String signature) {
        return verifyPaymentInternal(orderId, paymentId, signature, null);
    }

    @Override
    public boolean verifyPayment(String orderId, String paymentId, String signature, int expectedAmountInr) {
        return verifyPaymentInternal(orderId, paymentId, signature, expectedAmountInr);
    }

    private boolean verifyPaymentInternal(
            String orderId, String paymentId, String signature, Integer expectedAmountInr) {
        if (orderId == null || orderId.isBlank()
                || paymentId == null || paymentId.isBlank()
                || signature == null || signature.isBlank()) {
            log.warn("[Payment:{}] Rejected payment verification due to missing fields", getGatewayId());
            return false;
        }

        Integer recordedAmount = issuedOrderAmounts.get(orderId);
        if (expectedAmountInr != null && recordedAmount != null && !recordedAmount.equals(expectedAmountInr)) {
            log.warn("[Payment:{}] Amount mismatch on orderId {}: expected INR {} vs order INR {}",
                    getGatewayId(), orderId, expectedAmountInr, recordedAmount);
            return false;
        }

        if (liveSecretConfigured) {
            String expected = computeHmacHex(orderId + "|" + paymentId);
            boolean valid = MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8)
            );
            if (valid) {
                issuedOrderAmounts.remove(orderId);
            }
            return valid;
        }

        if (recordedAmount == null) {
            log.warn("[Payment:{}] Rejected unknown or replayed orderId: {}", getGatewayId(), orderId);
            return false;
        }

        String expectedDemoSig = computeHmacHex(orderId);
        boolean valid = MessageDigest.isEqual(
                expectedDemoSig.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8)
        );
        if (valid) {
            issuedOrderAmounts.remove(orderId);
        }
        return valid;
    }

    private String computeHmacHex(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signingSecret, "HmacSHA256"));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(raw.length * 2);
            for (byte b : raw) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("HMAC-SHA256 unavailable", e);
        }
    }
}
