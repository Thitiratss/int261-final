INSERT INTO brands (id, name, country_of_origin) VALUES
 (1, 'Apple',   'USA'),
 (2, 'Samsung', 'South Korea'),
 (3, 'Sony',    'Japan'),
 (4, 'Google',  'USA'),
 (5, 'Xiaomi',  'China');

INSERT INTO products (id, sku, name, category, price, status, stock_quantity, release_date, brand_id) VALUES
 (1,  'APL-IP16P',  'iPhone 16 Pro',      'FLAGSHIP',  41900.00, 'AVAILABLE',     25,  '2024-09-20', 1),
 (2,  'APL-IP16',   'iPhone 16',          'FLAGSHIP',  32900.00, 'AVAILABLE',     40,  '2024-09-20', 1),
 (3,  'APL-IPSE',   'iPhone SE',          'BUDGET',    16900.00, 'DISCONTINUED',   0,  '2022-03-18', 1),
 (4,  'SAM-S25U',   'Galaxy S25 Ultra',   'FLAGSHIP',  46900.00, 'AVAILABLE',     12,  '2025-02-07', 2),
 (5,  'SAM-A56',    'Galaxy A56',         'MID_RANGE', 14990.00, 'AVAILABLE',     60,  '2025-03-15', 2),
 (6,  'SAM-ZF7',    'Galaxy Z Fold7',     'FOLDABLE',  64900.00, 'AVAILABLE',      5,  '2025-07-25', 2),
 (7,  'SAM-ZFL7',   'Galaxy Z Flip7',     'FOLDABLE',  41900.00, 'OUT_OF_STOCK',   0,  '2025-07-25', 2),
 (8,  'SON-X1VII',  'Xperia 1 VII',       'FLAGSHIP',  45990.00, 'AVAILABLE',      8,  '2025-06-01', 3),
 (9,  'SON-X10VI',  'Xperia 10 VI',       'MID_RANGE', 13990.00, 'OUT_OF_STOCK',   0,  '2024-06-15', 3),
 (10, 'GOO-P10P',   'Pixel 10 Pro',       'FLAGSHIP',  39990.00, 'AVAILABLE',     18,  '2025-08-28', 4),
 (11, 'GOO-P10PF',  'Pixel 10 Pro Fold',  'FOLDABLE',  59990.00, 'AVAILABLE',      3,  '2025-10-09', 4),
 (12, 'GOO-P9A',    'Pixel 9a',           'MID_RANGE', 15990.00, 'AVAILABLE',     30,  '2025-04-10', 4),
 (13, 'XIA-15U',    'Xiaomi 15 Ultra',    'FLAGSHIP',  39990.00, 'AVAILABLE',     10,  '2025-03-02', 5),
 (14, 'XIA-RN14',   'Redmi Note 14',      'BUDGET',     7990.00, 'AVAILABLE',    100,  '2025-01-15', 5),
 (15, 'XIA-R14C',   'Redmi 14C',          'BUDGET',     3990.00, 'OUT_OF_STOCK',   0,  '2024-09-01', 5);
