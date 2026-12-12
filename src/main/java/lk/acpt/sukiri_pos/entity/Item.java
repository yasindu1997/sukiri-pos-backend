package lk.acpt.sukiri_pos.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Menu item (e.g. Chicken Kottu). Sold in one or more sizes. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "items", uniqueConstraints = @UniqueConstraint(name = "uk_item_category_name",
        columnNames = { "category_id", "name" }))
public class Item extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(nullable = false)
    private boolean active = true;

    /** Sizes are never deleted once created (orders reference them); they are deactivated instead. */
    @OneToMany(mappedBy = "item", cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @OrderBy("id ASC")
    private List<ItemSize> sizes = new ArrayList<>();

    public void addSize(ItemSize size) {
        size.setItem(this);
        sizes.add(size);
    }
}
