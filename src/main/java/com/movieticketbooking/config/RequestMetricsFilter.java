package com.movieticketbooking.config;

import jakarta.servlet.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Global HTTP request counter filter placed at the application entry gate.
 */
@Component
@Order(2)
public class RequestMetricsFilter implements Filter {

    private final AtomicLong totalRequests = new AtomicLong(0);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        totalRequests.incrementAndGet();
        chain.doFilter(request, response);
    }

    public long getTotalRequests() {
        return totalRequests.get();
    }
}
