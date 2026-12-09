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
