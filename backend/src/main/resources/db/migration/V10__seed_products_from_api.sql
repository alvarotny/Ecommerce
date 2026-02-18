-- =============================================
-- Seed 20 products from external API data (apiejemplo.txt)
-- Maps to existing categories from V8
-- Uses picsum.photos/seed/{slug} for consistent images
-- =============================================

-- NOTE: image_url column already exists in V3__create_products_table.sql

INSERT INTO products (id, category_id, name, slug, description, price, stock_quantity, image_url, status)
VALUES
    -- ===== FURNITURE (b0000000-0000-0000-0000-000000000007) =====
    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000007',
     'Incredible Bronze Chair', 'incredible-bronze-chair',
     'Perferendis autem rerum eligendi. Comfortable and stylish seating for your living room.',
     216.00, 25, 'https://picsum.photos/seed/incredible-bronze-chair/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000007',
     'Synergistic Cotton Chair', 'synergistic-cotton-chair',
     'Vel autem sed voluptas et necessitatibus. Premium cotton upholstered chair with ergonomic design.',
     687.00, 12, 'https://picsum.photos/seed/synergistic-cotton-chair/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000007',
     'Rustic Wooden Lamp', 'rustic-wooden-lamp',
     'Libero omnis velit mollitia. Hand-crafted wooden lamp with warm ambient lighting.',
     44.99, 40, 'https://picsum.photos/seed/rustic-wooden-lamp/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000007',
     'Durable Plastic Lamp', 'durable-plastic-lamp',
     'Odit autem et quia iure at molestias. Modern minimalist desk lamp with adjustable brightness.',
     262.00, 18, 'https://picsum.photos/seed/durable-plastic-lamp/640/640', 'ACTIVE'),

    -- ===== CLOTHING MEN (b0000000-0000-0000-0000-000000000004) =====
    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000004',
     'Awesome Leather Shoes', 'awesome-leather-shoes',
     'Nemo voluptatibus numquam quod nesciunt explicabo. Premium handcrafted leather shoes for everyday wear.',
     89.99, 50, 'https://picsum.photos/seed/awesome-leather-shoes/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000004',
     'Gorgeous Concrete Wallet', 'gorgeous-concrete-wallet',
     'Veritatis repudiandae rerum suscipit. Slim bifold wallet with RFID protection.',
     54.99, 60, 'https://picsum.photos/seed/gorgeous-concrete-wallet/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000004',
     'Heavy Duty Leather Hat', 'heavy-duty-leather-hat',
     'Mollitia quod expedita repudiandae dicta praesentium voluptate in. Classic leather hat for all seasons.',
     45.99, 35, 'https://picsum.photos/seed/heavy-duty-leather-hat/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000004',
     'Intelligent Bronze Wallet', 'intelligent-bronze-wallet',
     'Possimus ullam enim alias et veniam eaque iure. Minimalist card holder with bronze detailing.',
     49.99, 45, 'https://picsum.photos/seed/intelligent-bronze-wallet/640/640', 'ACTIVE'),

    -- ===== CLOTHING WOMEN (b0000000-0000-0000-0000-000000000005) =====
    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000005',
     'Awesome Copper Coat', 'awesome-copper-coat',
     'Vitae voluptatem laborum. Elegant winter coat with copper-tone buttons and satin lining.',
     291.00, 15, 'https://picsum.photos/seed/awesome-copper-coat/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000005',
     'Gorgeous Wool Bag', 'gorgeous-wool-bag',
     'Consequatur ut ut ut eos unde eaque. Handwoven wool tote bag with leather handles.',
     143.00, 28, 'https://picsum.photos/seed/gorgeous-wool-bag/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000005',
     'Durable Wool Coat', 'durable-wool-coat',
     'Eum accusamus enim. Premium merino wool coat with double-breasted closure.',
     199.99, 10, 'https://picsum.photos/seed/durable-wool-coat/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000005',
     'Sleek Linen Shirt', 'sleek-linen-shirt',
     'Possimus rerum quo perspiciatis ipsam dolorem id et. Breathable linen blouse perfect for summer.',
     84.99, 32, 'https://picsum.photos/seed/sleek-linen-shirt/640/640', 'ACTIVE'),

    -- ===== CLOTHING KIDS (b0000000-0000-0000-0000-000000000006) =====
    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000006',
     'Small Wool Gloves', 'small-wool-gloves',
     'Est ut porro occaecati velit. Soft and warm knitted wool gloves for kids.',
     24.99, 70, 'https://picsum.photos/seed/small-wool-gloves/640/640', 'ACTIVE'),

    -- ===== SPORTS FITNESS (b0000000-0000-0000-0000-000000000009) =====
    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000009',
     'Synergistic Iron Gloves', 'synergistic-iron-gloves',
     'Est nesciunt rerum hic consequatur est reiciendis. Heavy-duty training gloves with wrist support.',
     72.99, 40, 'https://picsum.photos/seed/synergistic-iron-gloves/640/640', 'ACTIVE'),

    -- ===== SPORTS OUTDOOR (b0000000-0000-0000-0000-000000000010) =====
    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000010',
     'Synergistic Aluminum Shoes', 'synergistic-aluminum-shoes',
     'Magni maxime aut facilis aliquam quis voluptas. Lightweight trail running shoes with aluminum alloy sole.',
     129.99, 22, 'https://picsum.photos/seed/synergistic-aluminum-shoes/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000010',
     'Aerodynamic Granite Shoes', 'aerodynamic-granite-shoes',
     'Unde quia ratione optio repellat est. All-terrain hiking shoes with granite-grip outsole.',
     159.99, 18, 'https://picsum.photos/seed/aerodynamic-granite-shoes/640/640', 'ACTIVE'),

    -- ===== KITCHEN (b0000000-0000-0000-0000-000000000008) =====
    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000008',
     'Aerodynamic Silk Bottle', 'aerodynamic-silk-bottle',
     'At hic id quaerat. Insulated stainless steel water bottle with silk-touch finish.',
     38.99, 55, 'https://picsum.photos/seed/aerodynamic-silk-bottle/640/640', 'ACTIVE'),

    -- ===== ELECTRONICS - SMARTPHONES (b0000000-0000-0000-0000-000000000001) =====
    (gen_random_uuid(), 'b0000000-0000-0000-0000-000000000001',
     'Durable Copper Car', 'durable-copper-car',
     'Aperiam id autem iusto quam. Vero deserunt velit sint dolores. RC car with copper detailing and smartphone control.',
     835.00, 8, 'https://picsum.photos/seed/durable-copper-car/640/640', 'ACTIVE'),

    -- ===== HOME & GARDEN (a0000000-0000-0000-0000-000000000003) =====
    (gen_random_uuid(), 'a0000000-0000-0000-0000-000000000003',
     'Gorgeous Copper Clock', 'gorgeous-copper-clock',
     'Expedita in provident architecto quia sed ut delectus. Vintage copper wall clock with silent movement.',
     103.00, 20, 'https://picsum.photos/seed/gorgeous-copper-clock/640/640', 'ACTIVE'),

    (gen_random_uuid(), 'a0000000-0000-0000-0000-000000000003',
     'Practical Granite Clock', 'practical-granite-clock',
     'Vero amet tenetur quia quam ratione. Desk clock carved from natural granite with quartz movement.',
     76.00, 30, 'https://picsum.photos/seed/practical-granite-clock/640/640', 'ACTIVE');
