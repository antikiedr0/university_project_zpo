package pl.zpo.library.model.state;

import pl.zpo.library.model.CopyStatus;

/** Egzemplarz wycofany z obiegu. Stan koncowy: zadna operacja nie jest dozwolona. */
public final class WithdrawnState implements CopyState {

    static final WithdrawnState INSTANCE = new WithdrawnState();

    private WithdrawnState() {
    }

    @Override
    public CopyStatus status() {
        return CopyStatus.WITHDRAWN;
    }
}
