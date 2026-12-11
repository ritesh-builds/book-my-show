package com.movieticketbooking.integrations.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Razorpay payment gateway adapter supporting UPI, Cards, and NetBanking.
 */
@Service
public class RazorpayService extends AbstractHmacPaymentGateway {

    @Autowired
    public RazorpayService(@Value("${razorpay.key-secret:}") String keySecret) {
        super("order_rzp_", keySecret);
    }

    @Override
    public String getGatewayId() {
        return "RAZORPAY";
    }

    @Override
    public String getDisplayName() {
        return "Razorpay (UPI / Cards / NetBanking)";
    }
}
