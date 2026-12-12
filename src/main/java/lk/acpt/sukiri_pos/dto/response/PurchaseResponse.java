package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lk.acpt.sukiri_pos.entity.enums.Unit;

public record PurchaseResponse(
        Long id,
        Long supplierId,
        String supplierName,
        LocalDate purchaseDate,
        String invoiceNo,
        BigDecimal totalAmount,
        String createdByName,
        LocalDateTime createdAt,
        List<Line> lines) {

    public record Line(
            Long id,
            Long ingredientId,
            String ingredientName,
            Unit unit,
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {
    }
}
