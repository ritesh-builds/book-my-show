package com.movieticketbooking.bootstrap;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Final startup banner logging ready-to-use endpoints once all initializers finish.
 */
@Slf4j
@Component
@Order(3)
public class ApplicationStartupRunner implements CommandLineRunner {

    @Override
    public void run(String... args) {
        log.info("=================================================================");
        log.info("  MOVIE TICKET BOOKING — JAVA 21 SPRING BOOT PRIMARY BACKEND");
        log.info("=================================================================");
        log.info("[Ready] API Server Port: 8080 (Virtual Threads Enabled)");
        log.info("[Ready] Swagger UI: http://localhost:8080/swagger-ui.html");
        log.info("[Ready] Health Check: http://localhost:8080/api/v1/health");
        log.info("[Ready] Prometheus Metrics: http://localhost:8080/metrics");
        log.info("=================================================================");
    }
}
