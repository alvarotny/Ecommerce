-- =============================================
-- Seed initial categories: 5 root + subcategories
-- =============================================

-- Root categories
INSERT INTO categories (id, parent_id, name, slug, description, display_order, active)
VALUES
    ('a0000000-0000-0000-0000-000000000001', NULL, 'Electronics', 'electronics', 'Electronic devices, gadgets, and accessories', 1, TRUE),
    ('a0000000-0000-0000-0000-000000000002', NULL, 'Clothing', 'clothing', 'Apparel, fashion, and wearable items', 2, TRUE),
    ('a0000000-0000-0000-0000-000000000003', NULL, 'Home & Garden', 'home-garden', 'Furniture, decor, and garden supplies', 3, TRUE),
    ('a0000000-0000-0000-0000-000000000004', NULL, 'Sports', 'sports', 'Sports equipment, gear, and activewear', 4, TRUE),
    ('a0000000-0000-0000-0000-000000000005', NULL, 'Books', 'books', 'Physical and digital books across all genres', 5, TRUE);

-- Electronics subcategories
INSERT INTO categories (id, parent_id, name, slug, description, display_order, active)
VALUES
    ('b0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Smartphones', 'electronics-smartphones', 'Mobile phones and accessories', 1, TRUE),
    ('b0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000001', 'Laptops', 'electronics-laptops', 'Portable computers and notebooks', 2, TRUE),
    ('b0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-000000000001', 'Audio', 'electronics-audio', 'Headphones, speakers, and audio equipment', 3, TRUE);

-- Clothing subcategories
INSERT INTO categories (id, parent_id, name, slug, description, display_order, active)
VALUES
    ('b0000000-0000-0000-0000-000000000004', 'a0000000-0000-0000-0000-000000000002', 'Men', 'clothing-men', 'Men''s clothing and fashion', 1, TRUE),
    ('b0000000-0000-0000-0000-000000000005', 'a0000000-0000-0000-0000-000000000002', 'Women', 'clothing-women', 'Women''s clothing and fashion', 2, TRUE),
    ('b0000000-0000-0000-0000-000000000006', 'a0000000-0000-0000-0000-000000000002', 'Kids', 'clothing-kids', 'Children''s clothing and fashion', 3, TRUE);

-- Home & Garden subcategories
INSERT INTO categories (id, parent_id, name, slug, description, display_order, active)
VALUES
    ('b0000000-0000-0000-0000-000000000007', 'a0000000-0000-0000-0000-000000000003', 'Furniture', 'home-garden-furniture', 'Indoor and outdoor furniture', 1, TRUE),
    ('b0000000-0000-0000-0000-000000000008', 'a0000000-0000-0000-0000-000000000003', 'Kitchen', 'home-garden-kitchen', 'Kitchen appliances and utensils', 2, TRUE);

-- Sports subcategories
INSERT INTO categories (id, parent_id, name, slug, description, display_order, active)
VALUES
    ('b0000000-0000-0000-0000-000000000009', 'a0000000-0000-0000-0000-000000000004', 'Fitness', 'sports-fitness', 'Gym equipment and fitness accessories', 1, TRUE),
    ('b0000000-0000-0000-0000-000000000010', 'a0000000-0000-0000-0000-000000000004', 'Outdoor', 'sports-outdoor', 'Camping, hiking, and outdoor gear', 2, TRUE),
    ('b0000000-0000-0000-0000-000000000011', 'a0000000-0000-0000-0000-000000000004', 'Team Sports', 'sports-team-sports', 'Equipment for soccer, basketball, and more', 3, TRUE);

-- Books subcategories
INSERT INTO categories (id, parent_id, name, slug, description, display_order, active)
VALUES
    ('b0000000-0000-0000-0000-000000000012', 'a0000000-0000-0000-0000-000000000005', 'Fiction', 'books-fiction', 'Novels, short stories, and literary fiction', 1, TRUE),
    ('b0000000-0000-0000-0000-000000000013', 'a0000000-0000-0000-0000-000000000005', 'Non-Fiction', 'books-non-fiction', 'Biographies, history, science, and more', 2, TRUE);
