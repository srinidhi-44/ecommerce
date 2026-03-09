# E-Commerce Application Architecture

## System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                    CLIENT LAYER (Postman/Browser)               │
└──────────────────────────────┬──────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                       REST API LAYER                            │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │ Controllers:                                             │   │
│  │ • ProductController      • OrderController              │   │
│  │ • CategoryController     • RatingReviewController      │   │
│  │ • CartController         • AuthController              │   │
│  │ • PaymentController      • UserController              │   │
│  └──────────────────────────────────────────────────────────┘   │
└──────────────────────────────┬──────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                     BUSINESS LOGIC LAYER                        │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │ Services:                                               │   │
│  │ • ProductService (CRUD + Inventory + Rating)           │   │
│  │ • CategoryService (CRUD)                               │   │
│  │ • CustomerService (Profile Management)                 │   │
│  │ • CartService (Add/Remove/Update/Clear)               │   │
│  │ • OrderService (Create/Cancel/Status)                  │   │
│  │ • RatingReviewService (Reviews + Auto Rating)          │   │
│  │ • PaymentService (Payment Processing)                  │   │
│  │ • AuthService (Authentication)                         │   │
│  └──────────────────────────────────────────────────────────┘   │
└──────────────────────────────┬──────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                        DATA ACCESS LAYER                        │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │ Repositories (JPA):                                      │   │
│  │ • ProductRepository      • OrderRepository              │   │
│  │ • CategoryRepository     • OrderItemRepository          │   │
│  │ • CustomerRepository     • RatingReviewRepository       │   │
│  │ • CartItemRepository     • PaymentRepository            │   │
│  │ • UserRepository                                        │   │
│  └──────────────────────────────────────────────────────────┘   │
└──────────────────────────────┬──────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                      DATABASE LAYER (MySQL)                     │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │ Tables:                                                  │   │
│  │ users           → User authentication                   │   │
│  │ category        → Product categories                    │   │
│  │ product         → Product inventory (with ratings)      │   │
│  │ customer        → Customer profiles                     │   │
│  │ cart_item       → Shopping cart items                   │   │
│  │ orders          → Customer orders                       │   │
│  │ order_item      → Line items in orders                  │   │
│  │ payment         → Payment transactions                  │   │
│  │ rating_review   → Product reviews & ratings             │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

---

## Database Entity Relationship Diagram

```
┌─────────────────┐
│     users       │
│─────────────────│
│ id (PK)        │
│ username       │
│ password       │
│ role           │
└──────┬──────────┘
       │
       │ 1:1
       │
       ▼
┌──────────────────────┐
│     customer         │
│──────────────────────│
│ id (PK)             │
│ user_id (FK)        │
│ first_name          │
│ last_name           │
│ email               │
│ phone               │
│ address             │
│ city, state, country│
└──────┬───────────────┘
       │ 1:N
       │
       ├─────────────────────┬────────────────────┐
       │                     │                    │
       ▼                     ▼                    ▼
   ┌────────────┐      ┌──────────────┐   ┌──────────────┐
   │ cart_item  │      │    orders    │   │rating_review │
   ├────────────┤      ├──────────────┤   ├──────────────┤
   │ id (PK)    │      │ id (PK)      │   │ id (PK)      │
   │customer_id │      │ username(FK) │   │product_id(FK)│
   │product_id  │      │ status       │   │customer_id   │
   │ quantity   │      │ total_amount │   │ rating       │
   └──────┬─────┘      └──────┬───────┘   │ title        │
          │                   │ 1:N       │ review_text  │
          │                   │           └──────────────┘
          │                   │
          │                   ▼
          │            ┌────────────────┐
          │            │  order_item    │
          │            ├────────────────┤
          │            │ id (PK)        │
          │            │ order_id (FK)  │
          │            │ product_id(FK) │
          │            │ quantity       │
          │            │ unit_price     │
          │            │ subtotal       │
          │            └────────┬───────┘
          │                     │
          └──────────┬──────────┘
                     │ Many products
                     │
                     ▼
┌──────────────────────────────┐
│       category               │
├──────────────────────────────┤
│ id (PK)                      │
│ name                         │
│ description                  │
└──────────┬───────────────────┘
           │ 1:N
           │
           ▼
┌──────────────────────────────┐
│      product                 │
├──────────────────────────────┤
│ id (PK)                      │
│ name                         │
│ price                        │
│ stock                        │
│ sold_count                   │
│ average_rating               │
│ category_id (FK)             │
│ created_at, updated_at       │
└──────────┬───────────────────┘
           │
           │ Refers to OrderItem
           │ Refers to CartItem
           │ Refers to RatingReview
           │
           └─ All line items tracked
```

---

## API Request/Response Flow

```
CLIENT REQUEST
    │
    ├─ Headers:
    │  └─ Authorization: Bearer JWT_TOKEN
    │  └─ Content-Type: application/json
    │
    ├─ URL: /api/{resource}/{action}
    │
    └─ Body: JSON payload
        │
        ▼
    CONTROLLER
        │
        └─ Validates JWT token
        └─ Parses request body
        └─ Calls appropriate service
        │
        ▼
    SERVICE
        │
        ├─ Business logic validation
        ├─ Domain rules enforcement
        ├─ Exception handling
        └─ Calls repository methods
        │
        ▼
    REPOSITORY
        │
        └─ Database query execution
        └─ Transaction management
        │
        ▼
    DATABASE
        │
        └─ CRUD operations
        │
        ▼
    RETURN RESULT
        │
        ├─ Success: 200/201 with data
        │           + Message
        │           + Count (if list)
        │
        └─ Error: 4xx/5xx with details
                  + ErrorCode
                  + Message
                  + FieldErrors
                  + Timestamp
                  + Path
```

---

## Sample Request/Response

### Request: Create Product
```http
POST /api/products HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "name": "Dell XPS 13",
  "description": "Ultra-portable laptop",
  "price": 1299.99,
  "stock": 50,
  "category": {
    "id": 1
  },
  "active": true
}
```

### Response: Success (201 Created)
```json
{
  "message": "Product created successfully",
  "data": {
    "id": 1,
    "name": "Dell XPS 13",
    "description": "Ultra-portable laptop",
    "price": 1299.99,
    "stock": 50,
    "soldCount": 0,
    "averageRating": 0.0,
    "active": true,
    "createdAt": "2026-03-05T10:30:00",
    "updatedAt": "2026-03-05T10:30:00",
    "category": {
      "id": 1,
      "name": "Electronics"
    }
  }
}
```

### Response: Error (400 Bad Request)
```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Request validation failed - please check the field errors",
  "timestamp": "2026-03-05T10:33:00",
  "path": "/api/products",
  "fieldErrors": {
    "price": "Product price must be greater than 0",
    "stock": "Product stock cannot be negative"
  }
}
```

---

## Feature Flow Examples

### ✅ Product Addition Workflow
```
1. Admin creates Category
   POST /api/categories
   
2. Admin creates Product
   POST /api/products
   
3. System validates:
   - Price > 0
   - Stock >= 0
   - Category exists
   
4. Product saved to database
5. Available for customers to browse
```

### ✅ Shopping Workflow
```
1. Customer logs in
   POST /api/auth/login → Get JWT token
   
2. Browse products
   GET /api/products
   
3. Read reviews
   GET /api/reviews/product/{id}
   
4. Add to cart
   POST /api/cart/add
   
5. Update quantity
   PUT /api/cart/update/{itemId}
   
6. View total
   GET /api/cart
   
7. Checkout
   POST /api/orders/create
   
8. Stock decreases automatically
```

### ✅ Order Processing Workflow
```
1. Order created from cart
   POST /api/orders/create
   
2. System:
   - Creates Order record
   - Creates OrderItems
   - Decreases Product stock
   - Clears cart
   
3. Order status: PENDING
   
4. Admin updates status
   PATCH /api/orders/{id}/status?status=SHIPPED
   
5. Customer can cancel (if PENDING)
   POST /api/orders/{id}/cancel
   
6. System:
   - Updates order status
   - Restores product stock
```

### ✅ Review & Rating Workflow
```
1. Customer creates review
   POST /api/reviews
   
2. System validates:
   - Rating 1-5 stars
   - One review per customer per product
   
3. Review saved
   
4. System recalculates product rating
   Average = SUM(ratings) / COUNT(reviews)
   
5. Product average_rating updated
   
6. Other customers can:
   - View all reviews
   - Sort by rating
   - See helpful count
```

---

## Error Status Codes

```
200 OK              - Successful GET, PUT
201 Created         - Successful POST (resource created)
204 No Content      - Successful DELETE

400 Bad Request     - Validation error, missing fields
401 Unauthorized    - Missing/invalid JWT token
403 Forbidden       - Insufficient permissions
404 Not Found       - Resource doesn't exist
409 Conflict        - Duplicate resource
500 Internal Server - Server error
```

---

## Security Layers

```
┌─────────────────────────────────────┐
│   1. JWT Authentication             │
│   - Token validation                │
│   - Expiration checking             │
│   - User identification             │
└─────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────┐
│   2. Role-Based Authorization       │
│   - ROLE_USER                       │
│   - ROLE_AGENT                      │
│   - ROLE_ADMIN                      │
└─────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────┐
│   3. Input Validation               │
│   - Field format checking           │
│   - Business rule enforcement       │
│   - SQL injection prevention        │
└─────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────┐
│   4. Error Handling                 │
│   - Secure error messages           │
│   - Detailed field errors           │
│   - Request tracking                │
└─────────────────────────────────────┘
```

---

## Performance Considerations

### Indexes Created
- `product(category_id)` - Category filtering
- `product(active)` - Filter active products
- `product(price)` - Price-based searches
- `product(stock)` - Inventory queries
- `orders(username)` - User orders lookup
- `orders(status)` - Status-based filtering
- `orders(created_at)` - Time-based queries
- `rating_review(product_id)` - Product reviews
- `rating_review(rating)` - Rating-based queries
- `rating_review(created_at)` - Recent reviews

### Query Optimization
- Foreign keys prevent orphaned records
- Unique constraints prevent duplicates
- Cascade delete for data integrity
- Transaction management for consistency

---

## Deployment Ready
✅ JWT Authentication
✅ Error Handling
✅ Input Validation
✅ Database Integrity
✅ Performance Indexes
✅ RESTful API
✅ CORS Enabled