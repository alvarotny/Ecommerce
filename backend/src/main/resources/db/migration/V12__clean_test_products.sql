-- =============================================
-- V12: Clean test products and categories
-- Preserves users table (admin account)
-- =============================================

-- Delete cart items first (FK to products)
DELETE FROM cart_items;

-- Delete carts
DELETE FROM carts;

-- Delete order items (FK to orders)
DELETE FROM order_items;

-- Delete payments (FK to orders)
DELETE FROM payments;

-- Delete orders
DELETE FROM orders;

-- Delete products (FK to categories)
DELETE FROM products;

-- Delete categories
DELETE FROM categories;
