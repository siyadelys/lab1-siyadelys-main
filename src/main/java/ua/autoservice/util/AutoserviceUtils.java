
package ua.autoservice.util;

import ua.autoservice.model.OrderStatus;
import ua.autoservice.model.Specialization;
import ua.autoservice.model.ServiceOrder;
import ua.autoservice.model.Vehicle;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class AutoserviceUtils {

    private AutoserviceUtils() {}

    public static String requireNonBlank(String value, String fieldName) {
        return FormatHelper.normalizeText(
                ValidationHelper.requireNonBlank(value, fieldName));
    }

    public static <T> T requireNonNull(T value, String fieldName) {
        return ValidationHelper.requireNonNull(value, fieldName);
    }

    public static int requireVehicleYear(int year) {
        return ValidationHelper.requireYear(
                year, 1980, LocalDate.now().getYear());
    }

    public static double requirePositive(double value, String fieldName) {
        return ValidationHelper.requirePositive(value, fieldName);
    }

    public static LocalDate requireNotFuture(
            LocalDate date, String fieldName) {
        return ValidationHelper.requireNotFuture(date, fieldName);
    }

    public static String specializationDescription(
            Specialization specialization) {

        return switch (requireNonNull(specialization, "specialization")) {
            case DIAGNOSTICS -> "Діагностика";
            case REPAIR -> "Ремонт";
            case MAINTENANCE -> "Технічне обслуговування";
            case PAINTING -> "Фарбування";
        };
    }

    public static String availableAction(OrderStatus status) {

        return switch (requireNonNull(status, "status")) {
            case OPEN -> "Розпочати обслуговування";
            case IN_PROGRESS -> "Продовжити ремонт";
            case WAITING_FOR_PARTS -> "Очікувати запчастини";
            case COMPLETED -> "Замовлення завершено";
        };
    }

    public static long workDays(ServiceOrder order) {
        requireNonNull(order, "order");

        if (order.getCompletionDate() == null) {
            return -1;
        }

        return ChronoUnit.DAYS.between(
                order.getStartDate(), order.getCompletionDate());
    }

    public static int vehicleAgeYears(Vehicle vehicle) {
        requireNonNull(vehicle, "vehicle");

        return LocalDate.now().getYear() - vehicle.year();
    }

    public static String formatMoney(double value) {
        return FormatHelper.formatMoney(value);
    }
}
