package ua.autoservice.model;

import ua.autoservice.util.AutoserviceUtils;
import ua.common.BaseEntity;

import java.util.Objects;

public class CarOwner extends BaseEntity {
    private final String phone;
    private final String name;

    public CarOwner(String phone, String name) {
        super();
        this.phone = AutoserviceUtils.requireNonBlank(phone, "phone");
        this.name = AutoserviceUtils.requireNonBlank(name, "name");
    }

    public String getPhone() { return phone; }
    public String getName() { return name; }

    @Override public String toString() {
        return "CarOwner{phone='" + phone + "', name='" + name + "'}";
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CarOwner other)) return false;
        return phone.equals(other.phone);
    }

    @Override public int hashCode() { return Objects.hash(phone); }
}
