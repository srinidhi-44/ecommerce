
-- Insert Categories
INSERT INTO category (name, description, created_at) VALUES
('Electronics', 'Electronic devices and accessories', NOW()),
('Books', 'Printed and electronic books', NOW()),
('Clothing', 'Apparel and fashion accessories', NOW());

-- Insert Products
INSERT INTO product (name, description, price, stock, category_id, created_at, updated_at, active) VALUES
('Laptop', 'High-performance laptop for professionals', 1200.00, 50, 1, NOW(), NOW(), true),
('Smartphone', 'Latest generation smartphone with advanced features', 800.00, 100, 1, NOW(), NOW(), true),
('Novel', 'Bestselling science fiction novel', 15.00, 200, 2, NOW(), NOW(), true),
('T-Shirt', 'Comfortable cotton t-shirt', 25.00, 300, 3, NOW(), NOW(), true);

-- Insert Users
INSERT INTO users (username, password, role, email, created_at, updated_at) VALUES
('admin', '$2a$10$tZ92gM.XJ6h1.7fQJ09sOOQO.K8IuX.wWzLzVfB3uMw8/zIHTq55O', 'ROLE_ADMIN', 'admin@example.com', NOW(), NOW()),
('testuser', '$2a$10$tZ92gM.XJ6h1.7fQJ09sOOQO.K8IuX.wWzLzVfB3uMw8/zIHTq55O', 'ROLE_USER', 'testuser@example.com', NOW(), NOW()),
('john_doe', '$2a$10$3g4.8.a.C.a2k.d/6l.GRe4B5.d/E.f/7.h.i.j/k.l/m.n/o.p.q', 'ROLE_USER', 'john.doe@example.com', NOW(), NOW()),
('jane_smith', '$2a$10$4g5.9.b.D.b3l.e/7m.HRe5C6.e/F.g/8.i.j.k/l.m/n.o.p.q', 'ROLE_USER', 'jane.smith@example.com', NOW(), NOW());

-- Insert Customers
INSERT INTO customer (user_id, first_name, last_name, email, phone, active, created_at, updated_at) VALUES
(1, 'John', 'Doe', 'john.doe@example.com', '123-456-7890', true, NOW(), NOW()),
(2, 'Test', 'User', 'testuser@example.com', '555-123-4567', true, NOW(), NOW()),
(3, 'Jane', 'Smith', 'jane.smith@example.com', '098-765-4321', true, NOW(), NOW());
