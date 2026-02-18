-- =============================================
-- Seed admin user
-- Email: admin@ecommerce.com
-- Password: Admin123!
-- =============================================

INSERT INTO users (id, email, password_hash, first_name, last_name, role, active)
VALUES (
    gen_random_uuid(),
    'admin@ecommerce.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'Admin',
    'System',
    'ADMIN',
    TRUE
);
