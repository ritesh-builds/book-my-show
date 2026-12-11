package com.movieticketbooking.service;

import com.movieticketbooking.dto.CreateBookingRequest;
import com.movieticketbooking.exception.BadRequestException;
import com.movieticketbooking.exception.ConflictException;
import com.movieticketbooking.integrations.PaymentGateway;
import com.movieticketbooking.integrations.PaymentGatewayRegistry;
import com.movieticketbooking.integrations.payment.RazorpayService;
import com.movieticketbooking.integrations.payment.StripeService;
import com.movieticketbooking.model.Booking;
import com.movieticketbooking.model.Show;
import com.movieticketbooking.repository.impl.InMemoryBookingRepository;
import com.movieticketbooking.repository.impl.InMemorySeedStore;
import com.movieticketbooking.repository.impl.InMemoryShowRepository;
import com.movieticketbooking.repository.impl.InMemoryUserRepository;
import com.movieticketbooking.service.impl.BookingServiceImpl;
import com.movieticketbooking.service.impl.SeatLockServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookingServiceImplTest {

    private InMemorySeedStore store;
    private InMemoryBookingRepository bookingRepo;
    private SeatLockServiceImpl lockService;
    private PaymentGatewayRegistry gatewayRegistry;
    private BookingServiceImpl bookingService;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        store = new InMemorySeedStore();
        store.getShows().add(Show.builder()
                .id("s_test")
                .movie("Kalki 2898 AD")
                .cinemaId("cn_knl_1")
                .price(300)
                .isActive(true)
                .build());

        bookingRepo = new InMemoryBookingRepository(store);
        ObjectProvider<StringRedisTemplate> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(null);
        lockService = new SeatLockServiceImpl(bookingRepo, provider, true);

        gatewayRegistry = new PaymentGatewayRegistry(
                List.of(new RazorpayService(""), new StripeService("")),
                "RAZORPAY"
        );

        bookingService = new BookingServiceImpl(
                new InMemoryShowRepository(store),
                new InMemoryUserRepository(store),
                bookingRepo,
                lockService,
                gatewayRegistry,
                Collections.emptyList()
        );
    }

    @Test
    void rejectsBookingWhenPaymentSignatureIsInvalid() {
        lockService.lockSeats("s_test", List.of("H1"), "u_buyer");

        CreateBookingRequest request = CreateBookingRequest.builder()
                .showId("s_test")
                .userId("u_buyer")
                .seatIds(List.of("H1"))
                .gateway("RAZORPAY")
                .orderId("order_unknown")
                .paymentId("pay_123")
                .signature("forged_signature")
                .build();

        assertThrows(BadRequestException.class, () -> bookingService.createBooking(request));
        assertFalse(bookingRepo.getBookedSeats("s_test").contains("H1"));
    }

    @Test
    void rejectsUnsupportedGatewayGracefully() {
        lockService.lockSeats("s_test", List.of("H2"), "u_buyer");

        CreateBookingRequest request = CreateBookingRequest.builder()
                .showId("s_test")
                .userId("u_buyer")
                .seatIds(List.of("H2"))
                .gateway("UNKNOWN_PG")
                .orderId("order_1")
                .paymentId("pay_1")
                .signature("sig_1")
                .build();

        assertThrows(BadRequestException.class, () -> bookingService.createBooking(request));
    }

    @Test
    void rejectsBookingWhenLockIsHeldByAnotherUser() {
        lockService.lockSeats("s_test", List.of("B2"), "u_victim");
        PaymentGateway.PaymentOrder order = gatewayRegistry.resolve("RAZORPAY").createOrder(300, "rcpt_1");

        CreateBookingRequest attackerReq = CreateBookingRequest.builder()
                .showId("s_test")
                .userId("u_attacker")
                .seatIds(List.of("B2"))
                .gateway("RAZORPAY")
                .orderId(order.getOrderId())
                .paymentId("pay_attack")
                .signature(order.getSignature())
                .build();

        assertThrows(ConflictException.class, () -> bookingService.createBooking(attackerReq));
        assertFalse(bookingRepo.getBookedSeats("s_test").contains("B2"));
    }

    @Test
    void confirmsVipSeatViaPluggableStripeGatewayAndReleasesLock() {
        lockService.lockSeats("s_test", List.of("H1"), "u_buyer");
        PaymentGateway stripe = gatewayRegistry.resolve("STRIPE");
        PaymentGateway.PaymentOrder order = stripe.createOrder(480, "rcpt_vip");

        CreateBookingRequest validReq = CreateBookingRequest.builder()
                .showId("s_test")
                .userId("u_buyer")
                .seatIds(List.of("H1"))
                .gateway("STRIPE")
                .paymentMethod("Credit / Debit Card")
                .orderId(order.getOrderId())
                .paymentId("pay_stripe_1")
                .signature(order.getSignature())
                .build();

        Booking booking = bookingService.createBooking(validReq);
        assertEquals("CONFIRMED", booking.getStatus());
        assertEquals("STRIPE", booking.getPaymentGateway());
        assertEquals(480, booking.getTotalAmount());
        assertTrue(bookingRepo.getBookedSeats("s_test").contains("H1"));
        assertTrue(lockService.getSeatLockStatus("s_test", List.of("H1")).isEmpty());
    }

    @Test
    void rejectsBookingWhenOrderAmountDoesNotMatchSeats() {
        lockService.lockSeats("s_test", List.of("H1"), "u_buyer");
        // Create cheap order for INR 300 while trying to confirm a VIP seat worth INR 480
        PaymentGateway.PaymentOrder underpaidOrder = gatewayRegistry.resolve("RAZORPAY").createOrder(300, "rcpt_cheap");

        CreateBookingRequest mismatchReq = CreateBookingRequest.builder()
                .showId("s_test")
                .userId("u_buyer")
                .seatIds(List.of("H1"))
                .gateway("RAZORPAY")
                .orderId(underpaidOrder.getOrderId())
                .paymentId("pay_mismatch")
                .signature(underpaidOrder.getSignature())
                .build();

        assertThrows(BadRequestException.class, () -> bookingService.createBooking(mismatchReq));
        assertFalse(bookingRepo.getBookedSeats("s_test").contains("H1"));
    }
}
