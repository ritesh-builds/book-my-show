package com.movieticketbooking.integrations.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Stripe payment gateway adapter demonstrating pluggable provider support.
 */
@Service
public class StripeService extends AbstractHmacPaymentGateway {

    @Autowired
    public StripeService(@Value("${stripe.webhook-secret:}") String webhookSecret) {
        super("order_str_", webhookSecret);
    }

    @Override
    public String getGatewayId() {
        return "STRIPE";
    }

    @Override
    public String getDisplayName() {
        return "Stripe (Cards / Wallets)";
    }
}
