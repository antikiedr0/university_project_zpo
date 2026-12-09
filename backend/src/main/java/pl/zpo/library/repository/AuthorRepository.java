package pl.zpo.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.zpo.library.model.Author;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findFirstByFirstNameIgnoreCaseAndLastNameIgnoreCase(String firstName, String lastName);
}
