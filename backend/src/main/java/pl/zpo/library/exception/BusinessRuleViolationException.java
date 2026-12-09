package pl.zpo.library.exception;

/** Operacja narusza regule biznesowa (HTTP 409). */
public class BusinessRuleViolationException extends LibraryException {

    public BusinessRuleViolationException(String code, String message) {
        super(code, message);
    }
}
