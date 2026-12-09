package pl.zpo.library.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Dane pozycji wysylane przy tworzeniu i edycji (POST i PUT /api/items).
 * Zamknieta hierarchia (sealed): pole "type" w JSON decyduje, czy to ksiazka czy czasopismo.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = BookRequest.class, name = "BOOK"),
        @JsonSubTypes.Type(value = MagazineRequest.class, name = "MAGAZINE")
})
public sealed interface ItemRequest permits BookRequest, MagazineRequest {

    String title();

    Integer publicationYear();

    Long categoryId();

    String description();
}
