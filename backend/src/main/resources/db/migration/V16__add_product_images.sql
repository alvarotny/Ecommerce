-- =============================================
-- V16: Add product images gallery column
-- =============================================

ALTER TABLE products
    ADD COLUMN images TEXT;  -- JSON array of image URLs, e.g. ["url1","url2"]
