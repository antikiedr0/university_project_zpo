package pl.zpo.library.dto;

import pl.zpo.library.model.CopyStatus;

import java.time.LocalDate;

public record CopyResponse(
        Long id,
        Long itemId,
        String inventoryNumber,
        CopyStatus status,
        String shelfLocation,
        LocalDate acquiredAt
) {
}
