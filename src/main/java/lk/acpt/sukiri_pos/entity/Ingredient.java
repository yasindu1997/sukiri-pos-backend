package lk.acpt.sukiri_pos.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lk.acpt.sukiri_pos.entity.enums.StockStatus;
import lk.acpt.sukiri_pos.entity.enums.Unit;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Raw ingredient. {@code stockQty} and {@code avgCost} change only through StockService
 * (stock movements). Average cost keeps 4 decimals because per-gram costs are small.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ingredients")
public class Ingredient extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Unit unit;

    @Column(name = "stock_qty", nullable = false, precision = 12, scale = 3)
    private BigDecimal stockQty = BigDecimal.ZERO;

    @Column(name = "reorder_level", nullable = false, precision = 12, scale = 3)
    private BigDecimal reorderLevel = BigDecimal.ZERO;

    @Column(name = "avg_cost", nullable = false, precision = 14, scale = 4)
    private BigDecimal avgCost = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean active = true;

    @Version
    private Long version;

    public StockStatus getStatus() {
        return StockStatus.of(stockQty, reorderLevel);
    }
}
