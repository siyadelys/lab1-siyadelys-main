
package ua.autoservice.model;

import ua.autoservice.util.AutoserviceUtils;

public record Mechanic(
        String badgeNumber,
        String fullName,
        Specialization specialization
) {
    public Mechanic {
        badgeNumber = AutoserviceUtils.requireNonBlank(
                badgeNumber, "badgeNumber");

        fullName = AutoserviceUtils.requireNonBlank(
                fullName, "fullName");

        specialization = AutoserviceUtils.requireNonNull(
                specialization, "specialization");
    }
}
