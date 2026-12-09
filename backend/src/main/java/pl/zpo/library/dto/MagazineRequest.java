package pl.zpo.library.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MagazineRequest(
        @NotBlank @Size(max = 255) String title,
        @Min(1450) @Max(2100) Integer publicationYear,
        @NotNull Long categoryId,
        @Size(max = 5000) String description,
        @NotBlank @Pattern(regexp = "\\d{4}-\\d{3}[\\dX]", message = "musi mieć format 1234-567X") String issn,
        @NotBlank @Size(max = 20) String issueNumber
) implements ItemRequest {
}
