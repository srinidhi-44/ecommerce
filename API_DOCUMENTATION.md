# E-Commerce Application API Documentation

## Overview
This is a comprehensive real-world e-commerce application with complete CRUD operations for products, customers, orders, ratings, and more.

---

## 1. PRODUCT MANAGEMENT ENDPOINTS

### Create Product
```
POST /api/products
Content-Type: application/json

{
  "name": "Laptop",
  "description": "High-performance laptop",
  "price": 999.99,
  "stock": 50,
  "category": {
    "id": 1
  },
  "active": true
}

Response: 201 Created
{
  "message": "Product created successfully",
  "data": {
    "id": 1,
    "name": "Laptop",
    "price": 999.99,
    "stock": 50,
    "averageRating": 0.0,
    "active": true
  }
}
```

### Get All Products
```
GET /api/products

Response: 200 OK
{
  "message": "Products retrieved",
  "count": 10,
  "data": [...]
}
```

### Get Product by ID
```
GET /api/products/{id}

Response: 200 OK
{
  "message": "Product retrieved",
  "data": {...}
}
```

### Get Active Products
```
GET /api/products/active

Response: 200 OK
{
  "message": "Active products retrieved",
  "count": 8,
  "data": [...]
}
```

### Get Products by Category
```
GET /api/products/category/{categoryId}

Response: 200 OK
{
  "message": "Products retrieved",
  "count": 5,
  "data": [...]
}
```

### Update Product
```
PUT /api/products/{id}
Content-Type: application/json

{
  "name": "Updated Laptop",
  "price": 1099.99,
  "stock": 45
}

Response: 200 OK
{
  "message": "Product updated successfully",
  "data": {...}
}
```

### Delete Product
```
DELETE /api/products/{id}

Response: 200 OK
{
  "message": "Product deleted successfully"
}
```

### Deactivate Product (Soft Delete)
```
PATCH /api/products/{id}/deactivate

Response: 200 OK
{
  "message": "Product deactivated successfully"
}
```

### Decrease Stock
```
PATCH /api/products/{id}/stock/decrease?quantity=5

Response: 200 OK
{
  "message": "Stock decreased",
  "quantity": 5
}
```

### Increase Stock
```
PATCH /api/products/{id}/stock/increase?quantity=10

Response: 200 OK
{
  "message": "Stock increased",
  "quantity": 10
}
```

---

## 2. CATEGORY MANAGEMENT ENDPOINTS

### Create Category
```
POST /api/categories
Content-Type: application/json

{
  "name": "Electronics",
  "description": "Electronic devices and gadgets"
}

Response: 201 Created
```

### Get All Categories
```
GET /api/categories

Response: 200 OK
{
  "message": "Categories retrieved",
  "count": 6,
  "data": [...]
}
```

### Get Category by ID
```
GET /api/categories/{id}
```

### Update Category
```
PUT /api/categories/{id}
Content-Type: application/json

{
  "name": "Updated Electronics",
  "description": "Updated description"
}
```

### Delete Category
```
DELETE /api/categories/{id}
```

---

## 3. CART MANAGEMENT ENDPOINTS

### Add to Cart
```
POST /api/cart/add?productId=1&quantity=2
Authorization: Bearer {token}

Response: 201 Created
{
  "message": "Item added to cart",
  "productId": 1,
  "quantity": 2
}
```

### Get Cart
```
GET /api/cart
Authorization: Bearer {token}

Response: 200 OK
{
  "message": "Cart retrieved",
  "data": [...]
}
```

### Update Cart Item
```
PUT /api/cart/update/{cartItemId}?quantity=3

Response: 200 OK
{
  "message": "Cart item updated",
  "data": {...}
}
```

### Remove from Cart
```
DELETE /api/cart/remove/{cartItemId}

Response: 200 OK
{
  "message": "Item removed from cart"
}
```

### Clear Cart
```
DELETE /api/cart/clear
Authorization: Bearer {token}

Response: 200 OK
{
  "message": "Cart cleared"
}
```

---

## 4. ORDER MANAGEMENT ENDPOINTS

### Create Order from Cart
```
POST /api/orders/create
Authorization: Bearer {token}

Response: 201 Created
{
  "message": "Order created successfully",
  "data": {
    "id": 1,
    "status": "PENDING",
    "totalAmount": 2999.97
  }
}
```

### Get Order by ID
```
GET /api/orders/{id}

Response: 200 OK
{
  "message": "Order retrieved",
  "data": {...}
}
```

### Get User Orders
```
GET /api/orders/user/{username}

Response: 200 OK
{
  "message": "Orders retrieved",
  "count": 5,
  "data": [...]
}
```

### Get All Orders
```
GET /api/orders

Response: 200 OK
{
  "message": "All orders retrieved",
  "count": 15,
  "data": [...]
}
```

### Update Order Status
```
PATCH /api/orders/{id}/status?status=SHIPPED

Valid statuses: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED, REFUNDED

Response: 200 OK
{
  "message": "Order status updated",
  "data": {...}
}
```

### Cancel Order
```
POST /api/orders/{id}/cancel

Response: 200 OK
{
  "message": "Order cancelled successfully"
}
```

### Get Order Items
```
GET /api/orders/{id}/items

Response: 200 OK
{
  "message": "Order items retrieved",
  "count": 3,
  "data": [...]
}
```

### Get Order Total
```
GET /api/orders/{id}/total

Response: 200 OK
{
  "message": "Order total retrieved",
  "total": 2999.97
}
```

---

## 5. RATING & REVIEW ENDPOINTS

### Create Review
```
POST /api/reviews
Content-Type: application/json

{
  "product": {
    "id": 1
  },
  "customer": {
    "id": 1
  },
  "rating": 5,
  "title": "Excellent product!",
  "reviewText": "This product exceeded my expectations..."
}

Response: 201 Created
```

### Get Review by ID
```
GET /api/reviews/{id}
```

### Get Product Reviews
```
GET /api/reviews/product/{productId}

Response: 200 OK
{
  "message": "Product reviews retrieved",
  "count": 8,
  "data": [...]
}
```

### Update Review
```
PUT /api/reviews/{id}
Content-Type: application/json

{
  "rating": 4,
  "title": "Good product",
  "reviewText": "Updated review text"
}
```

### Delete Review
```
DELETE /api/reviews/{id}
```

---

## 6. ERROR RESPONSES

### 401 Unauthorized
```json
{
  "errorCode": "AUTHENTICATION_FAILED",
  "message": "401 Unauthorized: Invalid or expired JWT token",
  "timestamp": "2026-03-05T23:20:00",
  "path": "/api/orders",
  "fieldErrors": {
    "authentication": "Valid authentication token required"
  }
}
```

### 403 Forbidden
```json
{
  "errorCode": "ACCESS_DENIED",
  "message": "403 Forbidden: You don't have permission to access this resource",
  "timestamp": "2026-03-05T23:20:00",
  "path": "/api/admin/users",
  "fieldErrors": {
    "authorization": "Insufficient permissions to access this resource",
    "required_role": "Check your user roles and permissions"
  }
}
```

### 400 Bad Request (Validation Error)
```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Request validation failed - please check the field errors",
  "timestamp": "2026-03-05T23:20:00",
  "path": "/api/products",
  "fieldErrors": {
    "price": "must be greater than 0",
    "stock": "must not be null"
  }
}
```

### 404 Not Found
```json
{
  "errorCode": "NOT_FOUND",
  "message": "Product not found with id: 999",
  "timestamp": "2026-03-05T23:20:00",
  "path": "/api/products/999"
}
```

---

## DATABASE QUERIES

### Top 10 Best-Selling Products
```sql
SELECT p.id, p.name, SUM(oi.quantity) as total_sold, p.average_rating
FROM product p
LEFT JOIN order_item oi ON p.id = oi.product_id
GROUP BY p.id
ORDER BY total_sold DESC
LIMIT 10;
```

### Total Sales by Category
```sql
SELECT c.name, COUNT(oi.id) as items_sold, SUM(oi.subtotal) as total_revenue
FROM category c
LEFT JOIN product p ON c.id = p.category_id
LEFT JOIN order_item oi ON p.id = oi.product_id
GROUP BY c.id;
```

### Customer Order History
```sql
SELECT o.id, o.created_at, o.status, o.total_amount
FROM orders o
WHERE o.username = 'johndoe'
ORDER BY o.created_at DESC;
```

### Average Product Rating
```sql
SELECT p.id, p.name, AVG(rr.rating) as avg_rating, COUNT(rr.id) as review_count
FROM product p
LEFT JOIN rating_review rr ON p.id = rr.product_id
GROUP BY p.id
ORDER BY avg_rating DESC;
```

### Inventory Status
```sql
SELECT p.id, p.name, p.stock, p.sold_count, c.name as category
FROM product p
JOIN category c ON p.category_id = c.id
WHERE p.stock < 10
ORDER BY p.stock ASC;
```

---

## AUTHENTICATION

All endpoints except `/api/auth/**` and `/api/products/**` require JWT token:

```
Authorization: Bearer {your_jwt_token_here}
```

---

## SAMPLE TEST DATA

The database includes sample data for:
- 3 Users (admin, user1, agent1)
- 6 Categories
- 8 Products
- 2 Customers

Check `ecommerce_schema.sql` for complete data setup.