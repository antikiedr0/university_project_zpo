package pl.zpo.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import pl.zpo.library.exception.InvalidValueException;

import java.time.Period;

/** Numer czasopisma. Wypozyczany na 14 dni. */
@Entity
@Table(name = "magazines")
@DiscriminatorValue("MAGAZINE")
@PrimaryKeyJoinColumn(name = "item_id")
public class Magazine extends LibraryItem {

    private static final Period LOAN_PERIOD = Period.ofDays(14);
    private static final String ISSN_PATTERN = "\\d{4}-\\d{3}[\\dX]";

    @Column(nullable = false, length = 9)
    private String issn;

    @Column(name = "issue_number", nullable = false, length = 20)
    private String issueNumber;

    protected Magazine() {
        // wymagane przez JPA
    }

    public Magazine(String title, Integer publicationYear, Category category, String description,
                    String issn, String issueNumber) {
        super(title, publicationYear, category, description);
        updateDetails(issn, issueNumber);
    }

    @Override
    public ItemType getType() {
        return ItemType.MAGAZINE;
    }

    @Override
    public Period getLoanPeriod() {
        return LOAN_PERIOD;
    }

    public void updateDetails(String issn, String issueNumber) {
        if (issn == null || !issn.matches(ISSN_PATTERN)) {
            throw new InvalidValueException("INVALID_ISSN", "ISSN musi mieć format 1234-567X.");
        }
        if (issueNumber == null || issueNumber.isBlank()) {
            throw new InvalidValueException("INVALID_ISSUE_NUMBER", "Numer wydania jest wymagany.");
        }
        this.issn = issn;
        this.issueNumber = issueNumber.strip();
    }

    public String getIssn() {
        return issn;
    }

    public String getIssueNumber() {
        return issueNumber;
    }
}
