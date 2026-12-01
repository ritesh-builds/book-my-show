package com.movieticketbooking.bootstrap;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Verifies Redis connection health before handling distributed lock requests.
 */
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class RedisConnectionBootstrap implements CommandLineRunner {

    private final ObjectProvider<StringRedisTemplate> redisTemplateProvider;

    @Override
    public void run(String... args) {
        StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
        if (redisTemplate == null) {
            log.warn("[Bootstrap:Redis] Client unavailable. Operating in in-memory lock mode.");
            return;
        }

        try {
            String ping = redisTemplate.getConnectionFactory().getConnection().ping();
            if ("PONG".equalsIgnoreCase(ping)) {
                log.info("[Bootstrap:Redis] Connected successfully (Atomic Seat Locking Active)");
            }
        } catch (Exception e) {
            log.warn("[Bootstrap:Redis] Server offline ({}). In-memory lock fallback enabled.", e.getMessage());
        }
    }
}
