package com.movieticketbooking.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a required distributed backend dependency (e.g. Redis) is unavailable
 * and fail-closed safety mode is enabled.
 */
public class ServiceUnavailableException extends AppException {

    public ServiceUnavailableException(String message) {
        super(message, HttpStatus.SERVICE_UNAVAILABLE, "LOCK_SERVICE_UNAVAILABLE");
    }
}
