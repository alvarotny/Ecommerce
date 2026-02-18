-- =============================================
-- V14: Add product enrichment columns
--      (brand, sku, weight, dimensions,
--       warranty/shipping/return policy,
--       rating, reviews, barcode)
-- =============================================

ALTER TABLE products
    ADD COLUMN brand                VARCHAR(100),
    ADD COLUMN sku                  VARCHAR(100),
    ADD COLUMN weight               NUMERIC(8,2),
    ADD COLUMN dimensions           TEXT,          -- JSON: {width, height, depth}
    ADD COLUMN warranty_information VARCHAR(255),
    ADD COLUMN shipping_information VARCHAR(255),
    ADD COLUMN return_policy        VARCHAR(255),
    ADD COLUMN rating               NUMERIC(3,2),
    ADD COLUMN reviews              TEXT,          -- JSON array of review objects
    ADD COLUMN barcode              VARCHAR(100);
