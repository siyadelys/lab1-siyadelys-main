package ua.autoservice.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.util.AutoserviceUtils;
import ua.common.BaseEntity;

import java.time.LocalDate;
import java.util.Objects;

public class ServiceOrder extends BaseEntity {
    private static final Logger logger = LoggerFactory.getLogger(ServiceOrder.class);

    private final Vehicle vehicle;
    private final Mechanic mechanic;
    private final LocalDate startDate;
    private LocalDate completionDate;
    private double estimatedCost;
    private OrderStatus status;

    private ServiceOrder(
            Vehicle vehicle,
            Mechanic mechanic,
            LocalDate startDate,
            LocalDate completionDate,
            double estimatedCost,
            OrderStatus status
    ) {
        super();
        this.vehicle = AutoserviceUtils.requireNonNull(vehicle, "vehicle");
        this.mechanic = AutoserviceUtils.requireNonNull(mechanic, "mechanic");
        this.startDate = AutoserviceUtils.requireNotFuture(startDate, "startDate");
        this.completionDate = validateCompletionDate(completionDate);
        this.estimatedCost = AutoserviceUtils.requirePositive(estimatedCost, "estimatedCost");
        this.status = AutoserviceUtils.requireNonNull(status, "status");
        logger.info("Створено замовлення на обслуговування");
    }

    public static ServiceOrder of(
            Vehicle vehicle,
            Mechanic mechanic,
            LocalDate startDate,
            LocalDate completionDate,
            double estimatedCost,
            OrderStatus status
    ) {
        return new ServiceOrder(vehicle, mechanic, startDate, completionDate, estimatedCost, status);
    }

    private LocalDate validateCompletionDate(LocalDate date) {
        if (date == null) return null;
        if (date.isBefore(startDate)) {
            logger.error("Порушено правило домену: completionDate раніше startDate");
            throw new IllegalArgumentException(
                    "completionDate must not be before startDate: " + startDate);
        }
        return date;
    }

    public Vehicle getVehicle() { return vehicle; }
    public Mechanic getMechanic() { return mechanic; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getCompletionDate() { return completionDate; }
    public double getEstimatedCost() { return estimatedCost; }
    public OrderStatus getStatus() { return status; }

    public final void setCompletionDate(LocalDate completionDate) {
        this.completionDate = validateCompletionDate(completionDate);
    }

    public final void setEstimatedCost(double estimatedCost) {
        this.estimatedCost = AutoserviceUtils.requirePositive(estimatedCost, "estimatedCost");
    }

    public final void setStatus(OrderStatus status) {
        this.status = AutoserviceUtils.requireNonNull(status, "status");
    }

    @Override
    public String toString() {
        return "ServiceOrder{vehicleVin='" + vehicle.vinCode()
                + "', mechanicBadge='" + mechanic.badgeNumber()
                + "', startDate=" + startDate
                + ", completionDate=" + completionDate
                + ", estimatedCost=" + AutoserviceUtils.formatMoney(estimatedCost)
                + ", status='" + status + "'}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ServiceOrder other)) return false;
        return vehicle.equals(other.vehicle)
                && mechanic.equals(other.mechanic)
                && startDate.equals(other.startDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicle, mechanic, startDate);
    }
}
