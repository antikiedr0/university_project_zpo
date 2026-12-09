package pl.zpo.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Dodanie egzemplarza. Gdy acquiredAt jest puste, przyjmujemy dzisiejsza date. */
public record CopyRequest(
        @NotBlank @Size(max = 30) String inventoryNumber,
        @Size(max = 30) String shelfLocation,
        @PastOrPresent LocalDate acquiredAt
) {
}
