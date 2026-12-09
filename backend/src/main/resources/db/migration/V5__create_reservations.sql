CREATE TABLE reservations (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reader_id   BIGINT NOT NULL REFERENCES users (id),
    item_id     BIGINT NOT NULL REFERENCES library_items (id),
    copy_id     BIGINT REFERENCES copies (id),
    loan_id     BIGINT UNIQUE REFERENCES loans (id),
    status      VARCHAR(20) NOT NULL
                CHECK (status IN ('WAITING', 'READY_FOR_PICKUP',
                                  'FULFILLED', 'CANCELLED', 'EXPIRED')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    ready_at    TIMESTAMPTZ,
    expires_at  TIMESTAMPTZ,
    closed_at   TIMESTAMPTZ,
    CONSTRAINT chk_res_ready CHECK (status <> 'READY_FOR_PICKUP'
        OR (copy_id IS NOT NULL AND expires_at IS NOT NULL)),
    CONSTRAINT chk_res_fulfilled CHECK (status <> 'FULFILLED'
        OR loan_id IS NOT NULL)
);
