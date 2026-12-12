package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/**
 * Goods received. Each line gives the quantity (in the ingredient's unit) and the line total in Rs.;
 * the per-unit price is derived (avoids entering tiny per-gram prices).
 */
public record PurchaseRequest(
        @NotNull(message = "Supplier is required") Long supplierId,
        @NotNull(message = "Purchase date is required")
        @PastOrPresent(message = "Purchase date cannot be in the future") LocalDate purchaseDate,
        @Size(max = 50, message = "Invoice number must be at most 50 characters") String invoiceNo,
        @NotEmpty(message = "Add at least one line") @Valid List<Line> lines) {

    public record Line(
            @NotNull(message = "Ingredient is required") Long ingredientId,
            @NotNull(message = "Quantity is required")
            @DecimalMin(value = "0.001", message = "Quantity must be greater than 0")
            @Digits(integer = 9, fraction = 3, message = "Up to 3 decimal places") BigDecimal quantity,
            @NotNull(message = "Line total is required")
            @DecimalMin(value = "0.01", message = "Line total must be greater than Rs. 0.00")
            @Digits(integer = 10, fraction = 2, message = "Up to 2 decimal places") BigDecimal lineTotal) {
    }
}
