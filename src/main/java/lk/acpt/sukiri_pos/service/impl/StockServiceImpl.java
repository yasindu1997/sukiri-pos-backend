package lk.acpt.sukiri_pos.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.common.PageResponse;
import lk.acpt.sukiri_pos.dto.request.StockAdjustmentRequest;
import lk.acpt.sukiri_pos.dto.request.WastageRequest;
import lk.acpt.sukiri_pos.dto.response.StockMovementResponse;
import lk.acpt.sukiri_pos.dto.response.WastageResponse;
import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.entity.StockMovement;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.entity.WastageRecord;
import lk.acpt.sukiri_pos.entity.enums.MovementType;
import lk.acpt.sukiri_pos.entity.enums.WastageReason;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.exception.InsufficientStockException;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.mapper.StockMapper;
import lk.acpt.sukiri_pos.repository.IngredientRepository;
import lk.acpt.sukiri_pos.repository.StockMovementRepository;
import lk.acpt.sukiri_pos.repository.WastageRecordRepository;
import lk.acpt.sukiri_pos.service.StockService;
import lk.acpt.sukiri_pos.service.UserService;
import lk.acpt.sukiri_pos.util.DateRangeUtils;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private static final int COST_SCALE = 4;

    private final IngredientRepository ingredientRepository;
    private final StockMovementRepository movementRepository;
    private final WastageRecordRepository wastageRepository;
    private final UserService userService;
    private final StockMapper stockMapper;

    // ---------- API use cases ----------

    @Override
    @Transactional
    public WastageResponse recordWastage(WastageRequest request) {
        User user = userService.currentUserEntity();
        Ingredient ingredient = lock(request.ingredientId());
        if (request.quantity().compareTo(ingredient.getStockQty()) > 0) {
            throw BusinessValidationException.field("quantity", String.format(
                    "Cannot waste more than the %s %s in stock",
                    ingredient.getStockQty().stripTrailingZeros().toPlainString(), ingredient.getUnit()));
        }
        WastageRecord record = wasteInternal(ingredient, request.quantity(), request.reason(),
                request.note(), null, user, true);
        return stockMapper.toResponse(record);
    }

    @Override
    @Transactional
    public StockMovementResponse adjust(StockAdjustmentRequest request) {
        User user = userService.currentUserEntity();
        Ingredient ingredient = lock(request.ingredientId());
        BigDecimal counted = MoneyUtils.scaleQty(request.countedQty());
        BigDecimal diff = counted.subtract(ingredient.getStockQty());
        if (diff.signum() == 0) {
            throw BusinessValidationException.field("countedQty", "Counted quantity equals the current stock");
        }
        ingredient.setStockQty(counted);
        StockMovement movement = movement(ingredient, MovementType.ADJUSTMENT, diff, ingredient.getAvgCost(),
                StockMovement.REF_ADJUSTMENT, null, request.note().trim(), user);
        return stockMapper.toResponse(movement);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StockMovementResponse> movements(Long ingredientId, LocalDate from, LocalDate to,
            Pageable pageable) {
        if (!ingredientRepository.existsById(ingredientId)) {
            throw new ResourceNotFoundException("Ingredient", ingredientId);
        }
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(30) : from;
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return PageResponse.of(movementRepository.findByIngredientIdAndCreatedAtBetween(ingredientId,
                DateRangeUtils.startOf(start), DateRangeUtils.endOf(end), sorted), stockMapper::toResponse);
    }

    // ---------- Internal operations ----------

    @Override
    @Transactional
    public void receive(Long ingredientId, BigDecimal quantity, BigDecimal unitPrice, Long purchaseId, String note,
            User user) {
        Ingredient ingredient = lock(ingredientId);
        BigDecimal current = ingredient.getStockQty();
        BigDecimal newAvg;
        if (current.signum() <= 0) {
            newAvg = unitPrice;
        } else {
            // (current qty × current avg + purchase qty × unit price) ÷ (current qty + purchase qty)
            newAvg = current.multiply(ingredient.getAvgCost()).add(quantity.multiply(unitPrice))
                    .divide(current.add(quantity), COST_SCALE, RoundingMode.HALF_UP);
        }
        ingredient.setAvgCost(newAvg.setScale(COST_SCALE, RoundingMode.HALF_UP));
        ingredient.setStockQty(MoneyUtils.scaleQty(current.add(quantity)));
        movement(ingredient, MovementType.PURCHASE, quantity, unitPrice, StockMovement.REF_PURCHASE, purchaseId,
                note, user);
    }

    @Override
    @Transactional
    public void consume(Map<Long, BigDecimal> requirements, Long orderId, String note, boolean allowNegative,
            User user) {
        Map<Long, Ingredient> locked = lockAll(requirements);
        if (!allowNegative) {
            for (Ingredient ing : locked.values()) {
                BigDecimal needed = requirements.get(ing.getId());
                if (ing.getStockQty().compareTo(needed) < 0) {
                    throw new InsufficientStockException(String.format(
                            "Not enough %s in stock: need %s %s, have %s %s",
                            ing.getName(), needed.stripTrailingZeros().toPlainString(), ing.getUnit(),
                            ing.getStockQty().stripTrailingZeros().toPlainString(), ing.getUnit()));
                }
            }
        }
        for (Ingredient ing : locked.values()) {
            BigDecimal qty = requirements.get(ing.getId());
            ing.setStockQty(MoneyUtils.scaleQty(ing.getStockQty().subtract(qty)));
            movement(ing, MovementType.SALE, qty.negate(), ing.getAvgCost(), StockMovement.REF_ORDER, orderId, note,
                    user);
        }
    }

    @Override
    @Transactional
    public void returnToStock(Map<Long, BigDecimal> quantities, Long orderId, String note, User user) {
        for (Ingredient ing : lockAll(quantities).values()) {
            BigDecimal qty = quantities.get(ing.getId());
            ing.setStockQty(MoneyUtils.scaleQty(ing.getStockQty().add(qty)));
            movement(ing, MovementType.SALE_RETURN, qty, ing.getAvgCost(), StockMovement.REF_ORDER, orderId, note,
                    user);
        }
    }

    @Override
    @Transactional
    public void recordPreparedWastage(Map<Long, BigDecimal> quantities, Long orderId, String note, User user) {
        for (Ingredient ing : lockAll(quantities).values()) {
            wasteInternal(ing, quantities.get(ing.getId()), WastageReason.OTHER, note, orderId, user, false);
        }
    }

    @Override
    @Transactional
    public void waste(Long ingredientId, BigDecimal quantity, WastageReason reason, String note, Long orderId,
            User user) {
        wasteInternal(lock(ingredientId), quantity, reason, note, orderId, user, true);
    }

    // ---------- helpers ----------

    /**
     * @param deductStock true for on-hand stock; false when the stock was already deducted by a SALE
     *                    (prepared food that was not sold), so only the cost is recorded.
     */
    private WastageRecord wasteInternal(Ingredient ingredient, BigDecimal quantity, WastageReason reason, String note,
            Long orderId, User user, boolean deductStock) {
        BigDecimal qty = MoneyUtils.scaleQty(quantity);
        WastageRecord record = new WastageRecord();
        record.setIngredient(ingredient);
        record.setQuantity(qty);
        record.setUnitCost(ingredient.getAvgCost());
        record.setTotalCost(MoneyUtils.scale(qty.multiply(ingredient.getAvgCost())));
        record.setReason(reason);
        record.setNote(note == null ? null : note.trim());
        record.setOrderId(orderId);
        record.setCreatedBy(user);
        wastageRepository.save(record);
        if (deductStock) {
            ingredient.setStockQty(MoneyUtils.scaleQty(ingredient.getStockQty().subtract(qty)));
            movement(ingredient, MovementType.WASTAGE, qty.negate(), ingredient.getAvgCost(),
                    StockMovement.REF_WASTAGE, record.getId(), record.getNote(), user);
        }
        return record;
    }

    private StockMovement movement(Ingredient ingredient, MovementType type, BigDecimal quantity, BigDecimal unitCost,
            String refType, Long refId, String note, User user) {
        StockMovement m = new StockMovement();
        m.setIngredient(ingredient);
        m.setType(type);
        m.setQuantity(MoneyUtils.scaleQty(quantity));
        m.setUnitCost(unitCost.setScale(COST_SCALE, RoundingMode.HALF_UP));
        m.setBalanceAfter(ingredient.getStockQty());
        m.setReferenceType(refType);
        m.setReferenceId(refId);
        m.setNote(note);
        m.setCreatedBy(user);
        return movementRepository.save(m);
    }

    private Ingredient lock(Long id) {
        return ingredientRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient", id));
    }

    /** Locks all ingredients in id order; result keeps that order. */
    private Map<Long, Ingredient> lockAll(Map<Long, BigDecimal> quantities) {
        if (quantities.isEmpty()) {
            return Map.of();
        }
        List<Ingredient> list = ingredientRepository.findAllByIdForUpdate(quantities.keySet());
        if (list.size() != quantities.size()) {
            throw new ResourceNotFoundException("One or more ingredients no longer exist");
        }
        return list.stream().collect(Collectors.toMap(Ingredient::getId, Function.identity(),
                (a, b) -> a, java.util.LinkedHashMap::new));
    }
}
