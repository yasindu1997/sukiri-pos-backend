package lk.acpt.sukiri_pos.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import lk.acpt.sukiri_pos.entity.enums.OrderType;

/** Kitchen order ticket data: no prices (spec FR-9.2). */
public record KotResponse(
        Long orderId,
        String orderNo,
        int batchNo,
        boolean additional,
        OrderType orderType,
        String tableNo,
        String customerName,
        String userName,
        LocalDateTime printedAt,
        List<Line> items) {

    public record Line(int quantity, String itemName, String sizeName, String kitchenNote) {
    }
}
