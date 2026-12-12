package lk.acpt.sukiri_pos.service;

import java.util.List;

import lk.acpt.sukiri_pos.dto.request.CategoryRequest;
import lk.acpt.sukiri_pos.dto.response.CategoryResponse;

public interface CategoryService {

    List<CategoryResponse> findAll(boolean activeOnly);

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);

    /** Deletes an unused category; a category with items must be deactivated instead. */
    void delete(Long id);
}
