package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lk.acpt.sukiri_pos.entity.enums.DiscountReason;
import lk.acpt.sukiri_pos.entity.enums.DiscountType;
import lk.acpt.sukiri_pos.entity.enums.OrderItemStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderType;
import lk.acpt.sukiri_pos.entity.enums.PaymentMethod;

/** Full order with lines and backend-calculated totals. The frontend never recalculates them. */
public record OrderResponse(
        Long id,
        String orderNo,
        OrderType orderType,
        OrderStatus status,
        Long tableId,
        String tableNo,
        Long customerId,
        String customerName,
        String customerPhone,
        String deliveryAddress,
        List<Line> items,
        BigDecimal itemsSubtotal,
        DiscountType orderDiscountType,
        BigDecimal orderDiscountValue,
        BigDecimal orderDiscountAmount,
        DiscountReason discountReason,
        String discountNote,
        BigDecimal totalDiscount,
        BigDecimal netSales,
        BigDecimal serviceChargePercent,
        BigDecimal serviceChargeAmount,
        BigDecimal deliveryFee,
        BigDecimal vatPercent,
        BigDecimal vatAmount,
        BigDecimal grandTotal,
        int kotBatchCount,
        boolean hasUnsentItems,
        String createdByName,
        LocalDateTime createdAt,
        String paidByName,
        LocalDateTime paidAt,
        PaymentInfo payment,
        String cancelledByName,
        String cancelApprovedByName,
        LocalDateTime cancelledAt,
        String cancelReason) {

    public record Line(
            Long id,
            Long itemSizeId,
            String itemName,
            String sizeName,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal lineGross,
            DiscountType discountType,
            BigDecimal discountValue,
            BigDecimal discountAmount,
            DiscountReason discountReason,
            String discountNote,
            BigDecimal lineNet,
            String kitchenNote,
            Integer kotBatchNo,
            boolean sent,
            OrderItemStatus status,
            String removedReason) {
    }

    public record PaymentInfo(
            PaymentMethod method,
            BigDecimal amountDue,
            BigDecimal amountReceived,
            BigDecimal changeAmount,
            String cardReference,
            String receivedByName,
            LocalDateTime paidAt) {
    }
}
