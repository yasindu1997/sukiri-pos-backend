package lk.acpt.sukiri_pos.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** All money arithmetic helpers: 2 decimal places, HALF_UP (spec §3.8.1). */
public final class MoneyUtils {

    public static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final int MONEY_SCALE = 2;
    private static final int QTY_SCALE = 3;

    private MoneyUtils() {
    }

    public static BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal scaleQty(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(QTY_SCALE, RoundingMode.HALF_UP);
    }

    /** {@code amount × percent / 100}, rounded to 2 dp. */
    public static BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
        if (amount == null || percent == null) {
            return scale(BigDecimal.ZERO);
        }
        return scale(amount.multiply(percent).divide(HUNDRED, 10, RoundingMode.HALF_UP));
    }

    /** {@code part / whole × 100}, or {@code null} when whole is zero (shown as "—"). */
    public static BigDecimal percentage(BigDecimal part, BigDecimal whole) {
        if (whole == null || whole.signum() == 0) {
            return null;
        }
        return part.multiply(HUNDRED).divide(whole, 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    /** Formats as {@code Rs. 1,250.00}: the only currency format used in the system. */
    public static String formatRs(BigDecimal value) {
        DecimalFormat df = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return "Rs. " + df.format(scale(value));
    }
}
