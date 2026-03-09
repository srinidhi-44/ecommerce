package com.example.ecommerce.exception;

/**
 * Exception thrown when input validation fails
 */
public class ValidationException extends EcommerceException {

    public ValidationException(String message) {
        super(message, org.springframework.http.HttpStatus.BAD_REQUEST, "VALIDATION_ERROR");
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause, org.springframework.http.HttpStatus.BAD_REQUEST, "VALIDATION_ERROR");
    }
}