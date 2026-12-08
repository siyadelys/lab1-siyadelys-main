package ua.autoservice.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.util.AutoserviceUtils;

import java.util.Comparator;

public record Mechanic(String badgeNumber, String fullName, Specialization specialization)
        implements Comparable<Mechanic> {
    private static final Logger logger = LoggerFactory.getLogger(Mechanic.class);
    private static final Comparator<Mechanic> NATURAL_ORDER =
            Comparator.comparing(Mechanic::badgeNumber)
                    .thenComparing(Mechanic::fullName)
                    .thenComparing(Mechanic::specialization);

    public Mechanic {
        badgeNumber = AutoserviceUtils.requireNonBlank(badgeNumber, "badgeNumber");
        fullName = AutoserviceUtils.requireNonBlank(fullName, "fullName");
        specialization = AutoserviceUtils.requireNonNull(specialization, "specialization");
        logger.info("Created Mechanic: {}", badgeNumber);
    }

    @Override
    public int compareTo(Mechanic other) {
        return NATURAL_ORDER.compare(this, other);
    }
}
