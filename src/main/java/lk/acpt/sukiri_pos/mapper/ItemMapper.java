package lk.acpt.sukiri_pos.mapper;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.mapstruct.Mapper;

import lk.acpt.sukiri_pos.dto.response.ItemResponse;
import lk.acpt.sukiri_pos.dto.response.PosMenuResponse;
import lk.acpt.sukiri_pos.entity.Item;
import lk.acpt.sukiri_pos.entity.ItemSize;
import lk.acpt.sukiri_pos.entity.RecipeLine;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lk.acpt.sukiri_pos.util.RecipeCalculator;

/** Hand-written mapping: sizes carry computed cost, margin and availability. */
@Mapper
public interface ItemMapper {

    default ItemResponse toResponse(Item item, boolean includeCost) {
        List<ItemResponse.Size> sizes = item.getSizes().stream()
                .sorted(Comparator.comparing(ItemSize::isActive).reversed().thenComparing(ItemSize::getId))
                .map(s -> toSize(item, s, includeCost))
                .toList();
        return new ItemResponse(item.getId(), item.getCategory().getId(), item.getCategory().getName(),
                item.getName(), item.getDescription(), item.getImageUrl(), item.isActive(), sizes);
    }

    default ItemResponse.Size toSize(Item item, ItemSize s, boolean includeCost) {
        BigDecimal cost = RecipeCalculator.unitCost(s);
        String reason = unavailableReason(item, s);
        List<ItemResponse.RecipeLine> recipe = s.getRecipeLines().stream()
                .sorted(Comparator.comparing(l -> l.getIngredient().getName()))
                .map(l -> toRecipeLine(l, includeCost))
                .toList();
        boolean hasRecipe = !s.getRecipeLines().isEmpty();
        return new ItemResponse.Size(s.getId(), s.getName(), s.getSellingPrice(), s.isActive(),
                includeCost ? cost : null,
                includeCost && hasRecipe ? RecipeCalculator.marginPercent(s.getSellingPrice(), cost) : null,
                reason == null, reason, recipe);
    }

    default ItemResponse.RecipeLine toRecipeLine(RecipeLine l, boolean includeCost) {
        return new ItemResponse.RecipeLine(l.getId(), l.getIngredient().getId(), l.getIngredient().getName(),
                l.getIngredient().getUnit(), l.getQuantity(),
                includeCost ? MoneyUtils.scale(l.getQuantity().multiply(l.getIngredient().getAvgCost())) : null);
    }

    default PosMenuResponse.Size toPosSize(Item item, ItemSize s) {
        String reason = unavailableReason(item, s);
        return new PosMenuResponse.Size(s.getId(), s.getName(), s.getSellingPrice(), reason == null, reason);
    }

    /** Full availability rule (spec FR-2.6), including active flags. */
    default String unavailableReason(Item item, ItemSize s) {
        if (!s.isActive() || !item.isActive() || !item.getCategory().isActive()) {
            return "Inactive";
        }
        return RecipeCalculator.unavailableReason(s);
    }
}
