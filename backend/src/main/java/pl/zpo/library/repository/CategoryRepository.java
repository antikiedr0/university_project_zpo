package pl.zpo.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.zpo.library.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);
}
