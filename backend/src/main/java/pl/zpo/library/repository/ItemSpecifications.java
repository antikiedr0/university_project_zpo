package pl.zpo.library.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import pl.zpo.library.model.Author;
import pl.zpo.library.model.Book;
import pl.zpo.library.model.Copy;
import pl.zpo.library.model.CopyStatus;
import pl.zpo.library.model.ItemType;
import pl.zpo.library.model.LibraryItem;
import pl.zpo.library.model.Magazine;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Wzorzec Specification: kazdy filtr katalogu to osobny, maly warunek,
 * a wyszukiwanie sklada je w jedno zapytanie.
 */
public final class ItemSpecifications {

    private ItemSpecifications() {
    }

    /** Sklada filtry; pominiete (null) kryteria nie zawezaja wyniku. */
    public static Specification<LibraryItem> matching(ItemSearchCriteria criteria) {
        List<Specification<LibraryItem>> specs = new ArrayList<>();
        if (criteria.query() != null && !criteria.query().isBlank()) {
            specs.add(textMatches(criteria.query()));
        }
        if (criteria.categoryId() != null) {
            specs.add(inCategory(criteria.categoryId()));
        }
        if (criteria.type() != null) {
            specs.add(ofType(criteria.type()));
        }
        if (criteria.availableOnly()) {
            specs.add(hasAvailableCopy());
        }
        return Specification.allOf(specs);
    }

    /** Fraza pasuje do tytulu, imienia lub nazwiska autora albo do ISBN. */
    public static Specification<LibraryItem> textMatches(String text) {
        String pattern = "%" + text.strip().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> {
            Subquery<Long> byAuthorOrIsbn = query.subquery(Long.class);
            Root<Book> book = byAuthorOrIsbn.from(Book.class);
            Join<Book, Author> author = book.join("authors", JoinType.LEFT);
            byAuthorOrIsbn.select(book.get("id")).where(cb.or(
                    cb.like(cb.lower(author.get("firstName")), pattern),
                    cb.like(cb.lower(author.get("lastName")), pattern),
                    cb.like(book.get("isbn").as(String.class), pattern.replace("-", ""))));
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    root.get("id").in(byAuthorOrIsbn));
        };
    }

    public static Specification<LibraryItem> inCategory(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<LibraryItem> ofType(ItemType type) {
        Class<? extends LibraryItem> javaType = switch (type) {
            case BOOK -> Book.class;
            case MAGAZINE -> Magazine.class;
        };
        return (root, query, cb) -> cb.equal(root.type(), javaType);
    }

    public static Specification<LibraryItem> hasAvailableCopy() {
        return (root, query, cb) -> {
            Subquery<Long> available = query.subquery(Long.class);
            Root<Copy> copy = available.from(Copy.class);
            available.select(copy.get("id")).where(
                    cb.equal(copy.get("item"), root),
                    cb.equal(copy.get("status"), CopyStatus.AVAILABLE));
            return cb.exists(available);
        };
    }
}
