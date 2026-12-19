package pl.zpo.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import pl.zpo.library.exception.InvalidValueException;

import java.time.Instant;
import java.util.Objects;

// konto uzytkownika, abstrakcyjna - realne typy to Reader, Librarian i Administrator
// jedna tabela (single_table), bo podklasy roznia sie tylko jednym-dwoma polami
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING)
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false)
    private boolean blocked = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Blokada optymistyczna: chroni przed utrata zmian przy rownoczesnej edycji konta. */
    @Version
    private Long version;

    protected User() {
        // wymagane przez JPA
    }

    protected User(String email, String passwordHash, String firstName, String lastName) {
        changeEmail(email);
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        changeName(firstName, lastName);
        this.createdAt = Instant.now();
    }

    // kazda podklasa zwraca swoja role
    public abstract Role getRole();

    public final void changeEmail(String email) {
        if (email == null || !email.contains("@") || email.isBlank()) {
            throw new InvalidValueException("INVALID_EMAIL", "Adres e-mail jest niepoprawny.");
        }
        this.email = email.strip().toLowerCase();
    }

    public final void changeName(String firstName, String lastName) {
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new InvalidValueException("INVALID_NAME", "Imię i nazwisko są wymagane.");
        }
        this.firstName = firstName.strip();
        this.lastName = lastName.strip();
    }

    // tu wchodzi juz zahashowane haslo, samo hashowanie robi serwis
    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = Objects.requireNonNull(newPasswordHash, "passwordHash");
    }

    public void block() {
        this.blocked = true;
    }

    public void unblock() {
        this.blocked = false;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
