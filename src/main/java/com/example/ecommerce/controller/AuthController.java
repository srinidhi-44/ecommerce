package com.example.ecommerce.controller;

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

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerCustomer(@RequestBody Map<String, String> payload) {
        
        User user = new User();
        user.setUsername(payload.get("username"));
        user.setPassword(payload.get("password"));
        user.setEmail(payload.get("email"));
        user.setRole("ROLE_USER");

        Customer customer = new Customer();
        customer.setFirstName(payload.get("firstName"));
        customer.setLastName(payload.get("lastName"));
        customer.setPhone(payload.get("phone"));
        customer.setAddress(payload.get("address"));
        
        CustomerRegistrationRequest request = new CustomerRegistrationRequest();
        request.setUser(user);
        request.setCustomer(customer);

        Customer registeredCustomer = authService.registerCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "Customer registered successfully", "data", registeredCustomer));
    }

    @PostMapping("/register/admin")
    public ResponseEntity<Map<String, Object>> registerAdmin(@RequestBody Map<String, String> payload) {
        
        User user = new User();
        user.setUsername(payload.get("username"));
        user.setPassword(payload.get("password"));
        user.setEmail(payload.get("email"));
        user.setRole("ROLE_ADMIN");

        Customer customer = new Customer();
        customer.setFirstName(payload.get("firstName"));
        customer.setLastName(payload.get("lastName"));
        customer.setPhone(payload.get("phone"));
        customer.setAddress(payload.get("address"));
        
        CustomerRegistrationRequest request = new CustomerRegistrationRequest();
        request.setUser(user);
        request.setCustomer(customer);

        Customer registeredCustomer = authService.registerCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "Admin registered successfully", "data", registeredCustomer));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        
        System.out.println("AuthController.login() - Login attempt for username: " + username);
        
        return authService.login(username, password);
    }
}