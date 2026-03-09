package com.example.ecommerce.service;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.OrderItemRepository;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.exception.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    public Order createOrderFromCart(Customer customer) {
        List<CartItem> cartItems = cartService.getCartItems(customer);
        
        if (cartItems.isEmpty()) {
            throw new ValidationException("Cart is empty");
        }

        // --- Start Fix ---

        // 1. Prepare OrderItems and calculate total amount first.
        double totalAmount = 0.0;
        for (CartItem cartItem : cartItems) {
            if (cartItem.getProduct().getStock() < cartItem.getQuantity()) {
                throw new ValidationException("Insufficient stock for product: " + cartItem.getProduct().getName());
            }
            totalAmount += cartItem.getProduct().getPrice() * cartItem.getQuantity();
        }

        // 2. Create and save the primary Order object with the calculated total.
        Order order = new Order();
        order.setUsername(customer.getUser().getUsername());
        order.setStatus("PENDING");
        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        // 3. Now, create the OrderItem entities and associate them with the saved order.
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getProduct().getPrice());
            orderItem.setSubtotal(cartItem.getProduct().getPrice() * cartItem.getQuantity());
            orderItemRepository.save(orderItem);
            
            // 4. Decrease product stock.
            productService.decreaseStock(cartItem.getProduct().getId(), cartItem.getQuantity());
        }
        
        // --- End Fix ---
        
        // 5. Clear cart after order creation.
        cartService.clearCart(customer);
        
        return savedOrder;
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    public List<Order> getOrdersByUsername(String username) {
        return orderRepository.findByUsername(username);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order updateOrderStatus(Long id, String status) {
        Order order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public void cancelOrder(Long id) {
        Order order = getOrderById(id);
        
        if (!order.getStatus().equals("PENDING")) {
            throw new ValidationException("Only pending orders can be cancelled");
        }

        // Restore product stocks
        List<OrderItem> orderItems = orderItemRepository.findByOrder(order);
        for (OrderItem item : orderItems) {
            productService.increaseStock(item.getProduct().getId(), item.getQuantity());
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }

    public List<OrderItem> getOrderItems(Long orderId) {
        Order order = getOrderById(orderId);
        return orderItemRepository.findByOrder(order);
    }

    public Double getOrderTotal(Long orderId) {
        Order order = getOrderById(orderId);
        return order.getTotalAmount();
    }
}
