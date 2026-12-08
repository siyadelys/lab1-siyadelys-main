
package ua.autoservice;

import ua.autoservice.model.CarOwner;
import ua.autoservice.model.Mechanic;
import ua.autoservice.model.OrderStatus;
import ua.autoservice.model.Specialization;
import ua.autoservice.model.ServiceOrder;
import ua.autoservice.model.Vehicle;
import ua.autoservice.util.AutoserviceUtils;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {

        System.out.println("=== Створення record ===");

        CarOwner owner = new CarOwner(
                "+380501112233", "Олена Петренко");

        Mechanic mechanic = new Mechanic(
                "M-007", "Іван Коваль", Specialization.REPAIR);

        Vehicle vehicle = Vehicle.of(
                "VIN-ABC-123", "Toyota Corolla", 2018, owner);

        ServiceOrder order = ServiceOrder.of(
                vehicle,
                mechanic,
                LocalDate.now().minusDays(5),
                LocalDate.now().minusDays(2),
                4500.0,
                OrderStatus.COMPLETED
        );

        // Record components
        System.out.println("Ім'я власника: " + owner.name());
        System.out.println("Телефон: " + owner.phone());
        System.out.println("VIN: " + vehicle.vinCode());
        System.out.println("Модель: " + vehicle.makeModel());
        System.out.println("Рік: " + vehicle.year());

        System.out.println("\n=== Перебір enum ===");

        for (Specialization specialization : Specialization.values()) {
            System.out.println(
                    specialization + " — "
                            + specialization.getDisplayName());
        }

        System.out.println("\n=== valueOf ===");

        try {
            Specialization value =
                    Specialization.valueOf("PILOT");
            System.out.println(value);
        } catch (IllegalArgumentException ex) {
            System.out.println("Такої спеціалізації не існує.");
        }

        System.out.println("\n=== Switch expressions ===");

        System.out.println(
                "Спеціалізація: "
                        + AutoserviceUtils.specializationDescription(
                                mechanic.specialization()));

        System.out.println(
                "Доступна дія: "
                        + AutoserviceUtils.availableAction(order.getStatus()));

        System.out.println("\n=== Обчислення ===");

        System.out.println(
                "Тривалість ремонту: "
                        + AutoserviceUtils.workDays(order) + " днів");

        System.out.println(
                "Вік автомобіля: "
                        + AutoserviceUtils.vehicleAgeYears(vehicle));

        System.out.println("\n=== Валідація record ===");

        try {
            new CarOwner(" ", "Некоректний власник");
        } catch (IllegalArgumentException ex) {
            System.out.println(
                    "Помилка валідації: " + ex.getMessage());
        }

        System.out.println("\n=== Перевірка некоректної вартості ===");

        try {
            order.setEstimatedCost(-10);
        } catch (IllegalArgumentException ex) {
            System.out.println(
                    "Помилка вартості: " + ex.getMessage());
        }

        System.out.println("\n=== Перевірка дати ===");

        try {
            order.setCompletionDate(
                    order.getStartDate().minusDays(1));
        } catch (IllegalArgumentException ex) {
            System.out.println(
                    "Помилка дати: " + ex.getMessage());
        }

        System.out.println("\n=== Equals та hashCode ===");

        CarOwner ownerCopy = new CarOwner(
                "+380501112233", "Олена Петренко");

        System.out.println(
                "Однакові об'єкти: " + owner.equals(ownerCopy));

        System.out.println(
                "Однаковий hashCode: "
                        + (owner.hashCode() == ownerCopy.hashCode()));

        System.out.println("\n=== Зміна статусу замовлення ===");

        order.setStatus(OrderStatus.WAITING_FOR_PARTS);
        order.setEstimatedCost(5200.0);

        System.out.println(order);

        System.out.println(
                "Доступна дія: "
                        + AutoserviceUtils.availableAction(order.getStatus()));

        System.out.println("\n=== toString record ===");

        System.out.println(owner.toString());
        System.out.println(mechanic.toString());
        System.out.println(vehicle.toString());
    }
}
```
