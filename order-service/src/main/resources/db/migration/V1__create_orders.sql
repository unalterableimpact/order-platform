CREATE TABLE orders (
    id          UUID PRIMARY KEY,
    customer_id VARCHAR(100)  NOT NULL,
    status      VARCHAR(20)   NOT NULL,
    total       NUMERIC(12,2) NOT NULL,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE order_items (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id   UUID          NOT NULL REFERENCES orders(id),
    product_id BIGINT        NOT NULL,
    qty        INT           NOT NULL CHECK (qty > 0),
    price      NUMERIC(12,2) NOT NULL
);