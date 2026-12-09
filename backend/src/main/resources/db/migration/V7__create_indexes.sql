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
