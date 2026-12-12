package lk.acpt.sukiri_pos.service.impl;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.request.SettingsRequest;
import lk.acpt.sukiri_pos.dto.response.SettingsResponse;
import lk.acpt.sukiri_pos.entity.Setting;
import lk.acpt.sukiri_pos.repository.SettingRepository;
import lk.acpt.sukiri_pos.service.SettingsService;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SettingsServiceImpl implements SettingsService {

    static final String HOTEL_NAME = "hotelName";
    static final String ADDRESS = "address";
    static final String PHONE = "phone";
    static final String VAT_REG_NO = "vatRegistrationNo";
    static final String VAT_ENABLED = "vatEnabled";
    static final String VAT_PERCENT = "vatPercent";
    static final String SERVICE_CHARGE_PERCENT = "serviceChargePercent";
    static final String DEFAULT_DELIVERY_FEE = "defaultDeliveryFee";
    static final String CASHIER_MAX_DISCOUNT = "cashierMaxDiscountPercent";
    static final String ALLOW_NEGATIVE_STOCK = "allowNegativeStock";
    static final String BILL_FOOTER = "billFooter";

    /** Defaults from spec §3.12. */
    private static final Map<String, String> DEFAULTS = new LinkedHashMap<>();
    static {
        DEFAULTS.put(HOTEL_NAME, "Sukiri Hotel");
        DEFAULTS.put(ADDRESS, "");
        DEFAULTS.put(PHONE, "");
        DEFAULTS.put(VAT_REG_NO, "");
        DEFAULTS.put(VAT_ENABLED, "true");
        DEFAULTS.put(VAT_PERCENT, "18.00");
        DEFAULTS.put(SERVICE_CHARGE_PERCENT, "10.00");
        DEFAULTS.put(DEFAULT_DELIVERY_FEE, "200.00");
        DEFAULTS.put(CASHIER_MAX_DISCOUNT, "10.00");
        DEFAULTS.put(ALLOW_NEGATIVE_STOCK, "false");
        DEFAULTS.put(BILL_FOOTER, "Thank you! Come again.");
    }

    private final SettingRepository settingRepository;

    @Override
    @Transactional(readOnly = true)
    public SettingsResponse getSettings() {
        Map<String, String> values = new LinkedHashMap<>(DEFAULTS);
        values.putAll(settingRepository.findAll().stream()
                .filter(s -> s.getValue() != null)
                .collect(Collectors.toMap(Setting::getKey, Setting::getValue)));
        Function<String, BigDecimal> dec = k -> MoneyUtils.scale(new BigDecimal(values.get(k)));
        return new SettingsResponse(
                values.get(HOTEL_NAME),
                values.get(ADDRESS),
                values.get(PHONE),
                values.get(VAT_REG_NO),
                Boolean.parseBoolean(values.get(VAT_ENABLED)),
                dec.apply(VAT_PERCENT),
                dec.apply(SERVICE_CHARGE_PERCENT),
                dec.apply(DEFAULT_DELIVERY_FEE),
                dec.apply(CASHIER_MAX_DISCOUNT),
                Boolean.parseBoolean(values.get(ALLOW_NEGATIVE_STOCK)),
                values.get(BILL_FOOTER));
    }

    @Override
    @Transactional
    public SettingsResponse update(SettingsRequest r) {
        save(HOTEL_NAME, r.hotelName().trim());
        save(ADDRESS, trim(r.address()));
        save(PHONE, trim(r.phone()));
        save(VAT_REG_NO, trim(r.vatRegistrationNo()));
        save(VAT_ENABLED, String.valueOf(r.vatEnabled()));
        save(VAT_PERCENT, MoneyUtils.scale(r.vatPercent()).toPlainString());
        save(SERVICE_CHARGE_PERCENT, MoneyUtils.scale(r.serviceChargePercent()).toPlainString());
        save(DEFAULT_DELIVERY_FEE, MoneyUtils.scale(r.defaultDeliveryFee()).toPlainString());
        save(CASHIER_MAX_DISCOUNT, MoneyUtils.scale(r.cashierMaxDiscountPercent()).toPlainString());
        save(ALLOW_NEGATIVE_STOCK, String.valueOf(r.allowNegativeStock()));
        save(BILL_FOOTER, trim(r.billFooter()));
        return getSettings();
    }

    @Override
    @Transactional
    public void ensureDefaults() {
        DEFAULTS.forEach((key, value) -> {
            if (!settingRepository.existsById(key)) {
                settingRepository.save(new Setting(key, value));
            }
        });
    }

    private void save(String key, String value) {
        settingRepository.save(new Setting(key, value));
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
