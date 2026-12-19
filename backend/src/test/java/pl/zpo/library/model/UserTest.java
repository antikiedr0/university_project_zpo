package pl.zpo.library.model;

import org.junit.jupiter.api.Test;
import pl.zpo.library.exception.InvalidValueException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    @Test
    void readerHasRoleAndCardNumber() {
        Reader reader = new Reader("jan@example.com", "hash", "Jan", "Kowalski", "CARD-001");

        assertThat(reader.getRole()).isEqualTo(Role.READER);
        assertThat(reader.getCardNumber()).isEqualTo("CARD-001");
        assertThat(reader.isBlocked()).isFalse();
    }

    @Test
    void librarianAndAdministratorHaveOwnRoles() {
        assertThat(new Librarian("l@example.com", "hash", "A", "B", "EMP-1").getRole()).isEqualTo(Role.LIBRARIAN);
        assertThat(new Administrator("a@example.com", "hash", "A", "B", null).getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    void emailIsLowercasedAndMustContainAt() {
        Reader reader = new Reader("JAN@Example.COM", "hash", "Jan", "Kowalski", "CARD-001");

        assertThat(reader.getEmail()).isEqualTo("jan@example.com");
        assertThatThrownBy(() -> reader.changeEmail("not-an-email"))
                .isInstanceOf(InvalidValueException.class)
                .extracting("code").isEqualTo("INVALID_EMAIL");
    }

    @Test
    void cardNumberIsRequiredForReader() {
        assertThatThrownBy(() -> new Reader("jan@example.com", "hash", "Jan", "Kowalski", " "))
                .isInstanceOf(InvalidValueException.class)
                .extracting("code").isEqualTo("INVALID_CARD_NUMBER");
    }

    @Test
    void blockAndUnblockToggleStatus() {
        Reader reader = new Reader("jan@example.com", "hash", "Jan", "Kowalski", "CARD-001");

        reader.block();
        assertThat(reader.isBlocked()).isTrue();

        reader.unblock();
        assertThat(reader.isBlocked()).isFalse();
    }
}
