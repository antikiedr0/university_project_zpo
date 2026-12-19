package pl.zpo.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.zpo.library.model.Reader;

// ta sama tabela co UserRepository (single_table), ale tylko wiersze READER
public interface ReaderRepository extends JpaRepository<Reader, Long> {

    boolean existsByCardNumber(String cardNumber);
}
