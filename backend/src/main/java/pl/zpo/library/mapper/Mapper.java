package pl.zpo.library.mapper;

import java.util.Collection;
import java.util.List;

/** Generyczny mapper encji E na obiekt odpowiedzi D. */
public interface Mapper<E, D> {

    D toResponse(E entity);

    default List<D> toResponses(Collection<? extends E> entities) {
        return entities.stream().map(this::toResponse).toList();
    }
}
