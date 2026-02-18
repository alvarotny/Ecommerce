-- =============================================
-- V18: Real store categories (Peru / MercadoLibre)
--
-- Runs after V12 which already wiped all
-- DummyJSON categories, so no DELETE needed.
-- =============================================

INSERT INTO categories (id, parent_id, name, slug, description, display_order, active)
VALUES
    ('c0000000-0000-0000-0000-000000000001', NULL,
     'Tecnología',   'tecnologia',   'Celulares, laptops, accesorios y más',        1, TRUE),

    ('c0000000-0000-0000-0000-000000000002', NULL,
     'Hogar',        'hogar',        'Muebles, decoración y artículos para el hogar', 2, TRUE),

    ('c0000000-0000-0000-0000-000000000003', NULL,
     'Belleza',      'belleza',      'Cuidado personal, cosméticos y fragancias',   3, TRUE),

    ('c0000000-0000-0000-0000-000000000004', NULL,
     'Moda',         'moda',         'Ropa, calzado y accesorios',                  4, TRUE),

    ('c0000000-0000-0000-0000-000000000005', NULL,
     'Herramientas', 'herramientas', 'Ferretería, construcción y jardín',           5, TRUE);
