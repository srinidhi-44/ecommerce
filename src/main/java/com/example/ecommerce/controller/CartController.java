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

    private Customer getAuthenticatedCustomer(String token) {
        String bearerToken = token.replace("Bearer ", "");
        String username = jwtUtil.extractUsername(bearerToken);
        return customerService.getCustomerByUsername(username);
    }

    // API 6: USER - Get cart
    @GetMapping
    public ResponseEntity<Map<String, Object>> getCart(@RequestHeader("Authorization") String token) {
        Customer customer = getAuthenticatedCustomer(token);
        List<CartItem> items = cartService.getCartItems(customer);
        return ResponseEntity.ok(Map.of("message", "Cart retrieved", "count", items.size(), "data", items));
    }

    // API 7: USER - Add to cart
    @PostMapping
    public ResponseEntity<Map<String, Object>> addToCart(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            @RequestHeader("Authorization") String token) {
        
        Customer customer = getAuthenticatedCustomer(token);
        CartItem cartItem = cartService.addToCart(customer, productId, quantity);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "Item added to cart", "data", cartItem));
    }

    // API 8: USER - Remove from cart
    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Map<String, Object>> removeFromCart(
            @PathVariable Long cartItemId,
            @RequestHeader("Authorization") String token) {
        String bearerToken = token.replace("Bearer ", "");
        String username = jwtUtil.extractUsername(bearerToken);
        Customer customer = customerService.getCustomerByUsername(username);
        
        // Verify the cart item belongs to the current user
        CartItem cartItem = cartService.getCartItemById(cartItemId);
        if (!cartItem.getCustomer().getUser().getUsername().equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "You can only remove items from your own cart"));
        }
        
        cartService.removeFromCart(cartItemId);
        return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
    }
}
