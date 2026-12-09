package pl.zpo.library.model.state;

import pl.zpo.library.model.CopyStatus;

/** Egzemplarz czeka na odbior przez osobe, ktora go zarezerwowala. */
public final class ReservedState implements CopyState {

    static final ReservedState INSTANCE = new ReservedState();

    private ReservedState() {
    }

    @Override
    public CopyStatus status() {
        return CopyStatus.RESERVED;
    }

    /** Wydanie rezerwacji (FR-22). */
    @Override
    public CopyState lend() {
        return LoanedState.INSTANCE;
    }

    @Override
    public CopyState releaseHold() {
        return AvailableState.INSTANCE;
    }
}
