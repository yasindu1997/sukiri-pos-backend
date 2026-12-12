package lk.acpt.sukiri_pos.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SettingsRequest(
        @NotBlank(message = "Hotel name is required") @Size(max = 100) String hotelName,
        @Size(max = 200) String address,
        @Size(max = 50) String phone,
        @Size(max = 50) String vatRegistrationNo,
        boolean vatEnabled,
        @NotNull @DecimalMin(value = "0.00", message = "VAT must be 0 to 100")
        @DecimalMax(value = "100.00", message = "VAT must be 0 to 100") @Digits(integer = 3, fraction = 2) BigDecimal vatPercent,
        @NotNull @DecimalMin(value = "0.00", message = "Service charge must be 0 to 100")
        @DecimalMax(value = "100.00", message = "Service charge must be 0 to 100") @Digits(integer = 3, fraction = 2) BigDecimal serviceChargePercent,
        @NotNull @DecimalMin(value = "0.00", message = "Delivery fee cannot be negative")
        @Digits(integer = 10, fraction = 2) BigDecimal defaultDeliveryFee,
        @NotNull @DecimalMin(value = "0.00", message = "Limit must be 0 to 100")
        @DecimalMax(value = "100.00", message = "Limit must be 0 to 100") @Digits(integer = 3, fraction = 2) BigDecimal cashierMaxDiscountPercent,
        boolean allowNegativeStock,
        @Size(max = 200) String billFooter) {
}
