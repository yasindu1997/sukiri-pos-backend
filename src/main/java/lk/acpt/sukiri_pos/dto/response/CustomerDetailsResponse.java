package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** Customer with order history (spec FR-5.4). Totals count paid orders only. */
public record CustomerDetailsResponse(
        CustomerResponse customer,
        long paidOrderCount,
        BigDecimal totalSpent,
        List<OrderSummaryResponse> orders) {
}
