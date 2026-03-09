# Quick Start Guide - Real-World E-Commerce Application

## 🏃 Quick Setup (5 Minutes)

### 1️⃣ Database Setup
```bash
# Connect to MySQL
mysql -u root -p

# Run the schema script
SOURCE D:\spring-projects-workspace\ecommerce\ecommerce\src\main\resources\ecommerce_schema.sql;

# Verify tables created
SHOW TABLES;
```

Expected tables: `users`, `category`, `product`, `customer`, `cart_item`, `orders`, `order_item`, `payment`, `rating_review`

### 2️⃣ Compile & Run
```bash
cd D:\spring-projects-workspace\ecommerce\ecommerce
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```

Application starts at: **http://localhost:8080**

---

## 🧪 Testing Endpoints (Using Postman)

### A. Register & Login
```
POST http://localhost:8080/api/auth/register
Body: {
  "username": "testuser",
  "password": "Test@123"
}
```

Response: Get JWT token

```
POST http://localhost:8080/api/auth/login
Body: {
  "username": "testuser",
  "password": "Test@123"
}
```

Response: JWT token → Save this for other requests

### B. Create Category
```
POST http://localhost:8080/api/categories
Header: Content-Type: application/json
Body: {
  "name": "Laptops",
  "description": "Laptop computers"
}
```

Response: 201 Created

### C. Create Product
```
POST http://localhost:8080/api/products
Header: Content-Type: application/json
Body: {
  "name": "Dell XPS 13",
  "description": "Ultra-portable laptop",
  "price": 1299.99,
  "stock": 25,
  "category": {
    "id": 1
  },
  "active": true
}
```

Response: 201 Created → Get product ID

### D. View All Products
```
GET http://localhost:8080/api/products
```

### E. Add to Cart
```
POST http://localhost:8080/api/cart/add?productId=1&quantity=2
Header: Authorization: Bearer {YOUR_JWT_TOKEN}
```

### F. Create Order
```
POST http://localhost:8080/api/orders/create
Header: Authorization: Bearer {YOUR_JWT_TOKEN}
```

Response: Order created with auto-decreased stock

### G. Add Review
```
POST http://localhost:8080/api/reviews
Header: Content-Type: application/json
Body: {
  "product": {"id": 1},
  "customer": {"id": 1},
  "rating": 5,
  "title": "Excellent laptop!",
  "reviewText": "Best laptop I've ever used"
}
```

---

## 📊 Key Operations

### Product Operations
| Operation | Endpoint | Method |
|-----------|----------|--------|
| Create | `/api/products` | POST |
| List | `/api/products` | GET |
| Get One | `/api/products/{id}` | GET |
| Update | `/api/products/{id}` | PUT |
| Delete | `/api/products/{id}` | DELETE |
| Add Stock | `/api/products/{id}/stock/increase?quantity=10` | PATCH |
| Remove Stock | `/api/products/{id}/stock/decrease?quantity=5` | PATCH |

### Order Operations
| Operation | Endpoint | Method |
|-----------|----------|--------|
| Create from Cart | `/api/orders/create` | POST |
| Get Order | `/api/orders/{id}` | GET |
| List User Orders | `/api/orders/user/{username}` | GET |
| Update Status | `/api/orders/{id}/status?status=SHIPPED` | PATCH |
| Cancel | `/api/orders/{id}/cancel` | POST |
| Get Items | `/api/orders/{id}/items` | GET |
| Get Total | `/api/orders/{id}/total` | GET |

### Cart Operations
| Operation | Endpoint | Method |
|-----------|----------|--------|
| Add Item | `/api/cart/add?productId={id}&quantity={qty}` | POST |
| View Cart | `/api/cart` | GET |
| Update Item | `/api/cart/update/{itemId}?quantity={qty}` | PUT |
| Remove Item | `/api/cart/remove/{itemId}` | DELETE |
| Clear Cart | `/api/cart/clear` | DELETE |

### Review Operations
| Operation | Endpoint | Method |
|-----------|----------|--------|
| Create | `/api/reviews` | POST |
| Get | `/api/reviews/{id}` | GET |
| List Product Reviews | `/api/reviews/product/{productId}` | GET |
| Update | `/api/reviews/{id}` | PUT |
| Delete | `/api/reviews/{id}` | DELETE |

---

## 🗄️ Useful Database Queries

### Check Product Stock
```sql
SELECT id, name, stock, price FROM product WHERE id = 1;
```

### Get Order History
```sql
SELECT * FROM orders WHERE username = 'testuser' ORDER BY created_at DESC;
```

### View Product Reviews
```sql
SELECT rr.rating, rr.title, rr.review_text, c.first_name
FROM rating_review rr
JOIN customer c ON rr.customer_id = c.id
WHERE rr.product_id = 1
ORDER BY rr.created_at DESC;
```

### Calculate Product Rating
```sql
SELECT p.id, p.name, AVG(rr.rating) as avg_rating, COUNT(rr.id) as review_count
FROM product p
LEFT JOIN rating_review rr ON p.id = rr.product_id
WHERE p.id = 1
GROUP BY p.id;
```

### Best Sellers
```sql
SELECT p.id, p.name, SUM(oi.quantity) as total_sold
FROM product p
LEFT JOIN order_item oi ON p.id = oi.product_id
GROUP BY p.id
ORDER BY total_sold DESC
LIMIT 5;
```

---

## 🔍 Error Handling

### Missing Token (401)
```json
{
  "errorCode": "AUTHENTICATION_FAILED",
  "message": "401 Unauthorized: Invalid or expired JWT token",
  "fieldErrors": {
    "authentication": "Valid authentication token required"
  }
}
```
**Solution**: Add `Authorization: Bearer {token}` header

### No Permission (403)
```json
{
  "errorCode": "ACCESS_DENIED",
  "message": "403 Forbidden: You don't have permission to access this resource",
  "fieldErrors": {
    "authorization": "Insufficient permissions to access this resource"
  }
}
```
**Solution**: Check user role (ROLE_USER, ROLE_ADMIN, ROLE_AGENT)

### Validation Error (400)
```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "fieldErrors": {
    "price": "Product price must be greater than 0"
  }
}
```
**Solution**: Check input values

### Stock Insufficient
```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "fieldErrors": {
    "stock": "Insufficient stock for product: Dell XPS 13"
  }
}
```
**Solution**: Check available inventory before purchase

---

## 📈 Complete User Journey

### Step 1: Sign Up
```
POST /api/auth/register
Body: { "username": "john", "password": "Pass123" }
↓ Get JWT token
```

### Step 2: Browse Products
```
GET /api/products
↓ View product list with categories
```

### Step 3: Read Reviews
```
GET /api/reviews/product/1
↓ Check ratings and reviews
```

### Step 4: Add to Cart
```
POST /api/cart/add?productId=1&quantity=2
Header: Authorization: Bearer {token}
↓ Item added to cart
```

### Step 5: View Cart
```
GET /api/cart
Header: Authorization: Bearer {token}
↓ See cart items and total
```

### Step 6: Checkout
```
POST /api/orders/create
Header: Authorization: Bearer {token}
↓ Order created, stock decreased
```

### Step 7: Payment (Optional)
```
POST /api/payments/process
Body: { "orderId": 1, "amount": 2599.98, "paymentMethod": "CREDIT_CARD" }
↓ Payment processed
```

### Step 8: Review Product
```
POST /api/reviews
Body: {
  "product": {"id": 1},
  "customer": {"id": 1},
  "rating": 5,
  "title": "Great product!",
  "reviewText": "Very satisfied with purchase"
}
↓ Review added, product rating updated
```

### Step 9: Check Order Status
```
GET /api/orders/user/john
Header: Authorization: Bearer {token}
↓ View all orders with status
```

---

## ⚙️ Configuration

Check `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true
server.error.include-message=always
```

---

## 🔧 Troubleshooting

### Issue: Database connection error
**Solution**: 
- Ensure MySQL is running
- Check credentials in application.properties
- Verify database exists: `SHOW DATABASES;`

### Issue: Table not found
**Solution**:
- Run ecommerce_schema.sql
- Check `SHOW TABLES;`

### Issue: Stock not decreasing after order
**Solution**:
- Verify in database: `SELECT stock FROM product WHERE id = 1;`
- Check OrderService's decreaseStock() method

### Issue: Category required error
**Solution**:
- Create category first: `POST /api/categories`
- Use category ID in product creation

---

## 📚 Documentation Files

1. **API_DOCUMENTATION.md** - Complete endpoint reference
2. **IMPLEMENTATION_SUMMARY.md** - Detailed implementation overview
3. **ecommerce_schema.sql** - Database setup script
4. **This File** - Quick start guide

---

## 🎉 You're Ready!

Your e-commerce application is now ready with:
- ✅ 9 database tables
- ✅ 7 services with business logic
- ✅ 9+ controllers with REST endpoints
- ✅ Complete CRUD operations
- ✅ Authentication & Authorization
- ✅ Error handling
- ✅ Inventory management
- ✅ Order processing
- ✅ Rating system

**Start testing now with the endpoints above!**