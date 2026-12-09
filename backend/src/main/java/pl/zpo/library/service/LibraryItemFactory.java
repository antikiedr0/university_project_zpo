package pl.zpo.library.service;

import org.springframework.stereotype.Component;
import pl.zpo.library.model.Author;
import pl.zpo.library.model.Book;
import pl.zpo.library.model.Category;
import pl.zpo.library.model.Isbn;
import pl.zpo.library.model.LibraryItem;
import pl.zpo.library.model.Magazine;
import pl.zpo.library.dto.BookRequest;
import pl.zpo.library.dto.ItemRequest;
import pl.zpo.library.dto.MagazineRequest;

import java.util.List;

/**
 * Wzorzec Factory: jedno miejsce, ktore wie, jak z zadania zbudowac konkretny podtyp pozycji.
 * Dodanie nowego typu (np. audiobooka) wymaga nowej galezi tylko tutaj.
 */
@Component
public class LibraryItemFactory {

    /**
     * @param authors autorzy (uzywani tylko dla ksiazek), juz odnalezieni lub utworzeni w bazie
     */
    public LibraryItem create(ItemRequest request, Category category, List<Author> authors) {
        return switch (request) {
            case BookRequest book -> Book.builder()
                    .title(book.title())
                    .publicationYear(book.publicationYear())
                    .category(category)
                    .description(book.description())
                    .isbn(Isbn.of(book.isbn()))
                    .publisher(book.publisher())
                    .pageCount(book.pageCount())
                    .authors(authors)
                    .build();
            case MagazineRequest magazine -> new Magazine(magazine.title(), magazine.publicationYear(), category,
                    magazine.description(), magazine.issn(), magazine.issueNumber());
        };
    }
}
