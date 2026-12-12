package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Item with its sizes. Sizes with an id are updated; without an id they are created.
 * Existing sizes missing from the list are deactivated (never deleted: orders reference them).
 */
public record ItemRequest(
        @NotNull(message = "Category is required") Long categoryId,
        @NotBlank(message = "Name is required") @Size(max = 100, message = "Name must be at most 100 characters") String name,
        @Size(max = 500, message = "Description must be at most 500 characters") String description,
        @Size(max = 500, message = "Image URL must be at most 500 characters") String imageUrl,
        boolean active,
        @NotEmpty(message = "Add at least one size") @Valid List<SizeRequest> sizes) {

    public record SizeRequest(
            Long id,
            @NotBlank(message = "Size name is required") @Size(max = 30, message = "Size name must be at most 30 characters") String name,
            @NotNull(message = "Price is required")
            @DecimalMin(value = "0.01", message = "Price must be greater than Rs. 0.00")
            @Digits(integer = 10, fraction = 2, message = "Up to 2 decimal places") BigDecimal sellingPrice,
            boolean active) {
    }
}
