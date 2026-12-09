package pl.zpo.library.dto;

import pl.zpo.library.model.ItemType;

import java.util.List;

/** Pozycja na liscie katalogu (FR-05, FR-06). */
public record ItemSummaryResponse(
        Long id,
        ItemType type,
        String title,
        Integer publicationYear,
        CategoryResponse category,
        List<String> authors,
        long availableCopies,
        long totalCopies
) {
}
