package lk.acpt.sukiri_pos.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import lk.acpt.sukiri_pos.entity.StockMovement;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    @EntityGraph(attributePaths = { "createdBy" })
    Page<StockMovement> findByIngredientIdAndCreatedAtBetween(Long ingredientId, LocalDateTime from,
            LocalDateTime to, Pageable pageable);
}
