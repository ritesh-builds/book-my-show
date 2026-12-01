package com.movieticketbooking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when authentication fails or a JWT token is invalid/missing.
 */
public class UnauthorizedException extends AppException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }
}
