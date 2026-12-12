package lk.acpt.sukiri_pos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import lk.acpt.sukiri_pos.entity.ItemSize;

public interface ItemSizeRepository extends JpaRepository<ItemSize, Long> {

    /** Every sellable size (active size, item and category) with its recipe, for availability checks. */
    @EntityGraph(attributePaths = { "item", "item.category" })
    @Query("""
            select s from ItemSize s
            where s.active = true and s.item.active = true and s.item.category.active = true
            """)
    List<ItemSize> findAllSellable();
}
