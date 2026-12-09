package pl.zpo.library.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import pl.zpo.library.model.ItemType;

import java.util.List;

/**
 * Szczegoly pozycji (FR-07). Wypelnione jest tylko pole odpowiadajace typowi:
 * "book" dla ksiazki albo "magazine" dla czasopisma.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ItemDetailsResponse(
        Long id,
        ItemType type,
        String title,
        Integer publicationYear,
        CategoryResponse category,
        String description,
        int loanPeriodDays,
        long availableCopies,
        long totalCopies,
        BookDetails book,
        MagazineDetails magazine
) {

    public record BookDetails(String isbn, String publisher, Integer pageCount, List<AuthorResponse> authors) {
    }

    public record MagazineDetails(String issn, String issueNumber) {
    }
}
