package lk.acpt.sukiri_pos.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import lk.acpt.sukiri_pos.dto.response.StockMovementResponse;
import lk.acpt.sukiri_pos.dto.response.WastageResponse;
import lk.acpt.sukiri_pos.entity.StockMovement;
import lk.acpt.sukiri_pos.entity.WastageRecord;

@Mapper
public interface StockMapper {

    @Mapping(target = "createdByName", source = "createdBy.fullName")
    StockMovementResponse toResponse(StockMovement movement);

    @Mapping(target = "ingredientId", source = "ingredient.id")
    @Mapping(target = "ingredientName", source = "ingredient.name")
    @Mapping(target = "unit", source = "ingredient.unit")
    @Mapping(target = "createdByName", source = "createdBy.fullName")
    WastageResponse toResponse(WastageRecord record);
}
