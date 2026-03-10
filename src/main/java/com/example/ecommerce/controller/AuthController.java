package com.example.ecommerce.controller;

import com.example.ecommerce.dto.LoginRequestDto;
import com.example.ecommerce.dto.RegisterRequestDto;
import jakarta.validation.Valid;
import com.example.ecommerce.dto.CustomerRegistrationRequest;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.User;
import com.example.ecommerce.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // API 1: PUBLIC - Register new user
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerCustomer(@Valid @RequestBody RegisterRequestDto payload) {
        
        User user = new User();
        user.setUsername(payload.getUsername());
        user.setPassword(payload.getPassword());
        user.setEmail(payload.getEmail());
        user.setRole("ROLE_USER");

        Customer customer = new Customer();
        customer.setFirstName(payload.getFirstName());
        customer.setLastName(payload.getLastName());
        customer.setPhone(payload.getPhone());
        customer.setAddress(payload.getAddress());
        
        CustomerRegistrationRequest request = new CustomerRegistrationRequest();
        request.setUser(user);
        request.setCustomer(customer);

        Customer registeredCustomer = authService.registerCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "Customer registered successfully", "data", registeredCustomer));
    }

    // API 2: PUBLIC - Login
    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequestDto loginRequest) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();
        
        System.out.println("AuthController.login() - Login attempt for username: " + username);
        
        return authService.login(username, password);
    }
}
