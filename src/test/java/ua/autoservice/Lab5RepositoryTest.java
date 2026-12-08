package ua.autoservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.autoservice.model.*;
import ua.autoservice.repository.MechanicRepository;
import ua.autoservice.repository.SortOrder;
import ua.autoservice.repository.VehicleRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class Lab5RepositoryTest {
    private Mechanic mechanic(String badge, String name, Specialization specialization) {
        return new Mechanic(badge, name, specialization);
    }

    private Vehicle vehicle(String vin, String model, int year, String phone, String owner) {
        return Vehicle.of(vin, model, year, new CarOwner(phone, owner));
    }

    @Test
    @DisplayName("Natural mechanic order is deterministic")
    void naturalMechanicOrder() {
        List<Mechanic> values = new ArrayList<>(List.of(
                mechanic("M-2", "B", Specialization.REPAIR),
                mechanic("M-1", "Z", Specialization.PAINTING),
                mechanic("M-1", "A", Specialization.REPAIR)));
        Collections.sort(values);
        assertEquals(List.of("A", "Z", "B"), values.stream().map(Mechanic::fullName).toList());
    }

    @Test
    @DisplayName("Natural vehicle order agrees with record equality")
    void naturalVehicleOrderAgreesWithEquals() {
        Vehicle first = vehicle("VIN-1", "Model", 2020, "1", "Owner");
        Vehicle same = vehicle("VIN-1", "Model", 2020, "1", "Owner");
        Vehicle different = vehicle("VIN-1", "Model", 2020, "2", "Other");
        assertEquals(0, first.compareTo(same));
        assertEquals(first, same);
        assertNotEquals(0, first.compareTo(different));
    }

    @Test
    @DisplayName("Multi-level comparator uses the second key")
    void multiLevelComparator() {
        MechanicRepository repository = new MechanicRepository();
        repository.addAll(List.of(
                mechanic("M-1", "Олена", Specialization.REPAIR),
                mechanic("M-2", "Андрій", Specialization.REPAIR)));
        assertEquals(List.of("Олена", "Андрій"),
                repository.sortBySpecializationThenNameDescending().stream()
                        .map(Mechanic::fullName).toList());
    }

    @Test
    @DisplayName("Identity sort directions are reverse orders")
    void identitySortBothDirections() {
        MechanicRepository repository = new MechanicRepository();
        repository.addAll(List.of(
                mechanic("M-3", "C", Specialization.REPAIR),
                mechanic("M-1", "A", Specialization.REPAIR),
                mechanic("M-2", "B", Specialization.REPAIR)));
        List<String> asc = repository.findAllSortedByIdentity(SortOrder.ASC)
                .stream().map(Mechanic::badgeNumber).toList();
        List<String> desc = repository.findAllSortedByIdentity(SortOrder.DESC)
                .stream().map(Mechanic::badgeNumber).toList();
        assertEquals(List.of("M-1", "M-2", "M-3"), asc);
        assertEquals(asc.reversed(), desc);
    }

    @Test
    @DisplayName("Service orders with fractional price differences are sorted correctly")
    void fractionalComparison() {
        Vehicle vehicle = vehicle("PRICE-VIN", "Demo", 2022, "1", "Owner");
        Mechanic mechanic = mechanic("PRICE-M", "Mechanic", Specialization.REPAIR);
        ServiceOrder cheaper = ServiceOrder.of(vehicle, mechanic,
                java.time.LocalDate.now().minusDays(1), null, 1000.25, OrderStatus.OPEN);
        ServiceOrder moreExpensive = ServiceOrder.of(vehicle, mechanic,
                java.time.LocalDate.now(), null, 1000.75, OrderStatus.OPEN);
        assertEquals(List.of(1000.25, 1000.75),
                Stream.of(moreExpensive, cheaper)
                        .sorted(Comparator.comparingDouble(ServiceOrder::getEstimatedCost))
                        .map(ServiceOrder::getEstimatedCost).toList());
    }

    @Test
    @DisplayName("TreeSet comparator equality keeps only one element")
    void treeSetComparatorEquality() {
        TreeSet<Mechanic> set = new TreeSet<>(Comparator.comparing(Mechanic::specialization));
        set.add(mechanic("M-1", "First", Specialization.REPAIR));
        set.add(mechanic("M-2", "Second", Specialization.REPAIR));
        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("Mechanic text search returns matching values")
    void mechanicTextSearch() {
        MechanicRepository repository = new MechanicRepository();
        repository.addAll(List.of(
                mechanic("M-1", "Іван Петренко", Specialization.REPAIR),
                mechanic("M-2", "Олена Коваль", Specialization.DIAGNOSTICS)));
        assertEquals(1, repository.searchByName("петренко").size());
    }

    @Test
    @DisplayName("Mechanic identity range includes both boundaries")
    void mechanicRangeSearch() {
        MechanicRepository repository = new MechanicRepository();
        repository.addAll(List.of(
                mechanic("M-1", "A", Specialization.REPAIR),
                mechanic("M-2", "B", Specialization.REPAIR),
                mechanic("M-3", "C", Specialization.REPAIR)));
        assertEquals(List.of("M-1", "M-2"), repository.searchByBadgeNumberRange("M-1", "M-2")
                .stream().map(Mechanic::badgeNumber).toList());
    }

    @Test
    @DisplayName("Two-condition mechanic search requires both conditions")
    void mechanicTwoConditionSearch() {
        MechanicRepository repository = new MechanicRepository();
        repository.addAll(List.of(
                mechanic("M-1", "Іван", Specialization.REPAIR),
                mechanic("M-2", "Іван", Specialization.PAINTING),
                mechanic("M-3", "Олена", Specialization.REPAIR)));
        assertEquals(List.of("M-1"), repository.searchBySpecializationAndName(
                Specialization.REPAIR, "Іван").stream().map(Mechanic::badgeNumber).toList());
    }

    @Test
    @DisplayName("Vehicle year range excludes values outside boundaries")
    void vehicleYearRange() {
        VehicleRepository repository = new VehicleRepository();
        repository.addAll(List.of(
                vehicle("V1", "A", 2019, "1", "One"),
                vehicle("V2", "B", 2020, "2", "Two"),
                vehicle("V3", "C", 2024, "3", "Three"),
                vehicle("V4", "D", 2025, "4", "Four")));
        assertEquals(List.of(2020, 2024),
                repository.searchByYearRange(2020, 2024).stream().map(Vehicle::year).toList());
    }

    @Test
    @DisplayName("Vehicle two-condition search requires year and owner")
    void vehicleTwoConditionSearch() {
        VehicleRepository repository = new VehicleRepository();
        repository.addAll(List.of(
                vehicle("V1", "Toyota", 2020, "1", "Olena"),
                vehicle("V2", "Toyota", 2021, "2", "Ivan"),
                vehicle("V3", "BMW", 2020, "3", "Ivan")));
        assertEquals(List.of("V1"), repository.searchByYearAndOwner(2020, "Olena")
                .stream().map(Vehicle::vinCode).toList());
    }

    @Test
    @DisplayName("Single search returns Optional.empty when absent")
    void optionalEmpty() {
        assertTrue(new VehicleRepository().findFirstByModel("Missing").isEmpty());
    }

    @Test
    @DisplayName("Grouping creates expected groups and group sizes")
    void groupingCounts() {
        VehicleRepository repository = new VehicleRepository();
        repository.addAll(List.of(
                vehicle("V1", "Toyota", 2020, "1", "A"),
                vehicle("V2", "Toyota", 2020, "2", "B"),
                vehicle("V3", "BMW", 2021, "3", "C")));
        assertEquals(2, repository.groupByYear().size());
        assertEquals(2L, repository.countByModel().get("Toyota").longValue());
    }

    @Test
    @DisplayName("Aggregation over an empty repository is safe")
    void emptyAggregation() {
        assertEquals(0, new VehicleRepository().yearStatistics().getCount());
    }

    @Test
    @DisplayName("A consumed stream cannot be reused")
    void streamIsOneShot() {
        MechanicRepository repository = new MechanicRepository();
        repository.add(mechanic("M-1", "A", Specialization.REPAIR));
        Stream<Mechanic> stream = repository.stream();
        assertEquals(1, stream.count());
        assertThrows(IllegalStateException.class, stream::count);
    }
}
