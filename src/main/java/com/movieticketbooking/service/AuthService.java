package com.movieticketbooking.service;

import com.movieticketbooking.dto.AuthRequest;
import com.movieticketbooking.dto.AuthResponse;
import com.movieticketbooking.dto.RegisterRequest;
import com.movieticketbooking.model.User;

public interface AuthService {
    AuthResponse login(AuthRequest request);
    AuthResponse register(RegisterRequest request);
    User getUserFromToken(String authHeader);
}
