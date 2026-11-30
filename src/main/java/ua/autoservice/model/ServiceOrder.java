package ua.autoservice.model;

import ua.autoservice.util.AutoserviceUtils;
import ua.common.BaseEntity;

import java.time.LocalDate;
import java.util.Objects;

public class ServiceOrder extends BaseEntity {
    private final Vehicle vehicle;
    private final Mechanic mechanic;
    private final LocalDate startDate;
    private LocalDate completionDate;
    private double estimatedCost;
    private String status;

    private ServiceOrder(Vehicle vehicle, Mechanic mechanic, LocalDate startDate,
                        LocalDate completionDate, double estimatedCost, String status) {
        super();
        this.vehicle = AutoserviceUtils.requireNonNull(vehicle, "vehicle");
        this.mechanic = AutoserviceUtils.requireNonNull(mechanic, "mechanic");
        this.startDate = AutoserviceUtils.requireNotFuture(startDate, "startDate");
        this.completionDate = validateCompletionDate(completionDate);
        this.estimatedCost = AutoserviceUtils.requirePositive(estimatedCost, "estimatedCost");
        this.status = AutoserviceUtils.normalizeOrderStatus(status);
    }

    public static ServiceOrder of(Vehicle vehicle, Mechanic mechanic, LocalDate startDate,
                                  LocalDate completionDate, double estimatedCost, String status) {
        return new ServiceOrder(vehicle, mechanic, startDate, completionDate, estimatedCost, status);
    }

    private LocalDate validateCompletionDate(LocalDate date) {
        if (date == null) return null;
        if (date.isBefore(startDate)) {
            throw new IllegalArgumentException("completionDate очікується >= startDate (" +
                    startDate + "), отримано: " + date);
        }
        return date;
    }

    public Vehicle getVehicle() { return vehicle; }
    public Mechanic getMechanic() { return mechanic; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getCompletionDate() { return completionDate; }
    public double getEstimatedCost() { return estimatedCost; }
    public String getStatus() { return status; }

    public final void setCompletionDate(LocalDate completionDate) {
        this.completionDate = validateCompletionDate(completionDate);
    }

    public final void setEstimatedCost(double estimatedCost) {
        this.estimatedCost = AutoserviceUtils.requirePositive(estimatedCost, "estimatedCost");
    }

    public final void setStatus(String status) {
        this.status = AutoserviceUtils.normalizeOrderStatus(status);
    }

    @Override public String toString() {
        return "ServiceOrder{vehicleVin='" + vehicle.getVinCode() + "', mechanicBadge='" +
                mechanic.getBadgeNumber() + "', startDate=" + startDate +
                ", completionDate=" + completionDate + ", estimatedCost=" +
                AutoserviceUtils.formatMoney(estimatedCost) + ", status='" + status + "'}";
    }

    // Identity is the vehicle + mechanic + immutable start date of this service order.
    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ServiceOrder other)) return false;
        return vehicle.equals(other.vehicle)
                && mechanic.equals(other.mechanic)
                && startDate.equals(other.startDate);
    }

    @Override public int hashCode() {
        return Objects.hash(vehicle, mechanic, startDate);
    }
}
