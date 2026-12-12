package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.acpt.sukiri_pos.entity.enums.Unit;

/** Stock quantity and average cost are not editable here: they change only through stock movements. */
public record IngredientRequest(
        @NotBlank(message = "Name is required") @Size(max = 100, message = "Name must be at most 100 characters") String name,
        @NotNull(message = "Unit is required") Unit unit,
        @NotNull(message = "Reorder level is required")
        @DecimalMin(value = "0.000", message = "Reorder level cannot be negative")
        @Digits(integer = 9, fraction = 3, message = "Up to 3 decimal places") BigDecimal reorderLevel,
        boolean active) {
}
