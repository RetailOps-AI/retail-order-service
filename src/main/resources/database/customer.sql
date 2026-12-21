CREATE TABLE customers (
    customer_id VARCHAR(40) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,

    CONSTRAINT chk_customer_name
        CHECK (TRIM(name) <> ''),

    CONSTRAINT chk_customer_email
        CHECK (email = LOWER(TRIM(email)) AND email <> '')
);
