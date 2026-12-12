package lk.acpt.sukiri_pos.entity.enums;

import java.math.BigDecimal;

/** Derived ingredient stock status (spec FR-3.9). Not stored. */
public enum StockStatus {
    OK,
    LOW,
    OUT;

    public static StockStatus of(BigDecimal qty, BigDecimal reorderLevel) {
        if (qty.signum() <= 0) {
            return OUT;
        }
        return qty.compareTo(reorderLevel) <= 0 ? LOW : OK;
    }
}
