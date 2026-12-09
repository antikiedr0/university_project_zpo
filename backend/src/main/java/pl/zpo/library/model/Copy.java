package pl.zpo.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import pl.zpo.library.exception.InvalidValueException;
import pl.zpo.library.model.state.CopyState;

import java.time.LocalDate;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * Fizyczny egzemplarz pozycji.
 *
 * <p>Stan nie ma publicznego settera: zmienia sie tylko przez operacje domenowe,
 * ktore deleguja decyzje do obiektu {@link CopyState} (wzorzec State).
 * W bazie zapisujemy sama nazwe stanu ({@link CopyStatus}).
 */
@Entity
@Table(name = "copies")
public class Copy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private LibraryItem item;

    @Column(name = "inventory_number", nullable = false, unique = true, length = 30)
    private String inventoryNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CopyStatus status;

    @Column(name = "shelf_location", length = 30)
    private String shelfLocation;

    @Column(name = "acquired_at", nullable = false)
    private LocalDate acquiredAt;

    /** Blokada optymistyczna: chroni przed dwoma rownoczesnymi wypozyczeniami tego samego egzemplarza. */
    @Version
    private Long version;

    protected Copy() {
        // wymagane przez JPA
    }

    public Copy(LibraryItem item, String inventoryNumber, String shelfLocation, LocalDate acquiredAt) {
        if (inventoryNumber == null || inventoryNumber.isBlank()) {
            throw new InvalidValueException("INVALID_INVENTORY_NUMBER", "Numer inwentarzowy jest wymagany.");
        }
        this.item = Objects.requireNonNull(item, "item");
        this.inventoryNumber = inventoryNumber.strip();
        this.shelfLocation = shelfLocation;
        this.acquiredAt = acquiredAt != null ? acquiredAt : LocalDate.now();
        this.status = CopyStatus.AVAILABLE;
    }

    public void lend() {
        transition(CopyState::lend);
    }

    public void returnToShelf() {
        transition(CopyState::returnToShelf);
    }

    public void holdForReservation() {
        transition(CopyState::holdForReservation);
    }

    public void releaseHold() {
        transition(CopyState::releaseHold);
    }

    public void withdraw() {
        transition(CopyState::withdraw);
    }

    public boolean isInCirculation() {
        return status == CopyStatus.LOANED || status == CopyStatus.RESERVED;
    }

    private void transition(UnaryOperator<CopyState> operation) {
        this.status = operation.apply(CopyState.of(status)).status();
    }

    public Long getId() {
        return id;
    }

    public LibraryItem getItem() {
        return item;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public CopyStatus getStatus() {
        return status;
    }

    public String getShelfLocation() {
        return shelfLocation;
    }

    public LocalDate getAcquiredAt() {
        return acquiredAt;
    }
}
