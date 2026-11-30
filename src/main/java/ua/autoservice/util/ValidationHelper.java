package ua.autoservice.util;

import java.time.LocalDate;

/** Package-private validation rules for the autoservice domain. */
final class ValidationHelper {
    private ValidationHelper() {}

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " очікується непорожній рядок, отримано: " + value);
        }
        return value;
    }

    static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " очікується значення не null, отримано: null");
        }
        return value;
    }

    static int requireYear(int year, int min, int max) {
        if (year < min || year > max) {
            throw new IllegalArgumentException("year очікується від " + min + " до " + max + ", отримано: " + year);
        }
        return year;
    }

    static double requirePositive(double value, String fieldName) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(fieldName + " очікується число > 0, отримано: " + value);
        }
        return value;
    }

    static LocalDate requireNotFuture(LocalDate date, String fieldName) {
        requireNonNull(date, fieldName);
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(fieldName + " очікується дата <= " + LocalDate.now() + ", отримано: " + date);
        }
        return date;
    }

    static String requireOneOf(String value, String fieldName, String... allowed) {
        String normalized = FormatHelper.normalizeEnum(value);
        for (String option : allowed) {
            if (option.equals(normalized)) return normalized;
        }
        throw new IllegalArgumentException(fieldName + " очікується одне зі значень " +
                java.util.Arrays.toString(allowed) + ", отримано: " + value);
    }
}
