package pl.zpo.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import pl.zpo.library.exception.InvalidValueException;

import java.time.Instant;
import java.time.Period;
import java.util.Objects;

/**
 * Pozycja katalogu (tytul). Klasa abstrakcyjna: istnieja tylko konkretne podtypy
 * {@link Book} i {@link Magazine}.
 *
 * <p>Mapowanie JPA: strategia JOINED. Wspolne pola sa w tabeli library_items,
 * a pola podklas w tabelach books i magazines.
 */
@Entity
@Table(name = "library_items")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "item_type", discriminatorType = DiscriminatorType.STRING)
public abstract class LibraryItem {

    private static final int MIN_YEAR = 1450;
    private static final int MAX_YEAR = 2100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "publication_year")
    private Integer publicationYear;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected LibraryItem() {
        // wymagane przez JPA
    }

    protected LibraryItem(String title, Integer publicationYear, Category category, String description) {
        updateBasicInfo(title, publicationYear, category, description);
        this.createdAt = Instant.now();
    }

    /** Typ pozycji; kazda podklasa zwraca swoj. */
    public abstract ItemType getType();

    /** Na ile mozna wypozyczyc te pozycje (BR-02). Metoda polimorficzna. */
    public abstract Period getLoanPeriod();

    /** Zmienia dane wspolne dla wszystkich typow pozycji, pilnujac ich poprawnosci. */
    public final void updateBasicInfo(String title, Integer publicationYear, Category category, String description) {
        if (title == null || title.isBlank()) {
            throw new InvalidValueException("INVALID_TITLE", "Tytuł jest wymagany.");
        }
        if (publicationYear != null && (publicationYear < MIN_YEAR || publicationYear > MAX_YEAR)) {
            throw new InvalidValueException("INVALID_PUBLICATION_YEAR",
                    "Rok wydania musi być z zakresu " + MIN_YEAR + "-" + MAX_YEAR + ".");
        }
        this.title = title.strip();
        this.publicationYear = publicationYear;
        this.category = Objects.requireNonNull(category, "category");
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public Category getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
