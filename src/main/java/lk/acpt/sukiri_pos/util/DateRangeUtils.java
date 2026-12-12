package lk.acpt.sukiri_pos.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;

/**
 * Business-day ranges in Asia/Colombo (the JVM default time zone).
 * Ranges are half-open: {@code [start, endExclusive)}.
 */
public final class DateRangeUtils {

    public enum Period { DAILY, WEEKLY, MONTHLY }

    /** Inclusive first day and inclusive last day of a reporting period. */
    public record Range(LocalDate firstDay, LocalDate lastDay) {
        public LocalDateTime start() {
            return firstDay.atStartOfDay();
        }

        public LocalDateTime endExclusive() {
            return lastDay.plusDays(1).atStartOfDay();
        }
    }

    private DateRangeUtils() {
    }

    public static LocalDateTime startOf(LocalDate day) {
        return day.atStartOfDay();
    }

    /** Last instant of the day (for inclusive BETWEEN queries). */
    public static LocalDateTime endOf(LocalDate day) {
        return day.atTime(LocalTime.MAX);
    }

    /** The day, the Monday–Sunday week, or the calendar month containing {@code date}. */
    public static Range rangeOf(Period period, LocalDate date) {
        return switch (period) {
            case DAILY -> new Range(date, date);
            case WEEKLY -> {
                LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                yield new Range(monday, monday.plusDays(6));
            }
            case MONTHLY -> new Range(date.withDayOfMonth(1), date.with(TemporalAdjusters.lastDayOfMonth()));
        };
    }

    /** The period immediately before (yesterday, last week, last month). */
    public static Range previous(Period period, Range range) {
        return switch (period) {
            case DAILY -> rangeOf(period, range.firstDay().minusDays(1));
            case WEEKLY -> rangeOf(period, range.firstDay().minusWeeks(1));
            case MONTHLY -> rangeOf(period, range.firstDay().minusMonths(1));
        };
    }

    public static String label(Period period, Range range) {
        DateTimeFormatter day = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
        return switch (period) {
            case DAILY -> range.firstDay().format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.ENGLISH));
            case WEEKLY -> range.firstDay().format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)) + " – "
                    + range.lastDay().format(day);
            case MONTHLY -> range.firstDay().format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));
        };
    }
}
