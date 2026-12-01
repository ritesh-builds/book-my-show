package com.movieticketbooking.service.impl;

import com.movieticketbooking.dto.AuthRequest;
import com.movieticketbooking.dto.AuthResponse;
import com.movieticketbooking.dto.RegisterRequest;
import com.movieticketbooking.exception.ConflictException;
import com.movieticketbooking.exception.UnauthorizedException;
import com.movieticketbooking.model.User;
import com.movieticketbooking.repository.UserRepository;
import com.movieticketbooking.service.AuthService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String SECRET_KEY = "movie-ticket-booking-secret-key-for-jwt-signing-256-bit";
    private static final long EXPIRATION_TIME_MS = 24 * 60 * 60 * 1000;

    private final UserRepository userRepository;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.getPasswordHash().equals(request.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return buildAuthResponse(user, generateToken(user));
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Email already registered: " + request.getEmail());
        }

        User newUser = User.builder()
                .id("u_" + UUID.randomUUID().toString().substring(0, 8))
                .name(request.getName())
                .email(request.getEmail().toLowerCase().trim())
                .passwordHash(request.getPassword())
                .phone(request.getPhone())
                .role("CUSTOMER")
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(newUser);
        return buildAuthResponse(newUser, generateToken(newUser));
    }

    @Override
    public User getUserFromToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        try {
            String token = authHeader.substring(7);
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return userRepository.findById(claims.getSubject())
                    .orElseThrow(() -> new UnauthorizedException("User not found for token"));
        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid or expired JWT token");
        }
    }

    private String generateToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(user.getId())
                .claim("email", user.getEmail())
                .claim("name", user.getName())
                .claim("role", user.getRole())
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + EXPIRATION_TIME_MS))
                .signWith(getSigningKey())
                .compact();
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .accessToken(token)
                .user(AuthResponse.UserDto.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .phone(user.getPhone())
                        .build())
                .build();
    }
}
