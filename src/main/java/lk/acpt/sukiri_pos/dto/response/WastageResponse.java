package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lk.acpt.sukiri_pos.entity.enums.Unit;
import lk.acpt.sukiri_pos.entity.enums.WastageReason;

public record WastageResponse(
        Long id,
        Long ingredientId,
        String ingredientName,
        Unit unit,
        BigDecimal quantity,
        BigDecimal unitCost,
        BigDecimal totalCost,
        WastageReason reason,
        String note,
        Long orderId,
        String createdByName,
        LocalDateTime createdAt) {
}
