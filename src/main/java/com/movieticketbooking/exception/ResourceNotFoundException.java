package com.movieticketbooking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a requested entity (Show, City, User, Booking) does not exist.
 */
public class ResourceNotFoundException extends AppException {

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }
}
