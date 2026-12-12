package lk.acpt.sukiri_pos.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lk.acpt.sukiri_pos.entity.enums.DiscountReason;
import lk.acpt.sukiri_pos.entity.enums.DiscountType;
import lk.acpt.sukiri_pos.entity.enums.OrderItemStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * An order line. Names, unit price and (at kitchen time) unit cost are snapshots,
 * so later menu or cost changes never alter past orders or reports (spec FR-6.9).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "order_items", indexes = @Index(name = "idx_order_items_order", columnList = "order_id"))
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_size_id", nullable = false)
    private ItemSize itemSize;

    @Column(name = "item_name_snapshot", nullable = false, length = 100)
    private String itemNameSnapshot;

    @Column(name = "size_name_snapshot", nullable = false, length = 30)
    private String sizeNameSnapshot;

    @Column(name = "category_name_snapshot", nullable = false, length = 50)
    private String categoryNameSnapshot;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    /** Recipe cost per unit, captured when the line is sent to the kitchen. */
    @Column(name = "unit_cost", precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "line_gross", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineGross = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", length = 10)
    private DiscountType discountType;

    @Column(name = "discount_value", precision = 12, scale = 2)
    private BigDecimal discountValue;

    @Column(name = "discount_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_reason", length = 30)
    private DiscountReason discountReason;

    @Column(name = "discount_note", length = 255)
    private String discountNote;

    @Column(name = "line_net", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineNet = BigDecimal.ZERO;

    @Column(name = "kitchen_note", length = 255)
    private String kitchenNote;

    /** KOT batch the line was sent in; null = not yet sent to the kitchen. */
    @Column(name = "kot_batch_no")
    private Integer kotBatchNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private OrderItemStatus status = OrderItemStatus.ACTIVE;

    @Column(name = "removed_reason", length = 255)
    private String removedReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "removed_approved_by")
    private User removedApprovedBy;

    public boolean isSent() {
        return kotBatchNo != null;
    }

    public boolean hasDiscount() {
        return discountType != null;
    }
}
