-- =============================================
-- Fix admin user password hash
-- The original V9 hash did not match 'Admin123!'
-- This updates it with the correct BCrypt hash
-- Email: admin@ecommerce.com
-- Password: Admin123!
-- =============================================

UPDATE users
SET password_hash = '$2a$10$V3k8aeJeJJ8JvGa5J/7SaOL/BaNtKB/QcA/jIrp799tktn2e4JTM6',
    updated_at = NOW()
WHERE email = 'admin@ecommerce.com';
