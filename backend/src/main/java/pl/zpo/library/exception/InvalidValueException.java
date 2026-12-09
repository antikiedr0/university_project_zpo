package pl.zpo.library.exception;

/** Niepoprawna wartosc przekazana do obiektu domenowego, np. zly ISBN (HTTP 400). */
public class InvalidValueException extends LibraryException {

    public InvalidValueException(String code, String message) {
        super(code, message);
    }
}
