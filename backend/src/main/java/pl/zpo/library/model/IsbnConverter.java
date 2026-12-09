package pl.zpo.library.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Zapisuje obiekt wartosci {@link Isbn} jako zwykly tekst w kolumnie books.isbn. */
@Converter(autoApply = true)
public class IsbnConverter implements AttributeConverter<Isbn, String> {

    @Override
    public String convertToDatabaseColumn(Isbn isbn) {
        return isbn == null ? null : isbn.value();
    }

    @Override
    public Isbn convertToEntityAttribute(String value) {
        return value == null ? null : new Isbn(value);
    }
}
