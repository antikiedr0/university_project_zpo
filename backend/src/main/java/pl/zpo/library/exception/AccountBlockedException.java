package pl.zpo.library.exception;

// konto zablokowane przez admina, 403
public class AccountBlockedException extends LibraryException {

    public AccountBlockedException() {
        super("ACCOUNT_BLOCKED", "To konto zostało zablokowane. Skontaktuj się z biblioteką.");
    }
}
