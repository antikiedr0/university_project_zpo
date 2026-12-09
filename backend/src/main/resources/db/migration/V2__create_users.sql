CREATE TABLE users (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    role           VARCHAR(20)  NOT NULL
                   CHECK (role IN ('READER', 'LIBRARIAN', 'ADMIN')),
    email          VARCHAR(255) NOT NULL UNIQUE,
    password_hash  VARCHAR(100) NOT NULL,
    first_name     VARCHAR(100) NOT NULL,
    last_name      VARCHAR(100) NOT NULL,
    card_number    VARCHAR(20)  UNIQUE,
    employee_id    VARCHAR(20)  UNIQUE,
    blocked        BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    version        BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT chk_users_reader_card
        CHECK (role <> 'READER' OR card_number IS NOT NULL)
);
