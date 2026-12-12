package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;

import lk.acpt.sukiri_pos.entity.enums.StockStatus;
import lk.acpt.sukiri_pos.entity.enums.Unit;

/** {@code avgCost} and {@code stockValue} are null for cashiers. */
public record IngredientResponse(
        Long id,
        String name,
        Unit unit,
        BigDecimal stockQty,
        BigDecimal reorderLevel,
        BigDecimal avgCost,
        BigDecimal stockValue,
        StockStatus status,
        boolean active) {
}
