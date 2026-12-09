package pl.zpo.library.mapper;

import org.springframework.stereotype.Component;
import pl.zpo.library.model.Category;
import pl.zpo.library.dto.CategoryResponse;

@Component
public class CategoryMapper implements Mapper<Category, CategoryResponse> {

    @Override
    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}
