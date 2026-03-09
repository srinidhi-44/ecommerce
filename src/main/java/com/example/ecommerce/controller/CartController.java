package com.example.ecommerce.controller;

import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.service.CartService;
import com.example.ecommerce.service.CustomerService;
import com.example.ecommerce.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/items")
    public ResponseEntity<Map<String, Object>> addToCart(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            @RequestHeader("Authorization") String token) {
        
        String bearerToken = token.replace("Bearer ", "");
        String username = jwtUtil.extractUsername(bearerToken);
        Customer customer = customerService.getCustomerByUsername(username);
        
        CartItem cartItem = cartService.addToCart(customer, productId, quantity);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "Item added to cart", "data", cartItem));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getCart(@RequestHeader("Authorization") String token) {
        String bearerToken = token.replace("Bearer ", "");
        String username = jwtUtil.extractUsername(bearerToken);
        Customer customer = customerService.getCustomerByUsername(username);
        List<CartItem> items = cartService.getCartItems(customer);
        return ResponseEntity.ok(Map.of("message", "Cart retrieved", "count", items.size(), "data", items));
    }

    @DeleteMapping("/remove/{cartItemId}")
    public ResponseEntity<Map<String, Object>> removeFromCart(@PathVariable Long cartItemId) {
        cartService.removeFromCart(cartItemId);
        return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
    }
}