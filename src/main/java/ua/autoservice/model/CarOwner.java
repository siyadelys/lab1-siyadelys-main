
package ua.autoservice.model;

import ua.autoservice.util.AutoserviceUtils;

public record CarOwner(String phone, String name) {

    public CarOwner {
        phone = AutoserviceUtils.requireNonBlank(phone, "phone");
        name = AutoserviceUtils.requireNonBlank(name, "name");
    }
}
