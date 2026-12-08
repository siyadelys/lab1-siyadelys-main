package ua.autoservice.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.util.AutoserviceUtils;

public record CarOwner(String phone, String name) {
    private static final Logger logger = LoggerFactory.getLogger(CarOwner.class);

    public CarOwner {
        phone = AutoserviceUtils.requireNonBlank(phone, "phone");
        name = AutoserviceUtils.requireNonBlank(name, "name");
        logger.info("Створено об'єкт CarOwner: {}", name);
    }
}
