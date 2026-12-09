package pl.zpo.library.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/** Jednolity format bledu API (specyfikacja, rozdzial 9.1). */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(Instant timestamp, int status, String code, String message, List<FieldViolation> errors) {

    public static ErrorResponse of(int status, String code, String message) {
        return new ErrorResponse(Instant.now(), status, code, message, List.of());
    }

    public record FieldViolation(String field, String message) {
    }
}
