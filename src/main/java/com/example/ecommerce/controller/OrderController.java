
package com.example.ecommerce.controller;

import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.service.CustomerService;
import com.example.ecommerce.service.OrderService;
import com.example.ecommerce.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*", maxAge = 3600)
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtUtil jwtUtil;

    private Customer getAuthenticatedCustomer(String token) {
        String bearerToken = token.replace("Bearer ", "");
        String username = jwtUtil.extractUsername(bearerToken);
        return customerService.getCustomerByUsername(username);
    }

    // API 9: USER - Create order from cart
    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@RequestHeader("Authorization") String token) {
        Customer customer = getAuthenticatedCustomer(token);
        Order createdOrder = orderService.createOrderFromCart(customer);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "Order created successfully", "data", createdOrder));
    }

    // API 10: USER - Get my orders
    @GetMapping
    public ResponseEntity<Map<String, Object>> getMyOrders(@RequestHeader("Authorization") String token) {
        Customer customer = getAuthenticatedCustomer(token);
        List<Order> orders = orderService.getOrdersByUsername(customer.getUser().getUsername());
        return ResponseEntity.ok(Map.of("message", "My orders retrieved", "count", orders.size(), "data", orders));
    }
}
