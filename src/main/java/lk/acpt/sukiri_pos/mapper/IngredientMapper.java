package lk.acpt.sukiri_pos.mapper;

import org.mapstruct.Mapper;

import lk.acpt.sukiri_pos.dto.response.IngredientResponse;
import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.util.MoneyUtils;

@Mapper
public interface IngredientMapper {

    /** @param includeCost false for cashiers: cost columns are hidden (spec FR-10.13). */
    default IngredientResponse toResponse(Ingredient i, boolean includeCost) {
        return new IngredientResponse(
                i.getId(),
                i.getName(),
                i.getUnit(),
                i.getStockQty(),
                i.getReorderLevel(),
                includeCost ? i.getAvgCost() : null,
                includeCost ? MoneyUtils.scale(i.getStockQty().max(java.math.BigDecimal.ZERO).multiply(i.getAvgCost())) : null,
                i.getStatus(),
                i.isActive());
    }
}
