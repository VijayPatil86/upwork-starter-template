CREATE TABLE orders (
    id             UUID           PRIMARY KEY,
    customer_name  VARCHAR(100)   NOT NULL,
    status         VARCHAR(20)    NOT NULL,
    total          NUMERIC(12, 2) NOT NULL CHECK (total > 0),
    created_at     TIMESTAMPTZ    NOT NULL,
    updated_at     TIMESTAMPTZ    NOT NULL
);

CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_orders_created_at ON orders (created_at DESC);
