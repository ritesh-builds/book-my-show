package com.movieticketbooking.service;

import com.movieticketbooking.exception.AppException;
import com.movieticketbooking.exception.ConflictException;
import com.movieticketbooking.repository.impl.InMemoryBookingRepository;
import com.movieticketbooking.repository.impl.InMemorySeedStore;
import com.movieticketbooking.service.impl.SeatLockServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SeatLockServiceImplTest {

    @SuppressWarnings("unchecked")
    private ObjectProvider<StringRedisTemplate> emptyRedisProvider() {
        ObjectProvider<StringRedisTemplate> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(null);
        return provider;
    }

    @Test
    void concurrentLockAttemptsAllowOnlySingleWinner() throws InterruptedException {
        InMemoryBookingRepository bookingRepo = new InMemoryBookingRepository(new InMemorySeedStore());
        SeatLockServiceImpl service = new SeatLockServiceImpl(bookingRepo, emptyRedisProvider(), true);

        int threads = 16;
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threads);
        AtomicInteger winners = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        for (int i = 0; i < threads; i++) {
            final String userId = "user_" + i;
            pool.submit(() -> {
                try {
                    startGate.await();
                    service.lockSeats("s_knl_1", List.of("B6"), userId);
                    winners.incrementAndGet();
                } catch (ConflictException e) {
                    conflicts.incrementAndGet();
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }
        startGate.countDown();
        doneGate.await();
        pool.shutdown();

        assertEquals(1, winners.get());
        assertEquals(threads - 1, conflicts.get());
    }

    @Test
    void partialMultiSeatConflictRollsBackPreviousLocks() {
        InMemoryBookingRepository bookingRepo = new InMemoryBookingRepository(new InMemorySeedStore());
        SeatLockServiceImpl service = new SeatLockServiceImpl(bookingRepo, emptyRedisProvider(), true);

        service.lockSeats("s1", List.of("A2"), "user_blocker");

        assertThrows(ConflictException.class, () ->
                service.lockSeats("s1", List.of("A1", "A2"), "user_two"));

        Map<String, String> status = service.getSeatLockStatus("s1", List.of("A1", "A2"));
        assertFalse(status.containsKey("A1"), "A1 lock must be rolled back");
        assertEquals("user_blocker", status.get("A2"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void releaseLockUsesAtomicLuaScriptInRedis() {
        InMemoryBookingRepository bookingRepo = new InMemoryBookingRepository(new InMemorySeedStore());
        StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);

        ObjectProvider<StringRedisTemplate> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(redisTemplate);

        SeatLockServiceImpl service = new SeatLockServiceImpl(bookingRepo, provider, true);
        service.lockSeats("s1", List.of("B5"), "user_1");
        service.unlockSeats("s1", List.of("B5"), "user_1");

        verify(redisTemplate).execute(any(RedisScript.class), eq(List.of("lock:show:s1:seat:B5")), eq("user_1"));
        verify(redisTemplate, never()).delete(anyString());
    }

    @Test
    void multiInstanceModeFailsClosedWhenRedisUnavailable() {
        InMemoryBookingRepository bookingRepo = new InMemoryBookingRepository(new InMemorySeedStore());
        SeatLockServiceImpl service = new SeatLockServiceImpl(bookingRepo, emptyRedisProvider(), false);

        AppException ex = assertThrows(AppException.class, () ->
                service.lockSeats("s1", List.of("C1"), "user_1"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
    }
}
