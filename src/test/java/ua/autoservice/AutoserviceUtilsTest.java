package ua.autoservice;

import org.junit.jupiter.api.Test;
import ua.autoservice.model.*;
import ua.autoservice.util.AutoserviceUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AutoserviceUtilsTest {

    @Test
    void createsCarOwnerAndVehicleWithValidData() {
        CarOwner owner = new CarOwner("+380000000005", "Валідний власник");
        Vehicle vehicle = Vehicle.of("VIN-205", "Toyota Yaris", 2023, owner);

        assertEquals("Валідний власник", owner.name());
        assertEquals("VIN-205", vehicle.vinCode());
        assertEquals(owner, vehicle.owner());
    }

    @Test
    void calculatesWorkDaysBetweenStartAndCompletion() {
        CarOwner owner = new CarOwner("+380000000001", "Тестовий власник");
        Vehicle vehicle = Vehicle.of("VIN-201", "Skoda Octavia", 2020, owner);
        Mechanic mechanic = new Mechanic("M-301", "Іван Тестовий", Specialization.REPAIR);
        ServiceOrder order = ServiceOrder.of(vehicle, mechanic,
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 2, 6),
                2500.0, OrderStatus.COMPLETED);
        assertEquals(5, AutoserviceUtils.workDays(order));
    }

    @Test
    void returnsMinusOneWhenOrderHasNoCompletionDate() {
        CarOwner owner = new CarOwner("+380000000002", "Тестовий власник");
        Vehicle vehicle = Vehicle.of("VIN-202", "Ford Focus", 2021, owner);
        Mechanic mechanic = new Mechanic("M-302", "Олена Тестова", Specialization.DIAGNOSTICS);
        ServiceOrder order = ServiceOrder.of(vehicle, mechanic,
                LocalDate.now().minusDays(2), null, 1000.0, OrderStatus.IN_PROGRESS);
        assertEquals(-1, AutoserviceUtils.workDays(order));
    }

    @Test
    void calculatesVehicleAge() {
        CarOwner owner = new CarOwner("+380000000003", "Тестовий власник");
        Vehicle vehicle = Vehicle.of("VIN-203", "Honda Civic", 2020, owner);
        assertEquals(LocalDate.now().getYear() - 2020, AutoserviceUtils.vehicleAgeYears(vehicle));
    }

    @Test
    void rejectsNonPositiveServiceOrderCost() {
        CarOwner owner = new CarOwner("+380000000004", "Тестовий власник");
        Vehicle vehicle = Vehicle.of("VIN-204", "Mazda 3", 2022, owner);
        Mechanic mechanic = new Mechanic("M-303", "Петро Тестовий", Specialization.REPAIR);
        assertThrows(IllegalArgumentException.class, () ->
                ServiceOrder.of(vehicle, mechanic, LocalDate.now().minusDays(1),
                        null, -1.0, OrderStatus.OPEN));
    }
}
