-- Schemat bazy danych: System zarzadzania biblioteka (PostgreSQL 16)
-- Projekt ZPO, university_project_zpo

-- V1: slowniki ---------------------------------------------------------
CREATE TABLE categories (
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE authors (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL
);

-- V2: uzytkownicy (SINGLE_TABLE) --------------------------------------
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

-- V3: katalog (JOINED) i egzemplarze -----------------------------------
CREATE TABLE library_items (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_type         VARCHAR(20)  NOT NULL
                      CHECK (item_type IN ('BOOK', 'MAGAZINE')),
    title             VARCHAR(255) NOT NULL,
    publication_year  SMALLINT CHECK (publication_year BETWEEN 1450 AND 2100),
    category_id       BIGINT NOT NULL REFERENCES categories (id),
    description       TEXT,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE books (
    item_id     BIGINT PRIMARY KEY
                REFERENCES library_items (id) ON DELETE CASCADE,
    isbn        VARCHAR(13) NOT NULL UNIQUE,
    publisher   VARCHAR(150),
    page_count  INT CHECK (page_count > 0)
);

CREATE TABLE magazines (
    item_id       BIGINT PRIMARY KEY
                  REFERENCES library_items (id) ON DELETE CASCADE,
    issn          VARCHAR(9)  NOT NULL,
    issue_number  VARCHAR(20) NOT NULL,
    CONSTRAINT uq_magazines_issue UNIQUE (issn, issue_number)
);

CREATE TABLE book_authors (
    book_id    BIGINT NOT NULL REFERENCES books (item_id) ON DELETE CASCADE,
    author_id  BIGINT NOT NULL REFERENCES authors (id),
    PRIMARY KEY (book_id, author_id)
);

CREATE TABLE copies (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_id           BIGINT NOT NULL REFERENCES library_items (id),
    inventory_number  VARCHAR(30) NOT NULL UNIQUE,
    status            VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
                      CHECK (status IN ('AVAILABLE', 'LOANED',
                                        'RESERVED', 'WITHDRAWN')),
    shelf_location    VARCHAR(30),
    acquired_at       DATE   NOT NULL DEFAULT CURRENT_DATE,
    version           BIGINT NOT NULL DEFAULT 0
);

-- V4: wypozyczenia i kary ---------------------------------------------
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

-- V5: rezerwacje -------------------------------------------------------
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

-- V6: powiadomienia ----------------------------------------------------
CREATE TABLE notifications (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    type        VARCHAR(40)  NOT NULL,
    message     VARCHAR(500) NOT NULL,
    is_read     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- V7: indeksy ----------------------------------------------------------
-- jeden egzemplarz moze miec tylko jedno aktywne wypozyczenie
CREATE UNIQUE INDEX uq_loans_active_copy
    ON loans (copy_id) WHERE return_date IS NULL;
CREATE INDEX idx_loans_reader_active
    ON loans (reader_id) WHERE return_date IS NULL;
CREATE INDEX idx_loans_overdue
    ON loans (due_date) WHERE return_date IS NULL;

-- czytelnik nie moze zarezerwowac tej samej pozycji dwa razy (BR-07)
CREATE UNIQUE INDEX uq_reservations_active
    ON reservations (reader_id, item_id)
    WHERE status IN ('WAITING', 'READY_FOR_PICKUP');
-- egzemplarz odlozony tylko dla jednej osoby
CREATE UNIQUE INDEX uq_reservations_ready_copy
    ON reservations (copy_id) WHERE status = 'READY_FOR_PICKUP';
-- kolejka FIFO dla danej pozycji
CREATE INDEX idx_reservations_queue
    ON reservations (item_id, created_at) WHERE status = 'WAITING';
-- zadanie cykliczne wygaszajace rezerwacje
CREATE INDEX idx_reservations_expiry
    ON reservations (expires_at) WHERE status = 'READY_FOR_PICKUP';

CREATE INDEX idx_copies_item_status ON copies (item_id, status);
CREATE INDEX idx_items_category     ON library_items (category_id);
CREATE INDEX idx_items_title_lower  ON library_items (lower(title));
CREATE INDEX idx_notifications_unread
    ON notifications (user_id) WHERE is_read = FALSE;
