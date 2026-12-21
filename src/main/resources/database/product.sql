CREATE TABLE products (
    product_id VARCHAR(40) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price NUMERIC(12,2) NOT NULL,

    CONSTRAINT chk_product_name
        CHECK (TRIM(name) <> ''),

    CONSTRAINT chk_product_price
        CHECK (price >= 0)
);