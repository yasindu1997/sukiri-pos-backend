package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lk.acpt.sukiri_pos.entity.enums.StockStatus;
import lk.acpt.sukiri_pos.entity.enums.Unit;

/** Spec FR-10.14. */
public record StockValuationResponse(BigDecimal totalValue, List<Row> rows) {

    public record Row(Long ingredientId, String name, Unit unit, BigDecimal stockQty, BigDecimal avgCost,
            BigDecimal value, StockStatus status) {
    }
}
