package pl.zpo.library.exception;

/** Niedozwolone przejscie miedzy stanami obiektu, np. wycofanie wypozyczonego egzemplarza (HTTP 409). */
public class IllegalStateTransitionException extends LibraryException {

    public IllegalStateTransitionException(String from, String operation) {
        super("ILLEGAL_STATE_TRANSITION",
                "Operacja '" + operation + "' jest niedozwolona w stanie " + from + ".");
    }
}
