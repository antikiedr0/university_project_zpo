package pl.zpo.library.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.zpo.library.exception.IllegalStateTransitionException;
import pl.zpo.library.exception.InvalidValueException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Przejscia stanow egzemplarza zgodne z grafem z dokumentu "Projekt bazy danych", rys. 2. */
class CopyTest {

    private Copy copy;

    @BeforeEach
    void setUp() {
        Magazine item = new Magazine("Wiedza i Życie", 2026, new Category("Popularnonaukowe"), null,
                "0137-8929", "2026/11");
        copy = new Copy(item, "INV-0001", "A-1", LocalDate.of(2026, 1, 10));
    }

    @Test
    void newCopyIsAvailable() {
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.AVAILABLE);
        assertThat(copy.isInCirculation()).isFalse();
    }

    @Test
    void lendAndReturnToShelf() {
        copy.lend();
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.LOANED);
        assertThat(copy.isInCirculation()).isTrue();

        copy.returnToShelf();
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.AVAILABLE);
    }

    @Test
    void returnedCopyIsHeldWhenSomeoneWaitsInQueue() {
        copy.lend();
        copy.holdForReservation();
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.RESERVED);

        copy.lend();
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.LOANED);
    }

    @Test
    void releasedHoldMakesCopyAvailableAgain() {
        copy.holdForReservation();
        copy.releaseHold();
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.AVAILABLE);
    }

    @Test
    void availableCopyCanBeWithdrawn() {
        copy.withdraw();
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.WITHDRAWN);
    }

    @Test
    void loanedCopyCannotBeWithdrawn() {
        copy.lend();
        assertThatThrownBy(copy::withdraw)
                .isInstanceOf(IllegalStateTransitionException.class)
                .hasMessageContaining("LOANED");
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.LOANED);
    }

    @Test
    void reservedCopyCannotBeWithdrawn() {
        copy.holdForReservation();
        assertThatThrownBy(copy::withdraw).isInstanceOf(IllegalStateTransitionException.class);
    }

    @Test
    void withdrawnCopyAllowsNoOperation() {
        copy.withdraw();
        assertThatThrownBy(copy::lend).isInstanceOf(IllegalStateTransitionException.class);
        assertThatThrownBy(copy::holdForReservation).isInstanceOf(IllegalStateTransitionException.class);
        assertThatThrownBy(copy::withdraw).isInstanceOf(IllegalStateTransitionException.class);
    }

    @Test
    void availableCopyCannotBeReturned() {
        assertThatThrownBy(copy::returnToShelf).isInstanceOf(IllegalStateTransitionException.class);
    }

    @Test
    void inventoryNumberIsRequired() {
        assertThatThrownBy(() -> new Copy(copy.getItem(), "  ", null, null))
                .isInstanceOf(InvalidValueException.class);
    }
}
