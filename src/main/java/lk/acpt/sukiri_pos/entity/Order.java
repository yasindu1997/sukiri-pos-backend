package lk.acpt.sukiri_pos.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lk.acpt.sukiri_pos.entity.enums.DiscountReason;
import lk.acpt.sukiri_pos.entity.enums.DiscountType;
import lk.acpt.sukiri_pos.entity.enums.OrderItemStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A customer order. All amounts are recalculated by PricingService after every change;
 * the percentages used are snapshotted on the order (spec §3.12).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_orders_status_paid", columnList = "status, paid_at"),
        @Index(name = "idx_orders_created", columnList = "created_at") })
public class Order extends BaseEntity {

    @Column(name = "order_no", nullable = false, unique = true, length = 20)
    private String orderNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 20)
    private OrderType orderType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id")
    private RestaurantTable table;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "delivery_address", length = 255)
    private String deliveryAddress;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<OrderItem> items = new ArrayList<>();

    // ----- discount -----
    @Enumerated(EnumType.STRING)
    @Column(name = "order_discount_type", length = 10)
    private DiscountType orderDiscountType;

    @Column(name = "order_discount_value", precision = 12, scale = 2)
    private BigDecimal orderDiscountValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_reason", length = 30)
    private DiscountReason discountReason;

    @Column(name = "discount_note", length = 255)
    private String discountNote;

    /** Admin who approved a discount above the cashier limit (latest approval). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discount_approved_by")
    private User discountApprovedBy;

    // ----- calculated amounts -----
    @Column(name = "items_subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal itemsSubtotal = BigDecimal.ZERO;

    @Column(name = "order_discount_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal orderDiscountAmount = BigDecimal.ZERO;

    @Column(name = "net_sales", nullable = false, precision = 12, scale = 2)
    private BigDecimal netSales = BigDecimal.ZERO;

    @Column(name = "service_charge_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal serviceChargePercent = BigDecimal.ZERO;

    @Column(name = "service_charge_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal serviceChargeAmount = BigDecimal.ZERO;

    @Column(name = "delivery_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Column(name = "vat_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal vatPercent = BigDecimal.ZERO;

    @Column(name = "vat_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal vatAmount = BigDecimal.ZERO;

    @Column(name = "grand_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal grandTotal = BigDecimal.ZERO;

    @Column(name = "kot_batch_count", nullable = false)
    private int kotBatchCount;

    // ----- audit -----
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paid_by")
    private User paidBy;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelled_by")
    private User cancelledBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancel_approved_by")
    private User cancelApprovedBy;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancel_reason", length = 255)
    private String cancelReason;

    @OneToOne(mappedBy = "order", fetch = FetchType.LAZY)
    private Payment payment;

    @Version
    private Long version;

    public void addItem(OrderItem item) {
        item.setOrder(this);
        items.add(item);
    }

    public List<OrderItem> activeItems() {
        return items.stream().filter(i -> i.getStatus() == OrderItemStatus.ACTIVE).toList();
    }

    public boolean hasUnsentItems() {
        return activeItems().stream().anyMatch(i -> !i.isSent());
    }
}
