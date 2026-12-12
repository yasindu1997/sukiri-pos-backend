package lk.acpt.sukiri_pos.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.springframework.data.domain.Pageable;

import lk.acpt.sukiri_pos.dto.common.PageResponse;
import lk.acpt.sukiri_pos.dto.request.StockAdjustmentRequest;
import lk.acpt.sukiri_pos.dto.request.WastageRequest;
import lk.acpt.sukiri_pos.dto.response.StockMovementResponse;
import lk.acpt.sukiri_pos.dto.response.WastageResponse;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.entity.enums.WastageReason;

/**
 * The only place where ingredient stock quantity and average cost change (spec FR-3.3 to FR-3.8).
 * Every change writes a stock_movements row under a pessimistic row lock.
 */
public interface StockService {

    // ---------- API use cases ----------

    WastageResponse recordWastage(WastageRequest request);

    StockMovementResponse adjust(StockAdjustmentRequest request);

    PageResponse<StockMovementResponse> movements(Long ingredientId, LocalDate from, LocalDate to, Pageable pageable);

    // ---------- Internal operations used by other services ----------

    /** PURCHASE: adds stock and recalculates the weighted average cost. */
    void receive(Long ingredientId, BigDecimal quantity, BigDecimal unitPrice, Long purchaseId, String note, User user);

    /**
     * SALE: removes the required quantities (ingredient id → qty).
     * Checks every ingredient first and throws InsufficientStockException naming the first short one,
     * unless {@code allowNegative} is true.
     */
    void consume(Map<Long, BigDecimal> requirements, Long orderId, String note, boolean allowNegative, User user);

    /** SALE_RETURN: puts quantities back (removed line, cancelled/voided order). */
    void returnToStock(Map<Long, BigDecimal> quantities, Long orderId, String note, User user);

    /** WASTAGE for food already prepared (removed line, cancelled/voided order): stock is already deducted. */
    void recordPreparedWastage(Map<Long, BigDecimal> quantities, Long orderId, String note, User user);

    /** Records wastage of on-hand stock (deducts it). */
    void waste(Long ingredientId, BigDecimal quantity, WastageReason reason, String note, Long orderId, User user);
}
