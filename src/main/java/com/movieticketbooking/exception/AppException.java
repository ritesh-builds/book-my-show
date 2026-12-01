package com.movieticketbooking.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base unchecked exception for all domain and business rule errors.
 */
@Getter
public abstract class AppException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    protected AppException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
}
