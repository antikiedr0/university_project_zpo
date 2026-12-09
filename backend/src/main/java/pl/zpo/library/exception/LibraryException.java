package pl.zpo.library.exception;

/**
 * Wspolna klasa bazowa wszystkich wyjatkow domenowych.
 * Kazdy wyjatek ma staly kod, ktory trafia do odpowiedzi API (pole "code").
 */
public abstract class LibraryException extends RuntimeException {

    private final String code;

    protected LibraryException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
