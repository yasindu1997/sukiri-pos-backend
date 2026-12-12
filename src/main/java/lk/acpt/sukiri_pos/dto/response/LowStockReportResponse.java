package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lk.acpt.sukiri_pos.entity.enums.StockStatus;
import lk.acpt.sukiri_pos.entity.enums.Unit;

/** Spec §3.10.3. Cost columns are null for cashiers. */
public record LowStockReportResponse(
        long outCount,
        long lowCount,
        BigDecimal estimatedReorderCost,
        List<Row> ingredients,
        List<BlockedSize> unavailableSizes) {

    public record Row(
            Long ingredientId,
            String name,
            Unit unit,
            BigDecimal stockQty,
            BigDecimal reorderLevel,
            BigDecimal shortfall,
            BigDecimal avgCost,
            BigDecimal estimatedReorderCost,
            StockStatus status,
            LocalDate lastPurchaseDate,
            String lastSupplier) {
    }

    public record BlockedSize(Long itemId, String itemName, String sizeName, String categoryName,
            String blockingIngredient) {
    }
}
