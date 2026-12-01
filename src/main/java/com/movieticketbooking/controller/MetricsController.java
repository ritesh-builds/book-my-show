package com.movieticketbooking.controller;

import com.movieticketbooking.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Prometheus metrics & health monitor controller — equivalent to Fastify setupMetrics.
 */
@RestController
@Tag(name = "Health & Telemetry", description = "System Health, JVM Diagnostics & Prometheus Metrics")
public class MetricsController {

    private final long startTime = System.currentTimeMillis();
    private final AtomicLong requestCount = new AtomicLong(0);

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @GetMapping("/api/v1/health")
    @Operation(summary = "System health and diagnostic indicators")
    public ApiResponse<Map<String, Object>> getHealth() {
        requestCount.incrementAndGet();
        Runtime runtime = Runtime.getRuntime();

        boolean redisHealthy = false;
        if (redisTemplate != null) {
            try {
                String ping = redisTemplate.getConnectionFactory().getConnection().ping();
                redisHealthy = "PONG".equalsIgnoreCase(ping);
            } catch (Exception ignored) {
            }
        }

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "movie-ticket-booking-backend-java");
        health.put("role", "PRIMARY_BACKEND");
        health.put("uptimeSeconds", (System.currentTimeMillis() - startTime) / 1000);
        health.put("totalRequests", requestCount.get());
        health.put("memoryUsedMb", (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024));
        health.put("memoryTotalMb", runtime.totalMemory() / (1024 * 1024));
        health.put("redisConnected", redisHealthy);
        health.put("timestamp", System.currentTimeMillis());

        return ApiResponse.ok(health);
    }

    @GetMapping(value = "/metrics", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Prometheus text format metrics scraper")
    public String getPrometheusMetrics() {
        requestCount.incrementAndGet();
        Runtime runtime = Runtime.getRuntime();
        long uptime = (System.currentTimeMillis() - startTime) / 1000;
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        long maxMemory = runtime.maxMemory();
        int activeThreads = ManagementFactory.getThreadMXBean().getThreadCount();

        StringBuilder sb = new StringBuilder();
        sb.append("# HELP bms_http_requests_total Total number of HTTP requests processed\n");
        sb.append("# TYPE bms_http_requests_total counter\n");
        sb.append("bms_http_requests_total ").append(requestCount.get()).append("\n\n");

        sb.append("# HELP bms_jvm_uptime_seconds JVM process uptime in seconds\n");
        sb.append("# TYPE bms_jvm_uptime_seconds gauge\n");
        sb.append("bms_jvm_uptime_seconds ").append(uptime).append("\n\n");

        sb.append("# HELP bms_jvm_memory_used_bytes Used memory in bytes\n");
        sb.append("# TYPE bms_jvm_memory_used_bytes gauge\n");
        sb.append("bms_jvm_memory_used_bytes ").append(usedMemory).append("\n\n");

        sb.append("# HELP bms_jvm_memory_max_bytes Max heap memory in bytes\n");
        sb.append("# TYPE bms_jvm_memory_max_bytes gauge\n");
        sb.append("bms_jvm_memory_max_bytes ").append(maxMemory).append("\n\n");

        sb.append("# HELP bms_jvm_active_threads Number of active live threads\n");
        sb.append("# TYPE bms_jvm_active_threads gauge\n");
        sb.append("bms_jvm_active_threads ").append(activeThreads).append("\n");

        return sb.toString();
    }
}
