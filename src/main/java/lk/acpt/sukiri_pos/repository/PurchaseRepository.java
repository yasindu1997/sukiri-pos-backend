package lk.acpt.sukiri_pos.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lk.acpt.sukiri_pos.entity.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    @EntityGraph(attributePaths = { "supplier", "createdBy" })
    @Query("""
            select p from Purchase p
            where p.purchaseDate between :from and :to
              and (:supplierId is null or p.supplier.id = :supplierId)
            """)
    Page<Purchase> search(@Param("from") LocalDate from, @Param("to") LocalDate to,
            @Param("supplierId") Long supplierId, Pageable pageable);

    @EntityGraph(attributePaths = { "supplier", "createdBy", "lines", "lines.ingredient" })
    @Query("select p from Purchase p where p.purchaseDate between :from and :to order by p.purchaseDate")
    List<Purchase> findWithLinesBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
