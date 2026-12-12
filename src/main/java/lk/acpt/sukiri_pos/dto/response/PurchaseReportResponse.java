package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lk.acpt.sukiri_pos.entity.enums.Unit;

/** Spec FR-10.16. */
public record PurchaseReportResponse(
        LocalDate from,
        LocalDate to,
        long purchaseCount,
        BigDecimal totalSpend,
        List<SupplierTotal> bySupplier,
        List<IngredientTotal> byIngredient) {

    public record SupplierTotal(String supplierName, long purchases, BigDecimal total) {
    }

    public record IngredientTotal(String ingredientName, Unit unit, BigDecimal quantity, BigDecimal total,
            BigDecimal avgUnitPrice) {
    }
}
