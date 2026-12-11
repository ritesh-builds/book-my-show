package com.movieticketbooking.service.impl;

import com.movieticketbooking.exception.AppException;
import com.movieticketbooking.exception.ConflictException;
import com.movieticketbooking.repository.BookingRepository;
import com.movieticketbooking.service.SeatLockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class SeatLockServiceImpl implements SeatLockService {

    private static final Duration LOCK_TTL = Duration.ofMinutes(10);
    private static final long CIRCUIT_OPEN_COOLDOWN_MS = 10_000L;
    private static final String LOCK_PREFIX = "lock:show:";
    private static final DefaultRedisScript<Long> RELEASE_LOCK_SCRIPT;

    static {
        RELEASE_LOCK_SCRIPT = new DefaultRedisScript<>();
        RELEASE_LOCK_SCRIPT.setScriptText(
                "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end"
        );
        RELEASE_LOCK_SCRIPT.setResultType(Long.class);
    }

    private enum CircuitState {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    private final BookingRepository bookingRepository;
    private final ObjectProvider<StringRedisTemplate> redisTemplateProvider;
    private final boolean allowMemoryFallback;
    private final Map<String, LockInfo> memoryLocks = new ConcurrentHashMap<>();

    @Autowired
    public SeatLockServiceImpl(
            BookingRepository bookingRepository,
            ObjectProvider<StringRedisTemplate> redisTemplateProvider,
            @Value("${app.seat-lock.allow-memory-fallback:true}") boolean allowMemoryFallback) {
        this.bookingRepository = bookingRepository;
        this.redisTemplateProvider = redisTemplateProvider;
        this.allowMemoryFallback = allowMemoryFallback;
    }

    // Circuit Breaker state avoids blocking every request on a dead Redis port
    private final AtomicReference<CircuitState> circuitState = new AtomicReference<>(CircuitState.CLOSED);
    private final AtomicBoolean halfOpenProbeInFlight = new AtomicBoolean(false);
    private volatile long openUntilEpochMs = 0L;

    private static class LockInfo {
        final String userId;
        final long expiresAt;

        LockInfo(String userId, long ttlMillis) {
            this.userId = userId;
            this.expiresAt = System.currentTimeMillis() + ttlMillis;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    /**
     * Atomically locks all requested seats for 10 minutes.
     * Rolls back previously acquired locks and throws ConflictException if any seat fails.
     */
    @Override
    public void lockSeats(String showId, List<String> seatIds, String userId) {
        Set<String> alreadyBooked = bookingRepository.getBookedSeats(showId);
        for (String seatId : seatIds) {
            if (alreadyBooked.contains(seatId)) {
                throw new ConflictException("Seat " + seatId + " is already booked.");
            }
        }

        List<String> acquiredLocks = new ArrayList<>();

        for (String seatId : seatIds) {
            String lockKey = buildLockKey(showId, seatId);
            boolean acquired = tryAcquireLock(lockKey, userId);

            if (acquired) {
                acquiredLocks.add(lockKey);
            } else {
                log.warn("Seat conflict on {} for user {}. Rolling back {} locks.", seatId, userId, acquiredLocks.size());
                for (String rollbackKey : acquiredLocks) {
                    releaseLock(rollbackKey, userId);
                }
                throw new ConflictException("One or more selected seats are already locked or booked.");
            }
        }

        log.info("Successfully locked {} seats for show: {} by user: {}", seatIds.size(), showId, userId);
    }

    @Override
    public void unlockSeats(String showId, List<String> seatIds, String userId) {
        for (String seatId : seatIds) {
            releaseLock(buildLockKey(showId, seatId), userId);
        }
        log.info("Released {} seats for show: {} by user: {}", seatIds.size(), showId, userId);
    }

    @Override
    public Map<String, String> getSeatLockStatus(String showId, List<String> seatIds) {
        Map<String, String> result = new HashMap<>();

        for (String seatId : seatIds) {
            String lockedBy = getLockOwner(buildLockKey(showId, seatId));
            if (lockedBy != null) {
                result.put(seatId, lockedBy);
            }
        }

        return result;
    }

    private boolean tryAcquireLock(String lockKey, String userId) {
        StringRedisTemplate redisTemplate = acquireRedisClient();
        if (redisTemplate != null) {
            try {
                Boolean success = redisTemplate.opsForValue().setIfAbsent(lockKey, userId, LOCK_TTL);
                onRedisSuccess();
                return Boolean.TRUE.equals(success);
            } catch (Exception e) {
                onRedisFailure(e);
            }
        }

        ensureMemoryFallbackAllowed();

        synchronized (memoryLocks) {
            LockInfo current = memoryLocks.get(lockKey);
            if (current != null && !current.isExpired()) {
                return false;
            }
            memoryLocks.put(lockKey, new LockInfo(userId, LOCK_TTL.toMillis()));
            return true;
        }
    }

    private void releaseLock(String lockKey, String userId) {
        StringRedisTemplate redisTemplate = acquireRedisClient();
        if (redisTemplate != null) {
            try {
                // Atomic check-and-delete via Lua prevents deleting another user's lock after expiry
                redisTemplate.execute(RELEASE_LOCK_SCRIPT, Collections.singletonList(lockKey), userId);
                onRedisSuccess();
                return;
            } catch (Exception e) {
                onRedisFailure(e);
            }
        }

        if (!allowMemoryFallback) {
            return;
        }

        synchronized (memoryLocks) {
            LockInfo current = memoryLocks.get(lockKey);
            if (current != null && userId.equals(current.userId)) {
                memoryLocks.remove(lockKey);
            }
        }
    }

    private String getLockOwner(String lockKey) {
        StringRedisTemplate redisTemplate = acquireRedisClient();
        if (redisTemplate != null) {
            try {
                String owner = redisTemplate.opsForValue().get(lockKey);
                onRedisSuccess();
                return owner;
            } catch (Exception e) {
                onRedisFailure(e);
            }
        }

        ensureMemoryFallbackAllowed();

        LockInfo info = memoryLocks.get(lockKey);
        if (info != null && !info.isExpired()) {
            return info.userId;
        }
        return null;
    }

    private void ensureMemoryFallbackAllowed() {
        if (!allowMemoryFallback) {
            throw new AppException(
                    "Distributed lock store unavailable; in-memory fallback disabled in multi-instance mode",
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "LOCK_SERVICE_UNAVAILABLE"
            );
        }
    }

    /**
     * Evaluates Circuit Breaker state (CLOSED / OPEN / HALF_OPEN) before hitting Redis.
     */
    private StringRedisTemplate acquireRedisClient() {
        StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
        if (redisTemplate == null) {
            return null;
        }

        CircuitState state = circuitState.get();
        if (state == CircuitState.CLOSED) {
            return redisTemplate;
        }

        if (state == CircuitState.OPEN) {
            if (System.currentTimeMillis() < openUntilEpochMs) {
                return null;
            }
            // Cooldown elapsed: allow a single request through as HALF_OPEN probe
            if (circuitState.compareAndSet(CircuitState.OPEN, CircuitState.HALF_OPEN)
                    && halfOpenProbeInFlight.compareAndSet(false, true)) {
                log.info("[CircuitBreaker:Redis] Transitioning OPEN -> HALF_OPEN (probing Redis)");
                return redisTemplate;
            }
            return null;
        }

        // In HALF_OPEN, only the single probe request hits Redis; others fail fast to memoryLocks
        return null;
    }

    private void onRedisSuccess() {
        if (circuitState.get() != CircuitState.CLOSED) {
            circuitState.set(CircuitState.CLOSED);
            halfOpenProbeInFlight.set(false);
            log.info("[CircuitBreaker:Redis] Transitioned -> CLOSED (Redis healthy)");
        }
    }

    private void onRedisFailure(Exception ex) {
        openUntilEpochMs = System.currentTimeMillis() + CIRCUIT_OPEN_COOLDOWN_MS;
        halfOpenProbeInFlight.set(false);
        CircuitState previous = circuitState.getAndSet(CircuitState.OPEN);
        if (previous != CircuitState.OPEN) {
            log.warn("[CircuitBreaker:Redis] Transitioned {} -> OPEN for {}ms ({})",
                    previous, CIRCUIT_OPEN_COOLDOWN_MS, ex.getMessage());
        }
    }

    private String buildLockKey(String showId, String seatId) {
        return LOCK_PREFIX + showId + ":seat:" + seatId;
    }
}
