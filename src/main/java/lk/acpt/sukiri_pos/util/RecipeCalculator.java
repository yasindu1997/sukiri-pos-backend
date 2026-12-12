package lk.acpt.sukiri_pos.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.entity.ItemSize;
import lk.acpt.sukiri_pos.entity.RecipeLine;

/** Recipe-based cost and availability rules (spec FR-2.5, FR-2.6). */
public final class RecipeCalculator {

    private RecipeCalculator() {
    }

    /** Unit cost = Σ (recipe quantity × ingredient average cost), 2 dp. */
    public static BigDecimal unitCost(ItemSize size) {
        BigDecimal total = BigDecimal.ZERO;
        for (RecipeLine line : size.getRecipeLines()) {
            total = total.add(line.getQuantity().multiply(line.getIngredient().getAvgCost()));
        }
        return MoneyUtils.scale(total);
    }

    /** Margin % = (price − cost) ÷ price × 100, or null when price is zero. */
    public static BigDecimal marginPercent(BigDecimal sellingPrice, BigDecimal unitCost) {
        return MoneyUtils.percentage(sellingPrice.subtract(unitCost), sellingPrice);
    }

    /** First ingredient that does not have enough stock for one unit, if any. */
    public static Optional<Ingredient> firstShortIngredient(ItemSize size) {
        return size.getRecipeLines().stream()
                .filter(l -> l.getIngredient().getStockQty().compareTo(l.getQuantity()) < 0)
                .map(RecipeLine::getIngredient)
                .findFirst();
    }

    /**
     * Why a size cannot be sold right now, or {@code null} when it is available.
     * Assumes the size, item and category active flags were already checked by the caller.
     */
    public static String unavailableReason(ItemSize size) {
        if (size.getRecipeLines().isEmpty()) {
            return "No recipe";
        }
        return firstShortIngredient(size).map(i -> "Out of " + i.getName().toLowerCase()).orElse(null);
    }

    /** Ingredient id → total quantity needed for {@code quantity} units of the size. */
    public static Map<Long, BigDecimal> requirements(ItemSize size, int quantity) {
        Map<Long, BigDecimal> result = new LinkedHashMap<>();
        BigDecimal q = BigDecimal.valueOf(quantity);
        for (RecipeLine line : size.getRecipeLines()) {
            result.merge(line.getIngredient().getId(),
                    line.getQuantity().multiply(q).setScale(3, RoundingMode.HALF_UP), BigDecimal::add);
        }
        return result;
    }
}
