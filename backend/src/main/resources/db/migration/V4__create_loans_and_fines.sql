CREATE TABLE loans (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reader_id    BIGINT  NOT NULL REFERENCES users (id),
    copy_id      BIGINT  NOT NULL REFERENCES copies (id),
    issued_by    BIGINT  NOT NULL REFERENCES users (id),
    loan_date    DATE    NOT NULL,
    due_date     DATE    NOT NULL,
    return_date  DATE,
    extended     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_loans_due    CHECK (due_date > loan_date),
    CONSTRAINT chk_loans_return CHECK (return_date IS NULL
                                       OR return_date >= loan_date)
);

CREATE TABLE fines (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    loan_id     BIGINT NOT NULL UNIQUE REFERENCES loans (id),
    amount      NUMERIC(8, 2) NOT NULL CHECK (amount >= 0),
    paid        BOOLEAN NOT NULL DEFAULT FALSE,
    paid_at     TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_fines_paid CHECK (paid = (paid_at IS NOT NULL))
);
