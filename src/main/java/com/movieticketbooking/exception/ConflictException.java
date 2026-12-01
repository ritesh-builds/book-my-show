package com.movieticketbooking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown on concurrency conflicts (seat already locked/booked, duplicate email).
 */
public class ConflictException extends AppException {

    public ConflictException(String message) {
        super(message, HttpStatus.CONFLICT, "CONFLICT");
    }
}
