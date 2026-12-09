package pl.zpo.library.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.zpo.library.exception.BusinessRuleViolationException;
import pl.zpo.library.exception.ResourceNotFoundException;
import pl.zpo.library.model.Category;
import pl.zpo.library.repository.CategoryRepository;
import pl.zpo.library.dto.CategoryRequest;
import pl.zpo.library.dto.CategoryResponse;
import pl.zpo.library.mapper.CategoryMapper;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    public List<CategoryResponse> findAll() {
        return categoryMapper.toResponses(categoryRepository.findAll(Sort.by("name")));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name().strip())) {
            throw new BusinessRuleViolationException("CATEGORY_ALREADY_EXISTS",
                    "Kategoria '" + request.name().strip() + "' już istnieje.");
        }
        return categoryMapper.toResponse(categoryRepository.save(new Category(request.name())));
    }

    Category require(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("category", id));
    }
}
