package api.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DateUtility {

    private static final DateTimeFormatter API_DATE_FORMATTER =
            DateTimeFormatter.ISO_LOCAL_DATE;

    private DateUtility() {
    }

    public static String today() {
        return LocalDate.now().format(API_DATE_FORMATTER);
    }

    public static String daysFromToday(int days) {
        return LocalDate.now().plusDays(days).format(API_DATE_FORMATTER);
    }

    public static String format(LocalDate date) {
        return date.format(API_DATE_FORMATTER);
    }

    public static LocalDate parse(String value) {
        return LocalDate.parse(value, API_DATE_FORMATTER);
    }

    public static boolean isBeforeOrEqual(String startDate, String endDate) {
        LocalDate start = parse(startDate);
        LocalDate end = parse(endDate);

        return start.isBefore(end) || start.isEqual(end);
    }
}
