package com.example.ecommerce.service;

import com.example.ecommerce.dto.CustomerRegistrationRequest;
import com.example.ecommerce.exception.AuthenticationException;
import com.example.ecommerce.exception.DuplicateResourceException;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.CustomerRepository;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public User registerUser(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new DuplicateResourceException("User", "username", user.getUsername());
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("ROLE_USER");
        }

        return userRepository.save(user);
    }

    public Customer registerCustomer(CustomerRegistrationRequest request) {
        User user = request.getUser();
        Customer customer = request.getCustomer();

        User registeredUser = registerUser(user);

        customer.setUser(registeredUser);
        customer.setEmail(registeredUser.getEmail());

        return customerRepository.save(customer);
    }

    public Map<String, Object> login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new AuthenticationException("Username is required");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new AuthenticationException("Password is required");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException("Invalid username or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new AuthenticationException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(username, user.getRole());
        Map<String, Object> response = new HashMap<>();
        response.put("access_token", token);
        response.put("token_type", "Bearer");
        response.put("expires_in", jwtUtil.getTokenExpirationTime());
        response.put("role", user.getRole());

        return response;
    }
}
