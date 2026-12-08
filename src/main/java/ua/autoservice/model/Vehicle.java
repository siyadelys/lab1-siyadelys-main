
package ua.autoservice.model;

import ua.autoservice.util.AutoserviceUtils;

public record Vehicle(
        String vinCode,
        String makeModel,
        int year,
        CarOwner owner
) {

    public Vehicle {
        vinCode = AutoserviceUtils.requireNonBlank(vinCode, "vinCode");
        makeModel = AutoserviceUtils.requireNonBlank(makeModel, "makeModel");
        year = AutoserviceUtils.requireVehicleYear(year);
        owner = AutoserviceUtils.requireNonNull(owner, "owner");
    }

    public static Vehicle of(
            String vinCode,
            String makeModel,
            int year,
            CarOwner owner
    ) {
        return new Vehicle(vinCode, makeModel, year, owner);
    }
}

