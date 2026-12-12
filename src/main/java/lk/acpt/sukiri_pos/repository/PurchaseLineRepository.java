package lk.acpt.sukiri_pos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import lk.acpt.sukiri_pos.entity.PurchaseLine;

public interface PurchaseLineRepository extends JpaRepository<PurchaseLine, Long> {

    /** Latest purchase line per ingredient (for "last purchase" columns in the low-stock report). */
    @Query("""
            select pl from PurchaseLine pl
            join fetch pl.purchase p join fetch p.supplier
            where pl.id in (
                select max(pl2.id) from PurchaseLine pl2 group by pl2.ingredient.id)
            """)
    List<PurchaseLine> findLatestPerIngredient();
}
