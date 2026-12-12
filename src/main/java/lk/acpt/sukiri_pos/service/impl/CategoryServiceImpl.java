package lk.acpt.sukiri_pos.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.request.CategoryRequest;
import lk.acpt.sukiri_pos.dto.response.CategoryResponse;
import lk.acpt.sukiri_pos.entity.Category;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.exception.DuplicateResourceException;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.mapper.CategoryMapper;
import lk.acpt.sukiri_pos.repository.CategoryRepository;
import lk.acpt.sukiri_pos.repository.ItemRepository;
import lk.acpt.sukiri_pos.service.CategoryService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll(boolean activeOnly) {
        List<Category> list = activeOnly
                ? categoryRepository.findByActiveTrueOrderByDisplayOrderAscNameAsc()
                : categoryRepository.findAllByOrderByDisplayOrderAscNameAsc();
        return list.stream().map(categoryMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("A category named '" + name + "' already exists");
        }
        Category category = categoryMapper.toEntity(request);
        category.setName(name);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = find(id);
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("A category named '" + name + "' already exists");
        }
        categoryMapper.updateEntity(request, category);
        category.setName(name);
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = find(id);
        if (itemRepository.existsByCategoryId(id)) {
            throw new BusinessValidationException("This category has items. Deactivate it instead of deleting.");
        }
        categoryRepository.delete(category);
    }

    private Category find(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
