package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lk.acpt.sukiri_pos.entity.enums.OrderStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderType;

/** Row for open-orders, order history and customer history lists. */
public record OrderSummaryResponse(
        Long id,
        String orderNo,
        OrderType orderType,
        OrderStatus status,
        String tableNo,
        String customerName,
        String customerPhone,
        int itemCount,
        BigDecimal grandTotal,
        String createdByName,
        LocalDateTime createdAt,
        LocalDateTime paidAt) {
}
