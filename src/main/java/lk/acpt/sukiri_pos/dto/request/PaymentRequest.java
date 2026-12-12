package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.acpt.sukiri_pos.entity.enums.PaymentMethod;

/** Cash needs the amount received (≥ grand total); card may carry a reference. */
public record PaymentRequest(
        @NotNull(message = "Payment method is required") PaymentMethod method,
        @DecimalMin(value = "0.00", message = "Amount cannot be negative")
        @Digits(integer = 10, fraction = 2, message = "Up to 2 decimal places") BigDecimal amountReceived,
        @Size(max = 30, message = "Card reference must be at most 30 characters") String cardReference) {
}
