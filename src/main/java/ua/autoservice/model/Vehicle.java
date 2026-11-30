package ua.autoservice.model;

import ua.autoservice.util.AutoserviceUtils;
import ua.common.BaseEntity;

import java.util.Objects;

public class Vehicle extends BaseEntity {
    private final String vinCode;
    private final String makeModel;
    private final int year;
    private final CarOwner owner;

    private Vehicle(String vinCode, String makeModel, int year, CarOwner owner) {
        super();
        this.vinCode = AutoserviceUtils.requireNonBlank(vinCode, "vinCode");
        this.makeModel = AutoserviceUtils.requireNonBlank(makeModel, "makeModel");
        this.year = AutoserviceUtils.requireVehicleYear(year);
        this.owner = AutoserviceUtils.requireNonNull(owner, "owner");
    }

    public static Vehicle of(String vinCode, String makeModel, int year, CarOwner owner) {
        return new Vehicle(vinCode, makeModel, year, owner);
    }

    public String getVinCode() { return vinCode; }
    public String getMakeModel() { return makeModel; }
    public int getYear() { return year; }
    public CarOwner getOwner() { return owner; }

    @Override public String toString() {
        return "Vehicle{vinCode='" + vinCode + "', makeModel='" + makeModel +
                "', year=" + year + ", owner=" + owner.getName() + "}";
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Vehicle other)) return false;
        return vinCode.equals(other.vinCode);
    }

    @Override public int hashCode() { return Objects.hash(vinCode); }
}
