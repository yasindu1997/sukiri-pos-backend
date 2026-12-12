package lk.acpt.sukiri_pos.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A sellable size of an item (e.g. Full, Half) with its own price and recipe. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "item_sizes", uniqueConstraints = @UniqueConstraint(name = "uk_size_item_name",
        columnNames = { "item_id", "name" }))
public class ItemSize extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(nullable = false, length = 30)
    private String name;

    @Column(name = "selling_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "itemSize", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeLine> recipeLines = new ArrayList<>();

    public void addRecipeLine(RecipeLine line) {
        line.setItemSize(this);
        recipeLines.add(line);
    }
}
