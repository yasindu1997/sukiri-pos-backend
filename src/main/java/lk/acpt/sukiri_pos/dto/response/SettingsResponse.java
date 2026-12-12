package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;

public record SettingsResponse(
        String hotelName,
        String address,
        String phone,
        String vatRegistrationNo,
        boolean vatEnabled,
        BigDecimal vatPercent,
        BigDecimal serviceChargePercent,
        BigDecimal defaultDeliveryFee,
        BigDecimal cashierMaxDiscountPercent,
        boolean allowNegativeStock,
        String billFooter) {
}
