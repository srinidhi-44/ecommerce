package com.example.ecommerce.exception;

/**
 * Exception thrown when a requested resource is not found
 */
public class ResourceNotFoundException extends EcommerceException {

    public ResourceNotFoundException(String resourceName, Object resourceId) {
        super(String.format("%s not found with id: %s", resourceName, resourceId),
              org.springframework.http.HttpStatus.NOT_FOUND,
              "RESOURCE_NOT_FOUND");
    }

    public ResourceNotFoundException(String message) {
        super(message, org.springframework.http.HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause, org.springframework.http.HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }
}