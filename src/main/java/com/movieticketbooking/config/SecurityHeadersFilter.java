package com.movieticketbooking.config;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Enterprise security filter — equivalent to Fastify Helmet.
 * Applies X-Frame-Options, X-Content-Type-Options, and Content Security headers.
 */
@Component
@Order(1)
public class SecurityHeadersFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (response instanceof HttpServletResponse) {
            HttpServletResponse httpServletResponse = (HttpServletResponse) response;
            httpServletResponse.setHeader("X-Content-Type-Options", "nosniff");
            httpServletResponse.setHeader("X-Frame-Options", "DENY");
            httpServletResponse.setHeader("X-XSS-Protection", "1; mode=block");
            httpServletResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
            httpServletResponse.setHeader("X-DNS-Prefetch-Control", "off");
            httpServletResponse.setHeader("X-Download-Options", "noopen");
        }
        chain.doFilter(request, response);
    }
}
