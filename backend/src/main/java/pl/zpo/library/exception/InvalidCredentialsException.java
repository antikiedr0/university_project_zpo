package pl.zpo.library.exception;

// zly email albo haslo, 401 - celowo nie mowimy ktore z nich
public class InvalidCredentialsException extends LibraryException {

    public InvalidCredentialsException() {
        super("INVALID_CREDENTIALS", "Nieprawidłowy e-mail lub hasło.");
    }
}
