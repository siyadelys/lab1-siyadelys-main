package ua.autoservice.util;

import ua.autoservice.model.ServiceOrder;
import ua.autoservice.model.Vehicle;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Public domain utilities; package-private helpers remain encapsulated in this package. */
public final class AutoserviceUtils {
    static final String[] SPECIALIZATIONS = {"DIAGNOSTICS", "REPAIR", "MAINTENANCE", "PAINTING"};
    static final String[] ORDER_STATUSES = {"OPEN", "IN_PROGRESS", "WAITING_FOR_PARTS", "COMPLETED"};

    private AutoserviceUtils() {}

    public static String requireNonBlank(String value, String fieldName) {
        return FormatHelper.normalizeText(ValidationHelper.requireNonBlank(value, fieldName));
    }

    public static <T> T requireNonNull(T value, String fieldName) {
        return ValidationHelper.requireNonNull(value, fieldName);
    }

    public static int requireVehicleYear(int year) {
        return ValidationHelper.requireYear(year, 1980, LocalDate.now().getYear());
    }

    public static double requirePositive(double value, String fieldName) {
        return ValidationHelper.requirePositive(value, fieldName);
    }

    public static LocalDate requireNotFuture(LocalDate date, String fieldName) {
        return ValidationHelper.requireNotFuture(date, fieldName);
    }

    public static String normalizeSpecialization(String value) {
        return ValidationHelper.requireOneOf(value, "specialization", SPECIALIZATIONS);
    }

    public static String normalizeOrderStatus(String value) {
        return ValidationHelper.requireOneOf(value, "status", ORDER_STATUSES);
    }

    /** Returns repair duration in days, or -1 when the order is not completed. */
    public static long workDays(ServiceOrder order) {
        requireNonNull(order, "order");
        if (order.getCompletionDate() == null) return -1;
        return ChronoUnit.DAYS.between(order.getStartDate(), order.getCompletionDate());
    }

    /** Current calendar year minus the vehicle's production year. */
    public static int vehicleAgeYears(Vehicle vehicle) {
        requireNonNull(vehicle, "vehicle");
        return LocalDate.now().getYear() - vehicle.getYear();
    }

    public static String formatMoney(double value) {
        return FormatHelper.formatMoney(value);
    }
}
