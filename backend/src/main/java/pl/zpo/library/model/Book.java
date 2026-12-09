package pl.zpo.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import pl.zpo.library.exception.InvalidValueException;

import java.time.Period;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Ksiazka. Wypozyczana na 30 dni. Tworzona przez {@link Builder}. */
@Entity
@Table(name = "books")
@DiscriminatorValue("BOOK")
@PrimaryKeyJoinColumn(name = "item_id")
public class Book extends LibraryItem {

    private static final Period LOAN_PERIOD = Period.ofDays(30);

    @Column(nullable = false, unique = true, length = 13)
    private Isbn isbn;

    @Column(length = 150)
    private String publisher;

    @Column(name = "page_count")
    private Integer pageCount;

    @ManyToMany
    @OrderBy("lastName ASC, firstName ASC")
    @JoinTable(name = "book_authors",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id"))
    private Set<Author> authors = new LinkedHashSet<>();

    protected Book() {
        // wymagane przez JPA
    }

    private Book(Builder b) {
        super(b.title, b.publicationYear, b.category, b.description);
        updateDetails(b.isbn, b.publisher, b.pageCount, b.authors);
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public ItemType getType() {
        return ItemType.BOOK;
    }

    @Override
    public Period getLoanPeriod() {
        return LOAN_PERIOD;
    }

    public void updateDetails(Isbn isbn, String publisher, Integer pageCount, Collection<Author> authors) {
        if (pageCount != null && pageCount <= 0) {
            throw new InvalidValueException("INVALID_PAGE_COUNT", "Liczba stron musi być dodatnia.");
        }
        this.isbn = Objects.requireNonNull(isbn, "isbn");
        this.publisher = publisher;
        this.pageCount = pageCount;
        this.authors.clear();
        this.authors.addAll(authors);
    }

    public Isbn getIsbn() {
        return isbn;
    }

    public String getPublisher() {
        return publisher;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    /** Widok tylko do odczytu: autorow zmienia sie przez {@link #updateDetails}. */
    public List<Author> getAuthors() {
        return List.copyOf(authors);
    }

    /** Wzorzec Builder: czytelne tworzenie ksiazki z wieloma polami opcjonalnymi. */
    public static final class Builder {
        private String title;
        private Integer publicationYear;
        private Category category;
        private String description;
        private Isbn isbn;
        private String publisher;
        private Integer pageCount;
        private final Set<Author> authors = new LinkedHashSet<>();

        private Builder() {
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder publicationYear(Integer publicationYear) {
            this.publicationYear = publicationYear;
            return this;
        }

        public Builder category(Category category) {
            this.category = category;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder isbn(Isbn isbn) {
            this.isbn = isbn;
            return this;
        }

        public Builder publisher(String publisher) {
            this.publisher = publisher;
            return this;
        }

        public Builder pageCount(Integer pageCount) {
            this.pageCount = pageCount;
            return this;
        }

        public Builder authors(Collection<Author> authors) {
            this.authors.addAll(authors);
            return this;
        }

        public Book build() {
            return new Book(this);
        }
    }
}
