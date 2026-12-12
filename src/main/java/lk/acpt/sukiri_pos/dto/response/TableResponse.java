package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Table with live status: OCCUPIED while it has an OPEN dine-in order. */
public record TableResponse(
        Long id,
        String tableNo,
        int seats,
        boolean active,
        String status,
        Long openOrderId,
        String openOrderNo,
        LocalDateTime openSince,
        BigDecimal openTotal) {
}
