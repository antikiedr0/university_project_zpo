package pl.zpo.library.repository;

import pl.zpo.library.model.ItemType;

/** Kryteria wyszukiwania w katalogu. Wszystkie sa opcjonalne. */
public record ItemSearchCriteria(String query, Long categoryId, ItemType type, boolean availableOnly) {

    public static ItemSearchCriteria none() {
        return new ItemSearchCriteria(null, null, null, false);
    }
}
