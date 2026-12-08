package ua.autoservice.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.util.AutoserviceUtils;

public record Mechanic(String badgeNumber, String fullName, Specialization specialization) {
    private static final Logger logger = LoggerFactory.getLogger(Mechanic.class);

    public Mechanic {
        badgeNumber = AutoserviceUtils.requireNonBlank(badgeNumber, "badgeNumber");
        fullName = AutoserviceUtils.requireNonBlank(fullName, "fullName");
        specialization = AutoserviceUtils.requireNonNull(specialization, "specialization");
        logger.info("Створено об'єкт Mechanic: {}", badgeNumber);
    }
}
