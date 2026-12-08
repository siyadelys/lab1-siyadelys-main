package ua.autoservice.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.util.AutoserviceUtils;

public record Vehicle(String vinCode, String makeModel, int year, CarOwner owner) {
    private static final Logger logger = LoggerFactory.getLogger(Vehicle.class);

    public Vehicle {
        vinCode = AutoserviceUtils.requireNonBlank(vinCode, "vinCode");
        makeModel = AutoserviceUtils.requireNonBlank(makeModel, "makeModel");
        year = AutoserviceUtils.requireVehicleYear(year);
        owner = AutoserviceUtils.requireNonNull(owner, "owner");
        logger.info("Створено об'єкт Vehicle: {}", vinCode);
    }

    public static Vehicle of(String vinCode, String makeModel, int year, CarOwner owner) {
        return new Vehicle(vinCode, makeModel, year, owner);
    }
}
