package ua.autoservice.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.model.Mechanic;
import ua.autoservice.model.Specialization;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Domain queries for mechanics. */
public class MechanicRepository extends GenericRepository<Mechanic> {
    private static final Logger logger = LoggerFactory.getLogger(MechanicRepository.class);

    public MechanicRepository() {
        super(Mechanic.class, Mechanic::badgeNumber);
    }

    public List<Mechanic> sortByName() {
        List<Mechanic> result = findAllSorted(Comparator.comparing(Mechanic::fullName));
        logger.info("Mechanic sort by full name returned {} items", result.size());
        return result;
    }

    public List<Mechanic> sortBySpecializationThenNameDescending() {
        List<Mechanic> result = findAllSorted(
                Comparator.comparing(Mechanic::specialization)
                        .thenComparing(Mechanic::fullName)
                        .reversed());
        logger.info("Mechanic multi-level sort by specialization and reversed name returned {} items",
                result.size());
        return result;
    }

    public List<Mechanic> searchByName(String fragment) {
        String query = fragment == null ? "" : fragment.toLowerCase();
        List<Mechanic> result = stream()
                .filter(mechanic -> mechanic.fullName().toLowerCase().contains(query))
                .map(mechanic -> mechanic)
                .sorted()
                .distinct()
                .limit(10)
                .toList();
        logSearch("name contains '" + fragment + "'", result.size());
        return result;
    }

    public List<Mechanic> searchByBadgeNumberRange(String fromInclusive, String toInclusive) {
        List<Mechanic> result = stream()
                .filter(mechanic -> mechanic.badgeNumber().compareTo(fromInclusive) >= 0
                        && mechanic.badgeNumber().compareTo(toInclusive) <= 0)
                .sorted(Comparator.comparing(Mechanic::badgeNumber))
                .toList();
        logSearch("badge number range", result.size());
        return result;
    }

    public List<Mechanic> searchBySpecializationAndName(
            Specialization specialization, String nameFragment) {
        String query = nameFragment == null ? "" : nameFragment.toLowerCase();
        List<Mechanic> result = stream()
                .filter(mechanic -> mechanic.specialization() == specialization
                        && mechanic.fullName().toLowerCase().contains(query))
                .sorted(Comparator.comparing(Mechanic::fullName))
                .toList();
        logSearch("specialization and name", result.size());
        return result;
    }

    public Optional<Mechanic> findFirstBySpecialization(Specialization specialization) {
        Optional<Mechanic> result = stream()
                .filter(mechanic -> mechanic.specialization() == specialization)
                .sorted()
                .findFirst();
        logger.info("Mechanic single search by specialization {} returned {}",
                specialization, result.isPresent() ? 1 : 0);
        if (result.isEmpty()) {
            logger.warn("Mechanic search returned no results for specialization {}", specialization);
        }
        return result;
    }

    public Map<Specialization, List<Mechanic>> groupBySpecialization() {
        return stream().collect(Collectors.groupingBy(Mechanic::specialization));
    }

    public Map<Specialization, Long> countBySpecialization() {
        return stream().collect(Collectors.groupingBy(Mechanic::specialization, Collectors.counting()));
    }

    private void logSearch(String criterion, int count) {
        logger.info("Mechanic search by {} found {} items", criterion, count);
        if (count == 0) {
            logger.warn("Mechanic search by {} returned an empty result", criterion);
        }
    }
}
