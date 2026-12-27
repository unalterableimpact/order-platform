CREATE TABLE products (
    id        BIGINT PRIMARY KEY,
    name      VARCHAR(100)  NOT NULL,
    price     NUMERIC(12,2) NOT NULL,
    available INT           NOT NULL CHECK (available >= 0)
);

INSERT INTO products (id, name, price, available) VALUES
    (1, 'Keyboard', 1500.00, 10),
    (2, 'Mouse',     600.00, 25),
    (3, 'Cable',      99.13,  5);