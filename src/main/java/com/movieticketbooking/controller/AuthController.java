package com.movieticketbooking.controller;

import com.movieticketbooking.dto.ApiResponse;
import com.movieticketbooking.dto.AuthRequest;
import com.movieticketbooking.dto.AuthResponse;
import com.movieticketbooking.dto.RegisterRequest;
import com.movieticketbooking.model.User;
import com.movieticketbooking.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User Sign In, Sign Up & JWT Profile Verification")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login with email & password")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ApiResponse.ok(authService.login(request), "Login successful");
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new user account")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request), "Registration successful");
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile")
    public ApiResponse<User> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        return ApiResponse.ok(authService.getUserFromToken(authHeader));
    }
}
