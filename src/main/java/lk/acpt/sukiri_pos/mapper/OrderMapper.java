package lk.acpt.sukiri_pos.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.mapstruct.Mapper;

import lk.acpt.sukiri_pos.dto.response.KotResponse;
import lk.acpt.sukiri_pos.dto.response.OrderResponse;
import lk.acpt.sukiri_pos.dto.response.OrderSummaryResponse;
import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.OrderItem;
import lk.acpt.sukiri_pos.entity.Payment;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.entity.enums.OrderItemStatus;

/** Hand-written: the order response flattens many relations and adds computed flags. */
@Mapper
public interface OrderMapper {

    default OrderResponse toResponse(Order o) {
        List<OrderResponse.Line> lines = o.getItems().stream().map(this::toLine).toList();
        BigDecimal lineDiscounts = o.activeItems().stream()
                .map(OrderItem::getDiscountAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        Payment p = o.getPayment();
        OrderResponse.PaymentInfo payment = p == null ? null : new OrderResponse.PaymentInfo(
                p.getMethod(), p.getAmountDue(), p.getAmountReceived(), p.getChangeAmount(), p.getCardReference(),
                name(p.getReceivedBy()), p.getPaidAt());
        return new OrderResponse(
                o.getId(), o.getOrderNo(), o.getOrderType(), o.getStatus(),
                o.getTable() == null ? null : o.getTable().getId(),
                o.getTable() == null ? null : o.getTable().getTableNo(),
                o.getCustomer() == null ? null : o.getCustomer().getId(),
                o.getCustomer() == null ? null : o.getCustomer().getName(),
                o.getCustomer() == null ? null : o.getCustomer().getPhone(),
                o.getDeliveryAddress(),
                lines,
                o.getItemsSubtotal(),
                o.getOrderDiscountType(), o.getOrderDiscountValue(), o.getOrderDiscountAmount(),
                o.getDiscountReason(), o.getDiscountNote(),
                lineDiscounts.add(o.getOrderDiscountAmount()),
                o.getNetSales(),
                o.getServiceChargePercent(), o.getServiceChargeAmount(),
                o.getDeliveryFee(),
                o.getVatPercent(), o.getVatAmount(),
                o.getGrandTotal(),
                o.getKotBatchCount(),
                o.hasUnsentItems(),
                name(o.getCreatedBy()), o.getCreatedAt(),
                name(o.getPaidBy()), o.getPaidAt(),
                payment,
                name(o.getCancelledBy()), name(o.getCancelApprovedBy()), o.getCancelledAt(), o.getCancelReason());
    }

    default OrderResponse.Line toLine(OrderItem i) {
        return new OrderResponse.Line(i.getId(), i.getItemSize().getId(), i.getItemNameSnapshot(),
                i.getSizeNameSnapshot(), i.getUnitPrice(), i.getQuantity(), i.getLineGross(),
                i.getDiscountType(), i.getDiscountValue(), i.getDiscountAmount(), i.getDiscountReason(),
                i.getDiscountNote(), i.getLineNet(), i.getKitchenNote(), i.getKotBatchNo(), i.isSent(),
                i.getStatus(), i.getRemovedReason());
    }

    default OrderSummaryResponse toSummary(Order o) {
        int itemCount = o.getItems().stream()
                .filter(i -> i.getStatus() == OrderItemStatus.ACTIVE)
                .mapToInt(OrderItem::getQuantity).sum();
        return new OrderSummaryResponse(o.getId(), o.getOrderNo(), o.getOrderType(), o.getStatus(),
                o.getTable() == null ? null : o.getTable().getTableNo(),
                o.getCustomer() == null ? null : o.getCustomer().getName(),
                o.getCustomer() == null ? null : o.getCustomer().getPhone(),
                itemCount, o.getGrandTotal(), name(o.getCreatedBy()), o.getCreatedAt(), o.getPaidAt());
    }

    default KotResponse toKot(Order o, int batchNo, String userName) {
        List<KotResponse.Line> lines = o.activeItems().stream()
                .filter(i -> i.getKotBatchNo() != null && i.getKotBatchNo() == batchNo)
                .map(i -> new KotResponse.Line(i.getQuantity(), i.getItemNameSnapshot(), i.getSizeNameSnapshot(),
                        i.getKitchenNote()))
                .toList();
        return new KotResponse(o.getId(), o.getOrderNo(), batchNo, batchNo > 1, o.getOrderType(),
                o.getTable() == null ? null : o.getTable().getTableNo(),
                o.getCustomer() == null ? null : o.getCustomer().getName(),
                userName, LocalDateTime.now(), lines);
    }

    private static String name(User u) {
        return u == null ? null : u.getFullName();
    }
}
