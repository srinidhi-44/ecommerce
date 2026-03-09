# Database Query Reference Guide

This guide contains commonly used SQL queries and repository method calls for the e-commerce system.

---

## Product Management Queries

### Find all products in a category
```sql
-- SQL
SELECT p.* FROM product p 
WHERE p.category_id = 1 AND p.active = true
ORDER BY p.created_at DESC;

-- Repository Method
List<Product> products = productRepository.findByCategory(category);
```

### Find products by price range
```sql
-- SQL
SELECT p.* FROM product p 
WHERE p.price BETWEEN 100 AND 1000 AND p.active = true
ORDER BY p.price ASC;

-- Repository Method
List<Product> products = productRepository.findByPriceBetween(100.0, 1000.0);
```

### Find low stock products (less than 10 items)
```sql
-- SQL
SELECT p.* FROM product p 
WHERE p.stock < 10 AND p.active = true
ORDER BY p.stock ASC;

-- Repository Method
List<Product> products = productRepository.findByStockGreaterThan(0);
// Filter in service layer for < 10

-- Direct SQL
SELECT id, name, stock FROM product WHERE stock < 10;
```

### Find products by name (search)
```sql
-- SQL
SELECT p.* FROM product p 
WHERE LOWER(p.name) LIKE '%laptop%'
AND p.active = true;

-- Repository Method
List<Product> products = productRepository.findByNameContainingIgnoreCase("laptop");
```

### Get all active products
```sql
-- SQL
SELECT p.* FROM product p WHERE p.active = true ORDER BY p.created_at DESC;

-- Repository Method
List<Product> products = productRepository.findByActiveTrue();
```

### Get product with highest rating
```sql
-- SQL
SELECT p.*, p.average_rating 
FROM product p 
WHERE p.active = true
ORDER BY p.average_rating DESC 
LIMIT 10;
```

### Get bestsellers (most sold products)
```sql
-- SQL
SELECT p.id, p.name, p.sold_count, p.price 
FROM product p 
WHERE p.active = true
ORDER BY p.sold_count DESC 
LIMIT 10;
```

---

## Category Management Queries

### Find category by name
```sql
-- SQL
SELECT * FROM category WHERE name = 'Electronics';

-- Repository Method
Category cat = categoryRepository.findByName("Electronics");
```

### Get all categories with product count
```sql
-- SQL
SELECT c.id, c.name, COUNT(p.id) as product_count
FROM category c 
LEFT JOIN product p ON c.id = p.category_id
WHERE p.active = true
GROUP BY c.id, c.name
ORDER BY product_count DESC;
```

### Get total inventory value by category
```sql
-- SQL
SELECT c.name, 
       COUNT(p.id) as product_count,
       SUM(p.stock) as total_stock,
       SUM(p.price * p.stock) as inventory_value
FROM category c 
LEFT JOIN product p ON c.id = p.category_id
WHERE p.active = true
GROUP BY c.id, c.name
ORDER BY inventory_value DESC;
```

---

## Customer Queries

### Find customer by email
```sql
-- SQL
SELECT * FROM customer WHERE email = 'john@example.com';

-- Repository Method
Customer cust = customerRepository.findByEmail("john@example.com");
```

### Find customer by user ID
```sql
-- SQL
SELECT * FROM customer WHERE user_id = 1;

-- Repository Method
Customer cust = customerRepository.findByUser(user);
```

### Get all active customers
```sql
-- SQL
SELECT * FROM customer WHERE active = true ORDER BY created_at DESC;

-- Repository Method
List<Customer> customers = customerRepository.findAll();
// Filter for active = true in service
```

### Find customers who purchased in last 30 days
```sql
-- SQL
SELECT DISTINCT c.* 
FROM customer c
INNER JOIN orders o ON c.user_id = (SELECT user_id FROM customer WHERE id = c.id)
WHERE o.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)
AND o.status IN ('CONFIRMED', 'SHIPPED', 'DELIVERED')
ORDER BY o.created_at DESC;
```

---

## Order Queries

### Get all orders for a customer
```sql
-- SQL
SELECT * FROM orders 
WHERE username = 'john_doe'
ORDER BY created_at DESC;

-- Repository Method
List<Order> orders = orderRepository.findByUsername("john_doe");
```

### Get orders by status
```sql
-- SQL
SELECT * FROM orders 
WHERE status = 'PENDING'
ORDER BY created_at ASC;

-- Repository Method
List<Order> orders = orderRepository.findByStatus("PENDING");
```

### Get pending orders (older than 24 hours)
```sql
-- SQL
SELECT * FROM orders 
WHERE status = 'PENDING' 
AND created_at < DATE_SUB(NOW(), INTERVAL 1 DAY)
ORDER BY created_at ASC;
```

### Calculate total orders and revenue by date
```sql
-- SQL
SELECT DATE(created_at) as order_date,
       COUNT(*) as order_count,
       SUM(total_amount) as daily_revenue,
       AVG(total_amount) as avg_order_value
FROM orders 
WHERE status IN ('CONFIRMED', 'SHIPPED', 'DELIVERED')
GROUP BY DATE(created_at)
ORDER BY order_date DESC
LIMIT 30;
```

### Get customer order history with items
```sql
-- SQL
SELECT o.id, o.created_at, o.status, o.total_amount,
       oi.product_id, oi.quantity, oi.unit_price,
       p.name as product_name
FROM orders o
INNER JOIN order_item oi ON o.id = oi.order_id
INNER JOIN product p ON oi.product_id = p.id
WHERE o.username = 'john_doe'
ORDER BY o.created_at DESC;

-- Repository Method
List<Order> orders = orderRepository.findByUsername("john_doe");
for (Order order : orders) {
    List<OrderItem> items = orderItemRepository.findByOrder(order);
    // Process items
}
```

---

## Cart Queries

### Get customer's current cart
```sql
-- SQL
SELECT ci.id, ci.product_id, ci.quantity,
       p.name, p.price, p.stock,
       (p.price * ci.quantity) as item_total
FROM cart_item ci
INNER JOIN product p ON ci.product_id = p.id
WHERE ci.customer_id = 1
ORDER BY ci.added_at DESC;

-- Repository Method
List<CartItem> items = cartItemRepository.findByCustomer(customer);
```

### Calculate cart total
```sql
-- SQL
SELECT SUM(p.price * ci.quantity) as cart_total
FROM cart_item ci
INNER JOIN product p ON ci.product_id = p.id
WHERE ci.customer_id = 1;

-- Service Method
Double cartTotal = cartService.getCartTotal(customer);
```

### Get carts with out-of-stock items
```sql
-- SQL
SELECT DISTINCT ci.customer_id, c.first_name, c.email
FROM cart_item ci
INNER JOIN customer c ON ci.customer_id = c.id
INNER JOIN product p ON ci.product_id = p.id
WHERE p.stock = 0 OR p.active = false;
```

---

## Rating & Review Queries

### Get all reviews for a product
```sql
-- SQL
SELECT rr.*, c.first_name, c.last_name
FROM rating_review rr
INNER JOIN customer c ON rr.customer_id = c.id
WHERE rr.product_id = 1
ORDER BY rr.created_at DESC;

-- Repository Method
List<RatingReview> reviews = ratingReviewRepository.findByProduct(product);
```

### Get average rating for a product
```sql
-- SQL
SELECT AVG(rating) as average_rating,
       COUNT(*) as review_count,
       MIN(rating) as min_rating,
       MAX(rating) as max_rating
FROM rating_review
WHERE product_id = 1;

-- Repository Method
Double avgRating = ratingReviewRepository.getAverageRatingByProductId(1L);
```

### Get rating distribution for a product
```sql
-- SQL
SELECT rating, COUNT(*) as count, 
       ROUND(COUNT(*) * 100 / (SELECT COUNT(*) FROM rating_review WHERE product_id = 1), 2) as percentage
FROM rating_review
WHERE product_id = 1
GROUP BY rating
ORDER BY rating DESC;
```

### Get most helpful reviews
```sql
-- SQL
SELECT rr.*, c.first_name, c.last_name
FROM rating_review rr
INNER JOIN customer c ON rr.customer_id = c.id
WHERE rr.product_id = 1
ORDER BY rr.helpful_count DESC
LIMIT 5;
```

### Get recent reviews (last 7 days)
```sql
-- SQL
SELECT rr.*, c.first_name, c.last_name, p.name as product_name
FROM rating_review rr
INNER JOIN customer c ON rr.customer_id = c.id
INNER JOIN product p ON rr.product_id = p.id
WHERE rr.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
ORDER BY rr.created_at DESC;
```

---

## Payment Queries

### Get payment for an order
```sql
-- SQL
SELECT * FROM payment WHERE order_id = 1;

-- Repository Method
Payment payment = paymentRepository.findByOrder(order);
```

### Get all successful payments
```sql
-- SQL
SELECT p.*, o.username, o.total_amount
FROM payment p
INNER JOIN orders o ON p.order_id = o.id
WHERE p.status = 'SUCCESS'
ORDER BY p.created_at DESC;

-- Repository Method
List<Payment> payments = paymentRepository.findByStatus("SUCCESS");
```

### Get refunded orders
```sql
-- SQL
SELECT p.*, o.*, o.username
FROM payment p
INNER JOIN orders o ON p.order_id = o.id
WHERE p.status = 'REFUNDED'
ORDER BY p.updated_at DESC;
```

### Calculate daily revenue
```sql
-- SQL
SELECT DATE(p.created_at) as payment_date,
       COUNT(p.id) as transaction_count,
       SUM(p.amount) as daily_revenue,
       AVG(p.amount) as avg_transaction
FROM payment p
WHERE p.status = 'SUCCESS'
GROUP BY DATE(p.created_at)
ORDER BY payment_date DESC
LIMIT 30;
```

---

## Inventory Management Queries

### Check low stock products
```sql
-- SQL
SELECT id, name, stock, price, 
       (price * stock) as inventory_value
FROM product
WHERE stock < 20 AND active = true
ORDER BY stock ASC;
```

### Calculate inventory value
```sql
-- SQL
SELECT 
    COUNT(*) as total_products,
    SUM(stock) as total_units,
    SUM(price * stock) as total_value,
    AVG(price) as avg_price,
    AVG(stock) as avg_stock
FROM product
WHERE active = true;
```

### Track stock movements
```sql
-- SQL
SELECT p.id, p.name, p.stock,
       COALESCE(SUM(oi.quantity), 0) as units_sold,
       (SELECT SUM(quantity) FROM cart_item WHERE product_id = p.id) as units_in_cart
FROM product p
LEFT JOIN order_item oi ON p.id = oi.product_id
WHERE p.active = true
GROUP BY p.id
ORDER BY units_sold DESC;
```

---

## Performance Analytics Queries

### Top performing products (by revenue)
```sql
-- SQL
SELECT p.id, p.name, p.price, 
       COUNT(oi.id) as times_purchased,
       SUM(oi.quantity) as total_units_sold,
       SUM(oi.quantity * oi.unit_price) as total_revenue,
       AVG(rr.rating) as avg_rating
FROM product p
LEFT JOIN order_item oi ON p.id = oi.product_id
LEFT JOIN rating_review rr ON p.id = rr.product_id
GROUP BY p.id
ORDER BY total_revenue DESC
LIMIT 10;
```

### Customer segments by spending
```sql
-- SQL
SELECT c.id, c.first_name, c.last_name, c.email,
       COUNT(o.id) as total_orders,
       SUM(o.total_amount) as lifetime_value,
       AVG(o.total_amount) as avg_order_value,
       MAX(o.created_at) as last_order_date
FROM customer c
LEFT JOIN orders o ON c.user_id = (SELECT user_id FROM customer WHERE id = c.id)
WHERE o.status IN ('CONFIRMED', 'SHIPPED', 'DELIVERED')
GROUP BY c.id
ORDER BY lifetime_value DESC;
```

### Sales trend (last 12 months)
```sql
-- SQL
SELECT DATE_TRUNC('month', o.created_at) as month,
       COUNT(o.id) as order_count,
       SUM(o.total_amount) as monthly_revenue,
       COUNT(DISTINCT o.username) as unique_customers
FROM orders o
WHERE o.status IN ('CONFIRMED', 'SHIPPED', 'DELIVERED')
  AND o.created_at >= DATE_SUB(NOW(), INTERVAL 12 MONTH)
GROUP BY DATE_TRUNC('month', o.created_at)
ORDER BY month DESC;
```

---

## Data Validation Queries

### Find orphaned records
```sql
-- SQL
-- Orders without payments
SELECT o.* FROM orders o
LEFT JOIN payment p ON o.id = p.order_id
WHERE o.status = 'CONFIRMED' AND p.id IS NULL;

-- CartItems with deleted products
SELECT ci.* FROM cart_item ci
LEFT JOIN product p ON ci.product_id = p.id
WHERE p.id IS NULL;
```

### Check data integrity
```sql
-- SQL
-- Verify all order items reference valid products
SELECT oi.* FROM order_item oi
LEFT JOIN product p ON oi.product_id = p.id
WHERE p.id IS NULL;

-- Verify all cart items reference active products
SELECT ci.* FROM cart_item ci
INNER JOIN product p ON ci.product_id = p.id
WHERE p.active = false;
```

---

## Quick Reference: Common Operations

| Operation | SQL | Repository Method |
|-----------|-----|------------------|
| Get product by ID | `SELECT * FROM product WHERE id = 1` | `productRepository.findById(1L)` |
| Get all products | `SELECT * FROM product` | `productRepository.findAll()` |
| Find by category | `WHERE category_id = 1` | `productRepository.findByCategory(cat)` |
| Find by name | `WHERE name LIKE '%text%'` | `productRepository.findByNameContainingIgnoreCase("text")` |
| Update stock | `UPDATE product SET stock = stock - 5 WHERE id = 1` | `productService.decreaseStock(1L, 5)` |
| Get cart total | `SUM(price * quantity)` | `cartService.getCartTotal(customer)` |
| Get customer orders | `WHERE username = 'john'` | `orderRepository.findByUsername("john")` |
| Get product reviews | `WHERE product_id = 1` | `ratingReviewRepository.findByProduct(product)` |
| Get avg rating | `AVG(rating) WHERE product_id = 1` | `ratingReviewRepository.getAverageRatingByProductId(1L)` |
| Process payment | `INSERT INTO payment` | `paymentService.processPayment(orderId, method, amount)` |

---

## Query Optimization Tips

✅ **Use indexes** for frequently searched columns (category_id, status, created_at)
✅ **Use LIMIT** to prevent loading entire large result sets
✅ **Use JOIN** instead of multiple queries
✅ **Filter early** with WHERE clauses before aggregation
✅ **Use COUNT(*)** for existence checks instead of SELECT *
✅ **Batch operations** when updating multiple records
✅ **Cache frequently accessed data** (categories, popular products)
✅ **Archive old orders** after 1+ years for performance