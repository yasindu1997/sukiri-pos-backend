package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import lk.acpt.sukiri_pos.entity.enums.DiscountReason;
import lk.acpt.sukiri_pos.entity.enums.DiscountType;

/** A null type (or a zero value) removes the discount. */
public record DiscountRequest(
        DiscountType type,
        @DecimalMin(value = "0.00", message = "Discount cannot be negative")
        @Digits(integer = 10, fraction = 2, message = "Up to 2 decimal places") BigDecimal value,
        DiscountReason reason,
        @Size(max = 255, message = "Note must be at most 255 characters") String note,
        ApprovalRequest approval) {

    public boolean clears() {
        return type == null || value == null || value.signum() == 0;
    }
}
