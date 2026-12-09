package pl.zpo.library.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BookRequest(
        @NotBlank @Size(max = 255) String title,
        @Min(1450) @Max(2100) Integer publicationYear,
        @NotNull Long categoryId,
        @Size(max = 5000) String description,
        @NotBlank String isbn,
        @Size(max = 150) String publisher,
        @Positive Integer pageCount,
        @NotEmpty List<@Valid AuthorRequest> authors
) implements ItemRequest {
}
