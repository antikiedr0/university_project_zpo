package pl.zpo.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// admin - zarzadza kontami i rolami
@Entity
@DiscriminatorValue("ADMIN")
public class Administrator extends User {

    @Column(name = "employee_id", unique = true, length = 20)
    private String employeeId;

    protected Administrator() {
        // wymagane przez JPA
    }

    public Administrator(String email, String passwordHash, String firstName, String lastName, String employeeId) {
        super(email, passwordHash, firstName, lastName);
        this.employeeId = employeeId == null ? null : employeeId.strip();
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    public String getEmployeeId() {
        return employeeId;
    }
}
