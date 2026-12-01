package com.movieticketbooking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when client input violates business constraints.
 */
public class BadRequestException extends AppException {

    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "BAD_REQUEST");
    }
}
