package ua.autoservice.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.model.Vehicle;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Domain queries for vehicles. */
public class VehicleRepository extends GenericRepository<Vehicle> {
    private static final Logger logger = LoggerFactory.getLogger(VehicleRepository.class);

    public VehicleRepository() {
        super(Vehicle.class, Vehicle::vinCode);
    }

    public List<Vehicle> sortByYear() {
        List<Vehicle> result = findAllSorted(Comparator.comparingInt(Vehicle::year));
        logger.info("Vehicle sort by year returned {} items", result.size());
        return result;
    }

    public List<Vehicle> sortByMakeModelThenYearDescending() {
        List<Vehicle> result = findAllSorted(
                Comparator.comparing(Vehicle::makeModel)
                        .thenComparing(Comparator.comparingInt(Vehicle::year).reversed()));
        logger.info("Vehicle multi-level sort by model and descending year returned {} items",
                result.size());
        return result;
    }

    public List<Vehicle> searchByModel(String fragment) {
        String query = fragment == null ? "" : fragment.toLowerCase();
        List<Vehicle> result = stream()
                .filter(vehicle -> vehicle.makeModel().toLowerCase().contains(query))
                .map(vehicle -> vehicle)
                .sorted()
                .distinct()
                .limit(20)
                .toList();
        logSearch("model contains '" + fragment + "'", result.size());
        return result;
    }

    public List<Vehicle> searchByYearRange(int fromInclusive, int toInclusive) {
        List<Vehicle> result = stream()
                .filter(vehicle -> vehicle.year() >= fromInclusive && vehicle.year() <= toInclusive)
                .sorted(Comparator.comparingInt(Vehicle::year))
                .toList();
        logSearch("year range " + fromInclusive + ".." + toInclusive, result.size());
        return result;
    }

    public List<Vehicle> searchByYearAndOwner(int year, String ownerNameFragment) {
        String query = ownerNameFragment == null ? "" : ownerNameFragment.toLowerCase();
        List<Vehicle> result = stream()
                .filter(vehicle -> vehicle.year() == year
                        && vehicle.owner().name().toLowerCase().contains(query))
                .sorted(Comparator.comparing(Vehicle::vinCode))
                .toList();
        logSearch("year and owner name", result.size());
        return result;
    }

    public Optional<Vehicle> findFirstByModel(String model) {
        Optional<Vehicle> result = stream()
                .filter(vehicle -> vehicle.makeModel().equalsIgnoreCase(model))
                .sorted()
                .findFirst();
        logger.info("Vehicle single search by model '{}' returned {}", model, result.isPresent() ? 1 : 0);
        if (result.isEmpty()) {
            logger.warn("Vehicle search returned no results for model '{}'", model);
        }
        return result;
    }

    public Map<Integer, List<Vehicle>> groupByYear() {
        return stream().collect(Collectors.groupingBy(Vehicle::year));
    }

    public Map<String, Long> countByModel() {
        return stream().collect(Collectors.groupingBy(Vehicle::makeModel, Collectors.counting()));
    }

    public DoubleSummaryStatistics yearStatistics() {
        return stream().mapToDouble(Vehicle::year).summaryStatistics();
    }

    private void logSearch(String criterion, int count) {
        logger.info("Vehicle search by {} found {} items", criterion, count);
        if (count == 0) {
            logger.warn("Vehicle search by {} returned an empty result", criterion);
        }
    }
}
