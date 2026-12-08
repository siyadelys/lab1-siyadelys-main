package ua.autoservice.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.util.AutoserviceUtils;

import java.util.Comparator;

public record Vehicle(String vinCode, String makeModel, int year, CarOwner owner)
        implements Comparable<Vehicle> {
    private static final Logger logger = LoggerFactory.getLogger(Vehicle.class);
    private static final Comparator<Vehicle> NATURAL_ORDER =
            Comparator.comparing(Vehicle::vinCode)
                    .thenComparing(Vehicle::makeModel)
                    .thenComparingInt(Vehicle::year)
                    .thenComparing(vehicle -> vehicle.owner().phone())
                    .thenComparing(vehicle -> vehicle.owner().name());

    public Vehicle {
        vinCode = AutoserviceUtils.requireNonBlank(vinCode, "vinCode");
        makeModel = AutoserviceUtils.requireNonBlank(makeModel, "makeModel");
        year = AutoserviceUtils.requireVehicleYear(year);
        owner = AutoserviceUtils.requireNonNull(owner, "owner");
        logger.info("Created Vehicle: {}", vinCode);
    }

    public static Vehicle of(String vinCode, String makeModel, int year, CarOwner owner) {
        return new Vehicle(vinCode, makeModel, year, owner);
    }

    @Override
    public int compareTo(Vehicle other) {
        return NATURAL_ORDER.compare(this, other);
    }
}
