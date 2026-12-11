package com.movieticketbooking.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Per-IP fixed-window rate limiter backed by Redis with an automatic in-memory fallback.
 * Enforces stricter ceilings on authentication and seat-locking/booking endpoints.
 */
@Slf4j
@Component
@Order(1)
public class RateLimitFilter implements Filter {

    private static final long WINDOW_SECONDS = 60L;
    private static final String RATE_PREFIX = "ratelimit:";

    private final ObjectProvider<StringRedisTemplate> redisTemplateProvider;
    private final boolean enabled;
    private final int authLimitPerMinute;
    private final int bookingLimitPerMinute;
    private final int apiLimitPerMinute;
    private final boolean trustProxyHeaders;
    private final int trustedProxyHops;
    private final Map<String, WindowCounter> memoryWindows = new ConcurrentHashMap<>();

    public RateLimitFilter(
            ObjectProvider<StringRedisTemplate> redisTemplateProvider,
            boolean enabled,
            int authLimitPerMinute,
            int bookingLimitPerMinute,
            int apiLimitPerMinute) {
        this(redisTemplateProvider, enabled, authLimitPerMinute, bookingLimitPerMinute, apiLimitPerMinute, false, 1);
    }

    @Autowired
    public RateLimitFilter(
            ObjectProvider<StringRedisTemplate> redisTemplateProvider,
            @Value("${app.rate-limit.enabled:true}") boolean enabled,
            @Value("${app.rate-limit.auth-per-minute:10}") int authLimitPerMinute,
            @Value("${app.rate-limit.booking-per-minute:30}") int bookingLimitPerMinute,
            @Value("${app.rate-limit.api-per-minute:120}") int apiLimitPerMinute,
            @Value("${app.rate-limit.trust-proxy-headers:false}") boolean trustProxyHeaders,
            @Value("${app.rate-limit.trusted-proxy-hops:1}") int trustedProxyHops) {
        this.redisTemplateProvider = redisTemplateProvider;
        this.enabled = enabled;
        this.authLimitPerMinute = authLimitPerMinute;
        this.bookingLimitPerMinute = bookingLimitPerMinute;
        this.apiLimitPerMinute = apiLimitPerMinute;
        this.trustProxyHeaders = trustProxyHeaders;
        this.trustedProxyHops = Math.max(1, trustedProxyHops);
    }

    private record RateRule(String bucket, int limit) {}

    private static class WindowCounter {
        final long windowStartEpochSec;
        final AtomicInteger count = new AtomicInteger(0);

        WindowCounter(long windowStartEpochSec) {
            this.windowStartEpochSec = windowStartEpochSec;
        }
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        if (!enabled || !(req instanceof HttpServletRequest request) || !(res instanceof HttpServletResponse response)) {
            chain.doFilter(req, res);
            return;
        }

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        RateRule rule = resolveRule(request.getRequestURI());
        if (rule == null) {
            chain.doFilter(req, res);
            return;
        }

        String clientIp = resolveClientIp(request);
        long currentCount = incrementCounter(rule.bucket(), clientIp);
        long remaining = Math.max(0L, rule.limit() - currentCount);

        response.setHeader("X-RateLimit-Limit", String.valueOf(rule.limit()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(remaining));

        if (currentCount > rule.limit()) {
            log.warn("[RateLimit] Blocked {} on bucket={} ({}/{})", clientIp, rule.bucket(), currentCount, rule.limit());
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(WINDOW_SECONDS));
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"success\":false,\"error\":\"Too many requests. Please wait a moment and try again.\",\"code\":\"RATE_LIMIT_EXCEEDED\"}"
            );
            return;
        }

        chain.doFilter(req, res);
    }

    private RateRule resolveRule(String path) {
        if (path == null || !path.startsWith("/api/v1/") || path.equals("/api/v1/health")) {
            return null;
        }
        if (path.startsWith("/api/v1/auth/login") || path.startsWith("/api/v1/auth/register")) {
            return new RateRule("auth", authLimitPerMinute);
        }
        if (path.contains("/lock") || path.contains("/unlock") || path.startsWith("/api/v1/bookings")) {
            return new RateRule("booking", bookingLimitPerMinute);
        }
        return new RateRule("api", apiLimitPerMinute);
    }

    private long incrementCounter(String bucket, String clientIp) {
        long windowSlot = System.currentTimeMillis() / (WINDOW_SECONDS * 1000L);
        String key = RATE_PREFIX + bucket + ":" + clientIp + ":" + windowSlot;

        StringRedisTemplate redis = redisTemplateProvider.getIfAvailable();
        if (redis != null) {
            try {
                Long count = redis.opsForValue().increment(key);
                if (count != null && count == 1L) {
                    redis.expire(key, Duration.ofSeconds(WINDOW_SECONDS + 5));
                }
                if (count != null) {
                    return count;
                }
            } catch (Exception ignored) {
                // Fall back to JVM memory counter if Redis is offline
            }
        }

        WindowCounter counter = memoryWindows.compute(bucket + ":" + clientIp, (k, existing) -> {
            if (existing == null || existing.windowStartEpochSec != windowSlot) {
                return new WindowCounter(windowSlot);
            }
            return existing;
        });
        return counter.count.incrementAndGet();
    }

    private String resolveClientIp(HttpServletRequest request) {
        if (trustProxyHeaders) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                List<String> hops = new ArrayList<>();
                for (String part : forwarded.split(",")) {
                    String trimmed = part.trim();
                    if (!trimmed.isEmpty()) {
                        hops.add(trimmed);
                    }
                }
                if (!hops.isEmpty()) {
                    // Use rightmost entry before trusted proxy hops so spoofed leftmost values are ignored
                    int idx = Math.max(0, hops.size() - trustedProxyHops);
                    return hops.get(idx);
                }
            }
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }
}
