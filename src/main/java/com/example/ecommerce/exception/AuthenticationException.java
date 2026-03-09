package com.example.ecommerce.exception;

/**
 * Exception thrown when authentication fails
 */
public class AuthenticationException extends EcommerceException {

    public AuthenticationException(String message) {
        super(message, org.springframework.http.HttpStatus.UNAUTHORIZED, "AUTHENTICATION_FAILED");
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause, org.springframework.http.HttpStatus.UNAUTHORIZED, "AUTHENTICATION_FAILED");
    }
}