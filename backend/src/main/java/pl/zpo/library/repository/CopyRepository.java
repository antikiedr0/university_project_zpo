package pl.zpo.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.zpo.library.model.Copy;
import pl.zpo.library.model.CopyStatus;

import java.util.Collection;
import java.util.List;

public interface CopyRepository extends JpaRepository<Copy, Long> {

    List<Copy> findByItemIdOrderByInventoryNumber(Long itemId);

    boolean existsByInventoryNumber(String inventoryNumber);

    boolean existsByItemIdAndStatusIn(Long itemId, Collection<CopyStatus> statuses);

    void deleteByItemId(Long itemId);

    /** Jedno zapytanie dla calej strony katalogu zamiast osobnego dla kazdej pozycji. */
    @Query("""
            select c.item.id as itemId,
                   count(c) as total,
                   sum(case when c.status = :available then 1 else 0 end) as available
            from Copy c
            where c.item.id in :itemIds and c.status <> :withdrawn
            group by c.item.id
            """)
    List<CopyCountView> countByItemIds(Collection<Long> itemIds, CopyStatus available, CopyStatus withdrawn);

    default List<CopyCountView> countByItemIds(Collection<Long> itemIds) {
        return countByItemIds(itemIds, CopyStatus.AVAILABLE, CopyStatus.WITHDRAWN);
    }
}
