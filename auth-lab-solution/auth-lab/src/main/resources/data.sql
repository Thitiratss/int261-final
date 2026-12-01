-- users are created by DataInitializer (passwords must be hashed by the app)

INSERT INTO products (code, name, price) VALUES
 ('S10_1949', '1952 Alpine Renault 1300', 98.58),
 ('S10_4757', '1972 Alfa Romeo GTA',      85.68),
 ('S12_1099', '1968 Ford Mustang',        95.34);

-- sales_rep = username of the employee who takes care of this customer (DATA SCOPE)
INSERT INTO customers (customer_number, name, credit_limit, sales_rep) VALUES
 (9001, 'Atelier graphique',   21000.00, 'sales-a'),
 (9002, 'Signal Gift Stores',  71800.00, 'sales-a'),
 (9003, 'Australian Collectors', 117300.00, 'sales-b');

INSERT INTO orders (order_number, status, customer_number) VALUES
 (5001, 'In Process', 9001),
 (5002, 'In Process', 9003),
 (5003, 'Shipped',    9002),
 (5004, 'In Process', 9001);
