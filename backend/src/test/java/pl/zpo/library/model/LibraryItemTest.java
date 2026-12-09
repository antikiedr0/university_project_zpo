package pl.zpo.library.model;

import org.junit.jupiter.api.Test;
import pl.zpo.library.exception.InvalidValueException;

import java.time.Period;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LibraryItemTest {

    private final Category category = new Category("Informatyka");

    private Book book() {
        return Book.builder()
                .title("Czysty kod")
                .publicationYear(2014)
                .category(category)
                .isbn(Isbn.of("9780132350884"))
                .authors(List.of(new Author("Robert", "Martin")))
                .build();
    }

    private Magazine magazine() {
        return new Magazine("Programista", 2026, category, null, "2084-9400", "2026/12");
    }

    @Test
    void loanPeriodDependsOnItemType() {
        // polimorfizm: ta sama metoda, rozne zachowanie podklas (BR-02)
        List<LibraryItem> items = List.of(book(), magazine());

        assertThat(items).extracting(LibraryItem::getLoanPeriod)
                .containsExactly(Period.ofDays(30), Period.ofDays(14));
        assertThat(items).extracting(LibraryItem::getType)
                .containsExactly(ItemType.BOOK, ItemType.MAGAZINE);
    }

    @Test
    void builderSetsAllFields() {
        Book book = book();
        assertThat(book.getTitle()).isEqualTo("Czysty kod");
        assertThat(book.getIsbn().value()).isEqualTo("9780132350884");
        assertThat(book.getAuthors()).extracting(Author::getFullName).containsExactly("Robert Martin");
    }

    @Test
    void authorsListIsReadOnly() {
        assertThatThrownBy(() -> book().getAuthors().add(new Author("Jan", "Kowalski")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void titleIsRequired() {
        assertThatThrownBy(() -> magazine().updateBasicInfo(" ", 2020, category, null))
                .isInstanceOf(InvalidValueException.class)
                .extracting("code").isEqualTo("INVALID_TITLE");
    }

    @Test
    void publicationYearMustBeRealistic() {
        assertThatThrownBy(() -> magazine().updateBasicInfo("Tytuł", 1200, category, null))
                .isInstanceOf(InvalidValueException.class)
                .extracting("code").isEqualTo("INVALID_PUBLICATION_YEAR");
    }

    @Test
    void magazineRequiresValidIssn() {
        assertThatThrownBy(() -> new Magazine("Programista", 2026, category, null, "2084940", "1"))
                .isInstanceOf(InvalidValueException.class)
                .extracting("code").isEqualTo("INVALID_ISSN");
    }

    @Test
    void bookPageCountMustBePositive() {
        Book book = book();
        assertThatThrownBy(() -> book.updateDetails(book.getIsbn(), null, 0, List.of()))
                .isInstanceOf(InvalidValueException.class);
    }
}
