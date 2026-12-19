package pl.zpo.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// pracownik biblioteki
@Entity
@DiscriminatorValue("LIBRARIAN")
public class Librarian extends User {

    @Column(name = "employee_id", unique = true, length = 20)
    private String employeeId;

    protected Librarian() {
        // wymagane przez JPA
    }

    public Librarian(String email, String passwordHash, String firstName, String lastName, String employeeId) {
        super(email, passwordHash, firstName, lastName);
        this.employeeId = employeeId == null ? null : employeeId.strip();
    }

    @Override
    public Role getRole() {
        return Role.LIBRARIAN;
    }

    public String getEmployeeId() {
        return employeeId;
    }
}
