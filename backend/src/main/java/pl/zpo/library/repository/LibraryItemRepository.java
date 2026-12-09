package pl.zpo.library.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import pl.zpo.library.model.Isbn;
import pl.zpo.library.model.LibraryItem;

import java.util.Optional;

public interface LibraryItemRepository extends JpaRepository<LibraryItem, Long>, JpaSpecificationExecutor<LibraryItem> {

    /** Kategoria jest pobierana od razu, zeby nie bylo osobnego zapytania dla kazdej pozycji. */
    @Override
    @EntityGraph(attributePaths = "category")
    Page<LibraryItem> findAll(Specification<LibraryItem> spec, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    @Query("select i from LibraryItem i where i.id = :id")
    Optional<LibraryItem> findWithCategoryById(Long id);

    @Query("select b.id from Book b where b.isbn = :isbn")
    Optional<Long> findBookIdByIsbn(Isbn isbn);
}
