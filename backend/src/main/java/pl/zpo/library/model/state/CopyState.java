package pl.zpo.library.model.state;

import pl.zpo.library.exception.IllegalStateTransitionException;
import pl.zpo.library.model.CopyStatus;

/**
 * Wzorzec State: zachowanie egzemplarza zalezy od jego stanu.
 *
 * <p>Kazda operacja zwraca nowy stan. Domyslnie operacja jest niedozwolona;
 * konkretny stan nadpisuje tylko te metody, ktore sa w nim dozwolone.
 * Dzieki temu nie ma rozbudowanych instrukcji if/switch w klasie {@code Copy}.
 */
public sealed interface CopyState permits AvailableState, LoanedState, ReservedState, WithdrawnState {

    CopyStatus status();

    /** Wydanie egzemplarza czytelnikowi. */
    default CopyState lend() {
        throw illegal("wypożyczenie");
    }

    /** Zwrot, gdy nikt nie czeka w kolejce: egzemplarz wraca na polke. */
    default CopyState returnToShelf() {
        throw illegal("zwrot na półkę");
    }

    /** Odlozenie egzemplarza dla osoby z rezerwacja (przy rezerwacji albo przy zwrocie). */
    default CopyState holdForReservation() {
        throw illegal("odłożenie dla rezerwacji");
    }

    /** Rezerwacja wygasla lub zostala anulowana: egzemplarz wraca do puli dostepnych. */
    default CopyState releaseHold() {
        throw illegal("zwolnienie rezerwacji");
    }

    /** Trwale wycofanie z obiegu (BR-11). */
    default CopyState withdraw() {
        throw illegal("wycofanie");
    }

    private IllegalStateTransitionException illegal(String operation) {
        return new IllegalStateTransitionException(status().name(), operation);
    }

    /** Odtwarza obiekt stanu na podstawie wartosci zapisanej w bazie. */
    static CopyState of(CopyStatus status) {
        return switch (status) {
            case AVAILABLE -> AvailableState.INSTANCE;
            case LOANED -> LoanedState.INSTANCE;
            case RESERVED -> ReservedState.INSTANCE;
            case WITHDRAWN -> WithdrawnState.INSTANCE;
        };
    }
}
