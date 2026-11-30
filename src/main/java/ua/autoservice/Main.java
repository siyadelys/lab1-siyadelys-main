package ua.autoservice;

import ua.autoservice.model.CarOwner;
import ua.autoservice.model.Mechanic;
import ua.autoservice.model.ServiceOrder;
import ua.autoservice.model.Vehicle;
import ua.autoservice.util.AutoserviceUtils;
import ua.common.BaseEntity;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        CarOwner owner = new CarOwner(" +380501112233 ", "  Олена Петренко  ");
        Mechanic mechanic = new Mechanic("M-007", "Іван Коваль", "repair");

        // Factory-method objects: Vehicle and ServiceOrder have private constructors.
        Vehicle vehicle = Vehicle.of("VIN-ABC-123", "Toyota Corolla", 2018, owner);
        ServiceOrder order = ServiceOrder.of(vehicle, mechanic,
                LocalDate.now().minusDays(5), LocalDate.now().minusDays(2),
                4500.0, "completed");

        System.out.println("=== Створення об'єктів ===");
        System.out.println(owner);
        System.out.println(mechanic);
        System.out.println(vehicle);
        System.out.println(order);

        System.out.println("\n=== Нормалізація ===");
        System.out.println("specialization: " + mechanic.getSpecialization());
        System.out.println("name after trim: '" + owner.getName() + "'");

        System.out.println("\n=== Обчислення ===");
        System.out.println("workDays = " + AutoserviceUtils.workDays(order));
        System.out.println("vehicleAgeYears = " + AutoserviceUtils.vehicleAgeYears(vehicle));

        System.out.println("\n=== == та equals ===");
        CarOwner ownerCopy = new CarOwner(" +380501112233 ", "Інша назва");
        System.out.println("owner == ownerCopy: " + (owner == ownerCopy));
        System.out.println("owner.equals(ownerCopy): " + owner.equals(ownerCopy));

        System.out.println("\n=== Валідація: очікувані винятки ===");
        try {
            new Mechanic("M-008", "Петро", "pilot");
        } catch (IllegalArgumentException ex) {
            System.out.println("Невірна specialization: " + ex.getMessage());
        }
        try {
            order.setEstimatedCost(-10);
        } catch (IllegalArgumentException ex) {
            System.out.println("Невірна estimatedCost: " + ex.getMessage());
        }
        try {
            order.setCompletionDate(order.getStartDate().minusDays(1));
        } catch (IllegalArgumentException ex) {
            System.out.println("Невірна completionDate: " + ex.getMessage());
        }

        System.out.println("\n=== protected та package-private ===");
        AccessProbe probe = new AccessProbe();
        System.out.println("protected createdAt через підклас: " + probe.readCreatedAt());
        System.out.println(PackagePrivateDemo.describe());

        System.out.println("\n=== Сеттеры ===");
        order.setStatus(" waiting_for_parts ");
        order.setEstimatedCost(5200);
        System.out.println(order);
    }

    /** Subclass demonstrates legal access to protected BaseEntity.createdAt. */
    private static class AccessProbe extends BaseEntity {
        private AccessProbe() { super(); }
        private java.time.LocalDateTime readCreatedAt() { return createdAt; }
    }
}
