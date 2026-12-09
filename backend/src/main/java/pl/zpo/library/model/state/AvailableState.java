package pl.zpo.library.model.state;

import pl.zpo.library.model.CopyStatus;

/** Egzemplarz stoi na polce i mozna go wypozyczyc, odlozyc dla rezerwacji albo wycofac. */
public final class AvailableState implements CopyState {

    static final AvailableState INSTANCE = new AvailableState();

    private AvailableState() {
    }

    @Override
    public CopyStatus status() {
        return CopyStatus.AVAILABLE;
    }

    @Override
    public CopyState lend() {
        return LoanedState.INSTANCE;
    }

    @Override
    public CopyState holdForReservation() {
        return ReservedState.INSTANCE;
    }

    @Override
    public CopyState withdraw() {
        return WithdrawnState.INSTANCE;
    }
}
