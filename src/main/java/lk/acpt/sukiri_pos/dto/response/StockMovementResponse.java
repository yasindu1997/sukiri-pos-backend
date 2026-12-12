package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lk.acpt.sukiri_pos.entity.enums.MovementType;

public record StockMovementResponse(
        Long id,
        MovementType type,
        BigDecimal quantity,
        BigDecimal unitCost,
        BigDecimal balanceAfter,
        String referenceType,
        Long referenceId,
        String note,
        String createdByName,
        LocalDateTime createdAt) {
}
