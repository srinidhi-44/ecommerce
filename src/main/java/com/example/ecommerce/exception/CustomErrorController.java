package com.example.ecommerce.exception;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public ResponseEntity<Map<String, Object>> handleError(HttpServletRequest request) {
        // Fix: Use jakarta.* attributes for Spring Boot 3+
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        String message = (String) request.getAttribute("jakarta.servlet.error.message");
        String path = (String) request.getAttribute("jakarta.servlet.error.request_uri");
        Throwable exception = (Throwable) request.getAttribute("jakarta.servlet.error.exception");

        if (statusCode == null) {
            statusCode = 500;
        }
        HttpStatus status = HttpStatus.valueOf(statusCode);

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("errorCode", status.name());
        errorResponse.put("message", message != null ? message : status.getReasonPhrase());
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("path", path);
        errorResponse.put("status", statusCode);

        if (statusCode == 401) {
            Map<String, String> fieldErrors = new HashMap<>();
            fieldErrors.put("authentication", "Authentication required");
            errorResponse.put("fieldErrors", fieldErrors);
        } else if (statusCode == 403) {
            Map<String, String> fieldErrors = new HashMap<>();
            fieldErrors.put("authorization", "Access denied");
            errorResponse.put("fieldErrors", fieldErrors);
        }

        return new ResponseEntity<>(errorResponse, status);
    }
}