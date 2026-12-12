package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Revenue and profit report for a day, week (Mon–Sun) or month (spec §3.10.2).
 * Only PAID orders count; margin percentages are null when net sales are zero (shown as "—").
 */
public record SalesReportResponse(
        String period,
        LocalDate from,
        LocalDate to,
        String label,
        Summary summary,
        Comparison comparison,
        List<Bucket> breakdown,
        List<Split> byOrderType,
        List<Split> byPaymentMethod,
        List<ItemRow> items,
        List<CategoryRow> categories,
        List<CashierRow> cashiers,
        long cancelledCount,
        BigDecimal cancelledValue,
        List<CancelledRow> cancelled) {

    public record Summary(
            long paidOrders,
            BigDecimal grossSales,
            BigDecimal discounts,
            BigDecimal netSales,
            BigDecimal cogs,
            BigDecimal grossProfit,
            BigDecimal marginPercent,
            BigDecimal wastageCost,
            BigDecimal profitAfterWastage,
            BigDecimal serviceCharge,
            BigDecimal vat,
            BigDecimal deliveryFees,
            BigDecimal totalCollected,
            BigDecimal avgOrderValue) {
    }

    public record Comparison(
            String previousLabel,
            BigDecimal previousNetSales,
            BigDecimal previousGrossProfit,
            BigDecimal netSalesChange,
            BigDecimal netSalesChangePercent,
            BigDecimal grossProfitChange,
            BigDecimal grossProfitChangePercent) {
    }

    public record Bucket(String label, long orders, BigDecimal netSales, BigDecimal cogs, BigDecimal grossProfit,
            BigDecimal marginPercent) {
    }

    public record Split(String key, long orders, BigDecimal netSales, BigDecimal totalCollected) {
    }

    public record ItemRow(String itemName, String sizeName, String categoryName, long quantity, BigDecimal netSales,
            BigDecimal cogs, BigDecimal grossProfit, BigDecimal marginPercent) {
    }

    public record CategoryRow(String categoryName, long quantity, BigDecimal netSales, BigDecimal cogs,
            BigDecimal grossProfit, BigDecimal marginPercent) {
    }

    public record CashierRow(String cashierName, long orders, BigDecimal netSales, BigDecimal discounts) {
    }

    public record CancelledRow(String orderNo, String status, BigDecimal value, String reason, String approvedBy,
            LocalDateTime at) {
    }
}
