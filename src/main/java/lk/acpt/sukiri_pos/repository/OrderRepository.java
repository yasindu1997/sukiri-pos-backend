package lk.acpt.sukiri_pos.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.enums.OrderStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderType;

public interface OrderRepository extends JpaRepository<Order, Long> {

    boolean existsByTableIdAndStatus(Long tableId, OrderStatus status);

    boolean existsByTableIdAndStatusAndIdNot(Long tableId, OrderStatus status, Long id);

    @EntityGraph(attributePaths = { "table", "customer", "createdBy" })
    List<Order> findByStatusOrderByCreatedAtAsc(OrderStatus status);

    @EntityGraph(attributePaths = { "table", "customer", "createdBy" })
    @Query("""
            select o from Order o left join o.customer c
            where o.createdAt >= :from and o.createdAt < :to
              and (:status is null or o.status = :status)
              and (:type is null or o.orderType = :type)
              and (:cashierId is null or o.createdBy.id = :cashierId)
              and (:phone is null or c.phone like concat('%', :phone, '%'))
              and (:orderNo is null or o.orderNo like concat('%', :orderNo, '%'))
            """)
    Page<Order> search(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to,
            @Param("status") OrderStatus status, @Param("type") OrderType type,
            @Param("cashierId") Long cashierId, @Param("phone") String phone,
            @Param("orderNo") String orderNo, Pageable pageable);

    @EntityGraph(attributePaths = { "createdBy" })
    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    /** Orders paid in a period, for reports (items loaded in batches). */
    @EntityGraph(attributePaths = { "createdBy", "payment" })
    @Query("""
            select o from Order o
            where o.status = lk.acpt.sukiri_pos.entity.enums.OrderStatus.PAID
              and o.paidAt >= :from and o.paidAt < :to
            """)
    List<Order> findPaidBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    /** Cancelled or voided orders in a period (by cancel time), for the report's exception list. */
    @EntityGraph(attributePaths = { "cancelApprovedBy" })
    @Query("""
            select o from Order o
            where o.status in (lk.acpt.sukiri_pos.entity.enums.OrderStatus.CANCELLED,
                               lk.acpt.sukiri_pos.entity.enums.OrderStatus.VOIDED)
              and o.cancelledAt >= :from and o.cancelledAt < :to
            order by o.cancelledAt
            """)
    List<Order> findCancelledBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
