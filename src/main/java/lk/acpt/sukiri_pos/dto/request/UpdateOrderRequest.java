package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;

/** Changes the details of an open order. A null customerId means walk-in. */
public record UpdateOrderRequest(
        Long tableId,
        Long customerId,
        @Size(max = 255, message = "Address must be at most 255 characters") String deliveryAddress,
        @DecimalMin(value = "0.00", message = "Delivery fee cannot be negative")
        @Digits(integer = 10, fraction = 2) BigDecimal deliveryFee) {
}
