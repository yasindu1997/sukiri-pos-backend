package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Physical count result; the difference is booked as an ADJUSTMENT movement (spec FR-3.7). */
public record StockAdjustmentRequest(
        @NotNull(message = "Ingredient is required") Long ingredientId,
        @NotNull(message = "Counted quantity is required")
        @DecimalMin(value = "0.000", message = "Counted quantity cannot be negative")
        @Digits(integer = 9, fraction = 3, message = "Up to 3 decimal places") BigDecimal countedQty,
        @NotBlank(message = "A note is required for stock adjustments")
        @Size(max = 255, message = "Note must be at most 255 characters") String note) {
}
