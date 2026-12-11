package com.movieticketbooking.integrations;

import com.movieticketbooking.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Registry auto-discovering all PaymentGateway implementations so booking flows remain
 * completely decoupled from concrete providers (Razorpay, Stripe, etc.).
 */
@Component
public class PaymentGatewayRegistry {

    private final Map<String, PaymentGateway> gatewaysById;
    private final String defaultGatewayId;

    @Autowired
    public PaymentGatewayRegistry(
            List<PaymentGateway> gateways,
            @Value("${app.payment.default-gateway:RAZORPAY}") String defaultGatewayId) {
        this.gatewaysById = gateways.stream()
                .collect(Collectors.toUnmodifiableMap(
                        g -> g.getGatewayId().toUpperCase(Locale.ROOT),
                        Function.identity()
                ));
        this.defaultGatewayId = defaultGatewayId.toUpperCase(Locale.ROOT);
    }

    public PaymentGateway resolve(String requestedGatewayId) {
        String key = (requestedGatewayId == null || requestedGatewayId.isBlank())
                ? defaultGatewayId
                : requestedGatewayId.trim().toUpperCase(Locale.ROOT);

        PaymentGateway gateway = gatewaysById.get(key);
        if (gateway == null) {
            throw new BadRequestException("Unsupported payment gateway: " + key);
        }
        return gateway;
    }

    public List<PaymentGateway.GatewayInfo> listAvailableGateways() {
        return gatewaysById.values().stream()
                .sorted(Comparator.comparing(PaymentGateway::getGatewayId))
                .map(g -> new PaymentGateway.GatewayInfo(g.getGatewayId(), g.getDisplayName()))
                .toList();
    }
}
