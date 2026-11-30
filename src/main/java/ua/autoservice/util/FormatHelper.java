package ua.autoservice.util;

import java.util.Locale;

/** Package-private normalization and formatting helpers. */
final class FormatHelper {
    private FormatHelper() {}

    static String normalizeText(String value) {
        return value == null ? null : value.trim();
    }

    static String normalizeEnum(String value) {
        String trimmed = normalizeText(value);
        return trimmed == null ? null : trimmed.toUpperCase(Locale.ROOT);
    }

    static String formatMoney(double value) {
        return String.format(Locale.US, "%.2f", value);
    }
}
