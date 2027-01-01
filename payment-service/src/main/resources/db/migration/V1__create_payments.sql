CREATE TABLE payments (
                          id         UUID PRIMARY KEY,
                          order_id   UUID          NOT NULL UNIQUE,
                          amount     NUMERIC(12,2) NOT NULL,
                          status     VARCHAR(20)   NOT NULL,
                          created_at TIMESTAMPTZ   NOT NULL DEFAULT now()
);