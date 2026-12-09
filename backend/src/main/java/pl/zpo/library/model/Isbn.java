package pl.zpo.library.model;

import pl.zpo.library.exception.InvalidValueException;

/**
 * Obiekt wartosci: numer ISBN-13.
 * Niezmienny (record) i zawsze poprawny: konstruktor odrzuca zly format i zla cyfre kontrolna.
 */
public record Isbn(String value) {

    public Isbn {
        if (value == null) {
            throw new InvalidValueException("INVALID_ISBN", "ISBN jest wymagany.");
        }
        value = value.replace("-", "").replace(" ", "");
        if (!value.matches("\\d{13}")) {
            throw new InvalidValueException("INVALID_ISBN", "ISBN musi składać się z 13 cyfr.");
        }
        if (!hasValidChecksum(value)) {
            throw new InvalidValueException("INVALID_ISBN", "Niepoprawna cyfra kontrolna ISBN: " + value + ".");
        }
    }

    public static Isbn of(String value) {
        return new Isbn(value);
    }

    /** Suma cyfr z wagami 1 i 3 na przemian musi byc podzielna przez 10. */
    private static boolean hasValidChecksum(String digits) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            int digit = digits.charAt(i) - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        return sum % 10 == 0;
    }

    @Override
    public String toString() {
        return value;
    }
}
