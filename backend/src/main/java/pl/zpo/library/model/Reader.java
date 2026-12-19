package pl.zpo.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import pl.zpo.library.exception.InvalidValueException;

// zarejestrowany czytelnik
@Entity
@DiscriminatorValue("READER")
public class Reader extends User {

    @Column(name = "card_number", unique = true, length = 20)
    private String cardNumber;

    protected Reader() {
        // wymagane przez JPA
    }

    public Reader(String email, String passwordHash, String firstName, String lastName, String cardNumber) {
        super(email, passwordHash, firstName, lastName);
        if (cardNumber == null || cardNumber.isBlank()) {
            throw new InvalidValueException("INVALID_CARD_NUMBER", "Numer karty czytelnika jest wymagany.");
        }
        this.cardNumber = cardNumber.strip();
    }

    @Override
    public Role getRole() {
        return Role.READER;
    }

    public String getCardNumber() {
        return cardNumber;
    }
}
