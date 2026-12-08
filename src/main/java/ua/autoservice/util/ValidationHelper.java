package ua.autoservice.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

/** Package-private validation rules for the autoservice domain. */
final class ValidationHelper {
    private static final Logger logger = LoggerFactory.getLogger(ValidationHelper.class);

    private ValidationHelper() {}

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            logger.error("Порушення правила домену: {} має бути непорожнім", fieldName);
            throw new IllegalArgumentException(fieldName + " очікується непорожній рядок, отримано: " + value);
        }
        return value;
    }

    static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            logger.error("Порушення правила домену: {} не може бути null", fieldName);
            throw new IllegalArgumentException(fieldName + " очікується значення не null, отримано: null");
        }
        return value;
    }

    static int requireYear(int year, int min, int max) {
        if (year < min || year > max) {
            logger.error("Порушення правила домену: некоректний рік {}", year);
            throw new IllegalArgumentException("year очікується від " + min + " до " + max + ", отримано: " + year);
        }
        return year;
    }

    static double requirePositive(double value, String fieldName) {
        if (!Double.isFinite(value) || value <= 0) {
            logger.error("Порушення правила домену: {} має бути більше нуля, отримано {}", fieldName, value);
            throw new IllegalArgumentException(fieldName + " очікується число > 0, отримано: " + value);
        }
        return value;
    }

    static LocalDate requireNotFuture(LocalDate date, String fieldName) {
        requireNonNull(date, fieldName);
        if (date.isAfter(LocalDate.now())) {
            logger.error("Порушення правила домену: {} не може бути в майбутньому", fieldName);
            throw new IllegalArgumentException(fieldName + " очікується дата <= " + LocalDate.now() + ", отримано: " + date);
        }
        return date;
    }

    static String requireOneOf(String value, String fieldName, String... allowed) {
        String normalized = FormatHelper.normalizeEnum(value);
        for (String option : allowed) {
            if (option.equals(normalized)) return normalized;
        }
        logger.error("Порушення правила домену: {} має неприпустиме значення {}", fieldName, value);
        throw new IllegalArgumentException(fieldName + " очікується одне зі значень "
                + java.util.Arrays.toString(allowed) + ", отримано: " + value);
    }
}
