package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.acpt.sukiri_pos.entity.enums.OrderType;

/** Dine-in needs a table; delivery needs a customer and an address (spec §3.6.1). */
public record CreateOrderRequest(
        @NotNull(message = "Order type is required") OrderType orderType,
        Long tableId,
        Long customerId,
        @Size(max = 255, message = "Address must be at most 255 characters") String deliveryAddress,
        @DecimalMin(value = "0.00", message = "Delivery fee cannot be negative")
        @Digits(integer = 10, fraction = 2) BigDecimal deliveryFee) {
}
