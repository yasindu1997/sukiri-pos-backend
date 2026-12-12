package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AddOrderItemRequest(
        @NotNull(message = "Item size is required") Long itemSizeId,
        @Min(value = 1, message = "Quantity must be at least 1") @Max(value = 999, message = "Quantity must be at most 999") int quantity,
        @Size(max = 255, message = "Kitchen note must be at most 255 characters") String kitchenNote) {
}
