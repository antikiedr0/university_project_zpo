package pl.zpo.library.dto;

import jakarta.validation.constraints.NotBlank;

// logowanie (FR-02)
public record LoginRequest(@NotBlank String email, @NotBlank String password) {
}
