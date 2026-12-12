package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Spec FR-10.15. */
public record WastageReportResponse(
        LocalDate from,
        LocalDate to,
        BigDecimal totalCost,
        List<ReasonTotal> byReason,
        List<WastageResponse> rows) {

    public record ReasonTotal(String reason, long count, BigDecimal cost) {
    }
}
