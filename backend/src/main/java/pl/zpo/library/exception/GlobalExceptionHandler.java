package pl.zpo.library.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import pl.zpo.library.exception.BusinessRuleViolationException;
import pl.zpo.library.exception.IllegalStateTransitionException;
import pl.zpo.library.exception.InvalidValueException;
import pl.zpo.library.exception.LibraryException;
import pl.zpo.library.exception.ResourceNotFoundException;

import java.time.Instant;
import java.util.List;

/** Zamienia wyjatki na odpowiedzi HTTP w formacie {@link ErrorResponse}. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException ex) {
        return domain(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler({BusinessRuleViolationException.class, IllegalStateTransitionException.class})
    ResponseEntity<ErrorResponse> conflict(LibraryException ex) {
        return domain(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(InvalidValueException.class)
    ResponseEntity<ErrorResponse> invalidValue(InvalidValueException ex) {
        return domain(HttpStatus.BAD_REQUEST, ex);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<ErrorResponse> invalidCredentials(InvalidCredentialsException ex) {
        return domain(HttpStatus.UNAUTHORIZED, ex);
    }

    @ExceptionHandler(AccountBlockedException.class)
    ResponseEntity<ErrorResponse> accountBlocked(AccountBlockedException ex) {
        return domain(HttpStatus.FORBIDDEN, ex);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex) {
        List<ErrorResponse.FieldViolation> violations = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ErrorResponse.FieldViolation(e.getField(), e.getDefaultMessage()))
                .toList();
        ErrorResponse body = new ErrorResponse(Instant.now(), 400, "VALIDATION_FAILED",
                "Dane w żądaniu są niepoprawne.", violations);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> unreadable(HttpMessageNotReadableException ex) {
        return error(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST",
                "Nie można odczytać treści żądania. Sprawdź format JSON i pole \"type\".");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErrorResponse> typeMismatch(MethodArgumentTypeMismatchException ex) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_PARAMETER",
                "Niepoprawna wartość parametru '" + ex.getName() + "'.");
    }

    @ExceptionHandler(PropertyReferenceException.class)
    ResponseEntity<ErrorResponse> invalidSort(PropertyReferenceException ex) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_SORT",
                "Nie można sortować po polu '" + ex.getPropertyName() + "'.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ErrorResponse> noEndpoint(NoResourceFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "ENDPOINT_NOT_FOUND", "Nie ma takiego adresu: /" + ex.getResourcePath());
    }

    /** Zabezpieczenie na wypadek wyscigu, np. dwa rownoczesne zadania z tym samym ISBN. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> dataConflict(DataIntegrityViolationException ex) {
        log.warn("Naruszenie ograniczenia bazy danych", ex);
        return error(HttpStatus.CONFLICT, "DATA_CONFLICT", "Operacja narusza ograniczenia danych.");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ErrorResponse> concurrentModification(OptimisticLockingFailureException ex) {
        return error(HttpStatus.CONFLICT, "CONCURRENT_MODIFICATION",
                "Dane zostały w międzyczasie zmienione. Odśwież i spróbuj ponownie.");
    }

    private ResponseEntity<ErrorResponse> domain(HttpStatus status, LibraryException ex) {
        return error(status, ex.getCode(), ex.getMessage());
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(ErrorResponse.of(status.value(), code, message));
    }
}
