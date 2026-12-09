package pl.zpo.library.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.zpo.library.exception.InvalidValueException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IsbnTest {

    @Test
    void acceptsValidIsbnAndRemovesHyphens() {
        assertThat(Isbn.of("978-0-306-40615-7").value()).isEqualTo("9780306406157");
    }

    @Test
    void isbnsWithSameDigitsAreEqual() {
        assertThat(Isbn.of("978-0-306-40615-7")).isEqualTo(Isbn.of("9780306406157"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"9780306406158", "978030640615", "97803064061570", "978030640615X", ""})
    void rejectsInvalidIsbn(String value) {
        assertThatThrownBy(() -> Isbn.of(value))
                .isInstanceOf(InvalidValueException.class)
                .extracting("code").isEqualTo("INVALID_ISBN");
    }
}
