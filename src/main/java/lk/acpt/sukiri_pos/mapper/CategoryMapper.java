package lk.acpt.sukiri_pos.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import lk.acpt.sukiri_pos.dto.request.CategoryRequest;
import lk.acpt.sukiri_pos.dto.response.CategoryResponse;
import lk.acpt.sukiri_pos.entity.Category;

@Mapper
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);

    @Mapping(target = "id", ignore = true)
    Category toEntity(CategoryRequest request);

    @Mapping(target = "id", ignore = true)
    void updateEntity(CategoryRequest request, @MappingTarget Category category);
}
