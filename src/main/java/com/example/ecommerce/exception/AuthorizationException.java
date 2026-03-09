package com.example.ecommerce.exception;

/**
 * Exception thrown when authorization fails (insufficient permissions)
 */
public class AuthorizationException extends EcommerceException {

    public AuthorizationException(String message) {
        super(message, org.springframework.http.HttpStatus.FORBIDDEN, "AUTHORIZATION_FAILED");
    }

    public AuthorizationException(String message, Throwable cause) {
        super(message, cause, org.springframework.http.HttpStatus.FORBIDDEN, "AUTHORIZATION_FAILED");
    }
}