package com.example.ecommerce.exception;

/**
 * Exception thrown when attempting to create a resource that already exists
 */
public class DuplicateResourceException extends EcommerceException {

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s: %s", resourceName, fieldName, fieldValue),
              org.springframework.http.HttpStatus.CONFLICT,
              "DUPLICATE_RESOURCE");
    }

    public DuplicateResourceException(String message) {
        super(message, org.springframework.http.HttpStatus.CONFLICT, "DUPLICATE_RESOURCE");
    }

    public DuplicateResourceException(String message, Throwable cause) {
        super(message, cause, org.springframework.http.HttpStatus.CONFLICT, "DUPLICATE_RESOURCE");
    }
}