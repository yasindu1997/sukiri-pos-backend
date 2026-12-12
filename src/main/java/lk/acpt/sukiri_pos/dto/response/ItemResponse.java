package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lk.acpt.sukiri_pos.entity.enums.Unit;

/** Menu item with sizes. Cost fields (unitCost, marginPercent, lineCost) are null for cashiers. */
public record ItemResponse(
        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        String imageUrl,
        boolean active,
        List<Size> sizes) {

    public record Size(
            Long id,
            String name,
            BigDecimal sellingPrice,
            boolean active,
            BigDecimal unitCost,
            BigDecimal marginPercent,
            boolean available,
            String unavailableReason,
            List<RecipeLine> recipe) {
    }

    public record RecipeLine(
            Long id,
            Long ingredientId,
            String ingredientName,
            Unit unit,
            BigDecimal quantity,
            BigDecimal lineCost) {
    }
}
