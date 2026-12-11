package com.movieticketbooking.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.movieticketbooking.dto.AuthRequest;
import com.movieticketbooking.dto.AuthResponse;
import com.movieticketbooking.dto.RegisterRequest;
import com.movieticketbooking.exception.UnauthorizedException;
import com.movieticketbooking.model.User;
import com.movieticketbooking.repository.impl.InMemorySeedStore;
import com.movieticketbooking.repository.impl.InMemoryUserRepository;
import com.movieticketbooking.service.impl.AuthServiceImpl;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceImplTest {

    private static final String TEST_SECRET = "test-jwt-secret-key-at-least-32-bytes-long-1234";
    private InMemoryUserRepository userRepository;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository(new InMemorySeedStore());
        authService = new AuthServiceImpl(userRepository, TEST_SECRET);
    }

    @Test
    void registerHashesWithBCryptAndAuthenticates() {
        AuthResponse registered = authService.register(RegisterRequest.builder()
                .name("Ritesh")
                .email("ritesh@example.com")
                .password("StrongPass@123")
                .phone("9876543210")
                .build());

        assertNotNull(registered.getAccessToken());
        User stored = userRepository.findByEmail("ritesh@example.com").orElseThrow();
        assertTrue(stored.getPasswordHash().startsWith("$2a$") || stored.getPasswordHash().startsWith("$2b$"));
        assertNotEquals("StrongPass@123", stored.getPasswordHash());

        AuthResponse loggedIn = authService.login(new AuthRequest("ritesh@example.com", "StrongPass@123"));
        assertEquals(stored.getId(), loggedIn.getUser().getId());
    }

    @Test
    void loginRejectsWrongPasswordAndForgedJwt() {
        authService.register(RegisterRequest.builder()
                .name("Tester")
                .email("tester@example.com")
                .password("CorrectPass1")
                .build());

        assertThrows(UnauthorizedException.class, () ->
                authService.login(new AuthRequest("tester@example.com", "WrongPass1")));

        String forgedToken = Jwts.builder()
                .setSubject("u_demo_admin")
                .setIssuedAt(new Date())
                .signWith(Keys.hmacShaKeyFor("attacker-wrong-secret-key-minimum-32-bytes".getBytes(StandardCharsets.UTF_8)))
                .compact();

        assertThrows(UnauthorizedException.class, () ->
                authService.getUserFromToken("Bearer " + forgedToken));
    }

    @Test
    void userJsonOmitsPasswordHash() throws Exception {
        User user = User.builder()
                .id("u1")
                .name("Ritesh")
                .email("ritesh@example.com")
                .passwordHash("$2a$10$secretHashShouldNeverSerialize")
                .role("CUSTOMER")
                .build();

        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        String json = mapper.writeValueAsString(user);

        assertFalse(json.contains("passwordHash"));
        assertFalse(json.contains("secretHashShouldNeverSerialize"));
    }
}
