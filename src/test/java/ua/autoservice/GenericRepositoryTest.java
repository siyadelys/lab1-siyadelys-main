package ua.autoservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.autoservice.exception.DuplicateIdentityException;
import ua.autoservice.model.*;
import ua.autoservice.repository.GenericRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GenericRepositoryTest {

    @Test
    @DisplayName("Add and findByIdentity returns the added element")
    void addAndFindReturnsElement() {
        GenericRepository<Mechanic> repository =
                new GenericRepository<>(Mechanic.class, Mechanic::badgeNumber);
        Mechanic mechanic = mechanic("M-101");
        repository.add(mechanic);
        assertEquals(Optional.of(mechanic), repository.findByIdentity("M-101"));
    }

    @Test
    @DisplayName("findByIdentity returns an empty Optional for a missing identity")
    void missingIdentityReturnsEmpty() {
        GenericRepository<Mechanic> repository =
                new GenericRepository<>(Mechanic.class, Mechanic::badgeNumber);
        assertTrue(repository.findByIdentity("M-404").isEmpty());
    }

    @Test
    @DisplayName("Adding a duplicate identity throws DuplicateIdentityException")
    void duplicateAddThrows() {
        GenericRepository<Mechanic> repository =
                new GenericRepository<>(Mechanic.class, Mechanic::badgeNumber);
        repository.add(mechanic("M-102"));
        DuplicateIdentityException exception = assertThrows(DuplicateIdentityException.class,
                () -> repository.add(mechanic("M-102")));
        assertTrue(exception.getMessage().contains("M-102"));
        assertTrue(exception.getMessage().contains("Mechanic"));
    }

    @Test
    @DisplayName("addIfAbsent ignores duplicates without changing size")
    void addIfAbsentDoesNotChangeSizeForDuplicate() {
        GenericRepository<Mechanic> repository =
                new GenericRepository<>(Mechanic.class, Mechanic::badgeNumber);
        repository.add(mechanic("M-103"));
        assertFalse(repository.addIfAbsent(mechanic("M-103")));
        assertEquals(1, repository.size());
    }

    @Test
    @DisplayName("removeByIdentity removes existing items and returns false for missing items")
    void removeExistingAndMissing() {
        GenericRepository<Mechanic> repository =
                new GenericRepository<>(Mechanic.class, Mechanic::badgeNumber);
        repository.add(mechanic("M-104"));
        assertTrue(repository.removeByIdentity("M-104"));
        assertFalse(repository.removeByIdentity("M-104"));
        assertEquals(0, repository.size());
    }

    @Test
    @DisplayName("findAll cannot modify repository state")
    void findAllIsUnmodifiableSnapshot() {
        GenericRepository<Mechanic> repository =
                new GenericRepository<>(Mechanic.class, Mechanic::badgeNumber);
        repository.add(mechanic("M-105"));
        List<Mechanic> result = repository.findAll();
        assertThrows(UnsupportedOperationException.class, result::clear);
        assertEquals(1, repository.size());
    }

    @Test
    @DisplayName("The generic repository works with different domain types")
    void repositoryWorksWithDifferentTypes() {
        GenericRepository<Mechanic> mechanics =
                new GenericRepository<>(Mechanic.class, Mechanic::badgeNumber);
        GenericRepository<Vehicle> vehicles =
                new GenericRepository<>(Vehicle.class, Vehicle::vinCode);

        Mechanic mechanic = mechanic("M-106");
        Vehicle vehicle = Vehicle.of("VIN-106", "Honda Civic", 2020,
                new CarOwner("+380000000106", "Test Owner"));

        mechanics.add(mechanic);
        vehicles.add(vehicle);

        assertEquals(mechanic, mechanics.findByIdentity("M-106").orElseThrow());
        assertEquals(vehicle, vehicles.findByIdentity("VIN-106").orElseThrow());
    }

    @Test
    @DisplayName("Repository uses an immutable identity field of a mutable class")
    void mutableServiceOrderKeepsIdentityAfterUpdates() {
        Mechanic mechanic = mechanic("M-107");
        Vehicle vehicle = Vehicle.of("VIN-107", "Skoda Octavia", 2021,
                new CarOwner("+380000000107", "Test Owner"));
        ServiceOrder order = ServiceOrder.of(vehicle, mechanic,
                LocalDate.now().minusDays(3), null, 1000.0, OrderStatus.OPEN);
        String identity = vehicle.vinCode() + "-" + order.getStartDate();

        GenericRepository<ServiceOrder> repository = new GenericRepository<>(
                ServiceOrder.class, item -> item.getVehicle().vinCode() + "-" + item.getStartDate());
        repository.add(order);
        order.setEstimatedCost(1800.0);
        order.setStatus(OrderStatus.IN_PROGRESS);

        assertSame(order, repository.findByIdentity(identity).orElseThrow());
        assertEquals(1800.0, repository.findByIdentity(identity).orElseThrow().getEstimatedCost());
    }

    @Test
    @DisplayName("Null items and blank identities are rejected")
    void rejectsNullAndBlankIdentity() {
        GenericRepository<String> repository =
                new GenericRepository<>(String.class, value -> value);
        assertThrows(IllegalArgumentException.class, () -> repository.add(null));
        assertThrows(IllegalArgumentException.class, () -> repository.add(" "));
    }

    private static Mechanic mechanic(String badge) {
        return new Mechanic(badge, "Test Mechanic", Specialization.REPAIR);
    }
}
