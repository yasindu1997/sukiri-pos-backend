package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record RecipeLineRequest(
        @NotNull(message = "Ingredient is required") Long ingredientId,
        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Quantity must be greater than 0")
        @Digits(integer = 9, fraction = 3, message = "Up to 3 decimal places") BigDecimal quantity) {
}
