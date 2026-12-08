package ua.autoservice.repository;

import ua.autoservice.model.CarOwner;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SearchBenchmark {
    private static final int ITEM_COUNT = 100_000;
    private static final int WARMUP_ROUNDS = 3;
    private static final int MEASURE_ROUNDS = 9;

    private SearchBenchmark() {}

    public static void main(String[] args) {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        context.getLogger("ROOT").setLevel(Level.OFF);
        IdentityExtractor<CarOwner> extractor = CarOwner::phone;
        GenericRepository<CarOwner> repository =
                new GenericRepository<>(CarOwner.class, extractor);

        List<CarOwner> generated = new ArrayList<>(ITEM_COUNT);
        for (int i = 0; i < ITEM_COUNT; i++) {
            generated.add(new CarOwner(String.format("+380%09d", i),
                    "Owner " + i));
        }
        repository.addAll(generated);

        // Take one snapshot before timing; copying is not part of the search measurement.
        List<CarOwner> list = repository.findAll();
        String first = list.get(0).phone();
        String last = list.get(list.size() - 1).phone();
        String missing = "+380999999999";

        System.out.println("Items: " + repository.size());
        System.out.printf("%-12s | %15s | %15s%n", "Scenario", "Map median (ns)", "List median (ns)");
        benchmark("First", repository, list, extractor, first);
        benchmark("Last", repository, list, extractor, last);
        benchmark("Missing", repository, list, extractor, missing);
    }

    private static void benchmark(String label, GenericRepository<CarOwner> repository,
                                  List<CarOwner> list, IdentityExtractor<CarOwner> extractor,
                                  String identity) {
        for (int i = 0; i < WARMUP_ROUNDS; i++) {
            repository.findByIdentity(identity);
            linearSearch(list, identity, extractor);
        }

        long[] mapTimes = new long[MEASURE_ROUNDS];
        long[] listTimes = new long[MEASURE_ROUNDS];
        for (int i = 0; i < MEASURE_ROUNDS; i++) {
            long start = System.nanoTime();
            repository.findByIdentity(identity);
            mapTimes[i] = System.nanoTime() - start;

            start = System.nanoTime();
            linearSearch(list, identity, extractor);
            listTimes[i] = System.nanoTime() - start;
        }
        System.out.printf("%-12s | %15d | %15d%n", label,
                median(mapTimes), median(listTimes));
    }

    private static <E> Optional<E> linearSearch(
            List<E> items, String identity, IdentityExtractor<E> extractor) {
        for (E item : items) {
            if (identity.equals(extractor.identityOf(item))) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    private static long median(long[] values) {
        long[] sorted = values.clone();
        java.util.Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }
}
