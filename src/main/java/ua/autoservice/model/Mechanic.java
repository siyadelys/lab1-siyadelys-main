package ua.autoservice.model;

import ua.autoservice.util.AutoserviceUtils;
import ua.common.BaseEntity;

import java.util.Objects;

public class Mechanic extends BaseEntity {
    private final String badgeNumber;
    private final String fullName;
    private final String specialization;

    public Mechanic(String badgeNumber, String fullName, String specialization) {
        super();
        this.badgeNumber = AutoserviceUtils.requireNonBlank(badgeNumber, "badgeNumber");
        this.fullName = AutoserviceUtils.requireNonBlank(fullName, "fullName");
        this.specialization = AutoserviceUtils.normalizeSpecialization(specialization);
    }

    public String getBadgeNumber() { return badgeNumber; }
    public String getFullName() { return fullName; }
    public String getSpecialization() { return specialization; }

    @Override public String toString() {
        return "Mechanic{badgeNumber='" + badgeNumber + "', fullName='" + fullName +
                "', specialization='" + specialization + "'}";
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Mechanic other)) return false;
        return badgeNumber.equals(other.badgeNumber);
    }

    @Override public int hashCode() { return Objects.hash(badgeNumber); }
}
