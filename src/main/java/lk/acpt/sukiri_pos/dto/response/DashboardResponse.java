package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lk.acpt.sukiri_pos.entity.enums.StockStatus;
import lk.acpt.sukiri_pos.entity.enums.Unit;

/**
 * Role-specific dashboard (spec §3.11). Admin-only fields (sales, profit, top items, trend)
 * are null for cashiers; "my" fields describe the logged-in user's own sales today.
 */
public record DashboardResponse(
        String role,
        long openOrders,
        long lowStockCount,
        List<LowStockItem> lowStockTop,
        long myOrdersToday,
        BigDecimal myCollectedToday,
        BigDecimal todayNetSales,
        BigDecimal todayGrossProfit,
        BigDecimal todayMarginPercent,
        Long todayPaidOrders,
        List<TopItem> topItemsToday,
        List<DayPoint> last7Days) {

    public record LowStockItem(Long id, String name, Unit unit, BigDecimal stockQty, BigDecimal reorderLevel,
            StockStatus status) {
    }

    public record TopItem(String itemName, String sizeName, long quantity, BigDecimal netSales) {
    }

    public record DayPoint(LocalDate date, String label, BigDecimal netSales, BigDecimal grossProfit) {
    }
}
