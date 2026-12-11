package com.movieticketbooking.repository.impl;

import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Shared resilience wrapper around MongoTemplate. Trips a short cooldown when
 * MongoDB is offline so requests fall back immediately to InMemorySeedStore.
 */
@Slf4j
@Component
public class MongoResilienceSupport {

    private static final long COOLDOWN_MS = 15_000L;

    private final ObjectProvider<MongoTemplate> mongoTemplateProvider;
    private volatile long retryAfterEpochMs = 0L;
    private volatile boolean warnedOffline = false;

    public MongoResilienceSupport(ObjectProvider<MongoTemplate> mongoTemplateProvider) {
        this.mongoTemplateProvider = mongoTemplateProvider;
    }

    public MongoTemplate getIfHealthy() {
        MongoTemplate template = mongoTemplateProvider.getIfAvailable();
        if (template == null || System.currentTimeMillis() < retryAfterEpochMs) {
            return null;
        }
        return template;
    }

    public <T> T executeOrFallback(Function<MongoTemplate, T> mongoAction, Supplier<T> fallbackAction) {
        MongoTemplate template = getIfHealthy();
        if (template != null) {
            try {
                T result = mongoAction.apply(template);
                warnedOffline = false;
                return result;
            } catch (Exception e) {
                markOffline(e);
            }
        }
        return fallbackAction.get();
    }

    public boolean isHealthy() {
        MongoTemplate template = mongoTemplateProvider.getIfAvailable();
        if (template == null) {
            return false;
        }
        try {
            Document res = template.executeCommand(new Document("ping", 1));
            warnedOffline = false;
            retryAfterEpochMs = 0L;
            return res != null;
        } catch (Exception e) {
            markOffline(e);
            return false;
        }
    }

    private void markOffline(Exception e) {
        retryAfterEpochMs = System.currentTimeMillis() + COOLDOWN_MS;
        if (!warnedOffline) {
            warnedOffline = true;
            log.warn("[MongoDB] Unavailable ({}). Failing over to InMemorySeedStore for {}ms.",
                    e.getMessage(), COOLDOWN_MS);
        }
    }
}
