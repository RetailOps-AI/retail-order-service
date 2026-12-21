-- insert customers into the customers table
INSERT INTO customers (customer_id, name, email)
VALUES
    ('CUST-101', 'John Smith', 'john@gmail.com'),
    ('CUST-102', 'David Wilson', 'david@gmail.com'),
    ('CUST-103', 'Sarah Brown', 'sarah@gmail.com');

-- insert products into the products table
INSERT INTO products (product_id, name, description, price)
VALUES
    ('PROD-101', 'Laptop', 'Dell 15-inch laptop', 899.99),
    ('PROD-102', 'Wireless Mouse', 'Bluetooth wireless mouse', 29.99),
    ('PROD-103', 'Keyboard', 'Mechanical keyboard', 79.99),
    ('PROD-104', 'USB Cable', NULL, 9.99);

INSERT INTO products (product_id, name, description,price)
VALUES
('PROD-102', 'Smart Watch', 'Digital fitness smartwatch with heart rate monitoring',89.99),
('PROD-103', 'Bluetooth Speaker', 'Portable wireless Bluetooth speaker',49.99),
('PROD-104', 'Laptop Backpack', 'Water-resistant laptop backpack',39.99),
('PROD-105', 'Wireless Mouse', 'Ergonomic wireless mouse', 24.99),
('PROD-106', 'Mechanical Keyboard', 'Mechanical keyboard with backlit keys', 79.99),
('PROD-107', 'USB-C Hub', 'Multiport USB-C adapter', 29.99)
ON CONFLICT (product_id) DO NOTHING;

-- insert orders for the customers
INSERT INTO orders
    (order_id, customer_id, status, total_amount)
VALUES
    ('ORD-101', 'CUST-101', 'PENDING', 899.99),
    ('ORD-102', 'CUST-102', 'CONFIRMED', 109.98),
    ('ORD-103', 'CUST-103', 'SHIPPED', 79.99);

-- insert order items for the orders
INSERT INTO order_items
    (order_item_id, order_id, product_id, quantity, unit_price)
VALUES
    ('ITEM-101', 'ORD-101', 'PROD-101', 1, 899.99),
    ('ITEM-102', 'ORD-102', 'PROD-102', 1, 29.99),
    ('ITEM-103', 'ORD-102', 'PROD-103', 1, 79.99),
    ('ITEM-104', 'ORD-103', 'PROD-103', 1, 79.99);