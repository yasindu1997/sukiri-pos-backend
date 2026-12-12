package lk.acpt.sukiri_pos.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lk.acpt.sukiri_pos.entity.WastageRecord;

public interface WastageRecordRepository extends JpaRepository<WastageRecord, Long> {

    @EntityGraph(attributePaths = { "ingredient", "createdBy" })
    List<WastageRecord> findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
            LocalDateTime from, LocalDateTime to);

    @Query("""
            select coalesce(sum(w.totalCost), 0) from WastageRecord w
            where w.createdAt >= :from and w.createdAt < :to
            """)
    BigDecimal sumCostBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
