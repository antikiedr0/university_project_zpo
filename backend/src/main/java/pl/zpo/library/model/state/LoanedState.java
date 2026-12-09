package pl.zpo.library.model.state;

import pl.zpo.library.model.CopyStatus;

/** Egzemplarz jest wypozyczony. Jedyna mozliwa operacja to zwrot. */
public final class LoanedState implements CopyState {

    static final LoanedState INSTANCE = new LoanedState();

    private LoanedState() {
    }

    @Override
    public CopyStatus status() {
        return CopyStatus.LOANED;
    }

    @Override
    public CopyState returnToShelf() {
        return AvailableState.INSTANCE;
    }

    /** Zwrot, gdy ktos czeka w kolejce: egzemplarz od razu jest odkladany (BR-10). */
    @Override
    public CopyState holdForReservation() {
        return ReservedState.INSTANCE;
    }
}
