package ua.autoservice.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.exception.DuplicateIdentityException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/** Generic in-memory repository indexed by a domain identity. */
public class GenericRepository<T> {
    private static final Logger logger = LoggerFactory.getLogger(GenericRepository.class);

    private final Class<T> type;
    private final IdentityExtractor<T> extractor;
    private final Map<String, T> items = new LinkedHashMap<>();

    public GenericRepository(Class<T> type, IdentityExtractor<T> extractor) {
        if (type == null || extractor == null) {
            throw new IllegalArgumentException("Type and identity extractor must not be null");
        }
        this.type = type;
        this.extractor = extractor;
    }

    public void add(T item) {
        String identity = identityOf(item);
        if (items.containsKey(identity)) {
            logger.warn("Rejected duplicate {} identity: {}", type.getSimpleName(), identity);
            throw new DuplicateIdentityException(identity, type.getSimpleName());
        }
        items.put(identity, item);
        logger.info("Added {} with identity {}", type.getSimpleName(), identity);
    }

    public boolean addIfAbsent(T item) {
        String identity = identityOf(item);
        if (items.containsKey(identity)) {
            logger.warn("Ignored duplicate {} identity: {}", type.getSimpleName(), identity);
            return false;
        }
        items.put(identity, item);
        logger.info("Added {} with identity {}", type.getSimpleName(), identity);
        return true;
    }

    public void addAll(Collection<? extends T> values) {
        if (values == null) {
            throw new IllegalArgumentException("Items collection must not be null");
        }
        values.forEach(this::add);
    }

    public boolean removeByIdentity(String identity) {
        validateIdentity(identity);
        T removed = items.remove(identity);
        if (removed == null) {
            logger.warn("{} with identity {} was not found for removal", type.getSimpleName(), identity);
            return false;
        }
        logger.info("Removed {} with identity {}", type.getSimpleName(), identity);
        return true;
    }

    public Optional<T> findByIdentity(String identity) {
        validateIdentity(identity);
        T found = items.get(identity);
        if (found == null) {
            logger.warn("{} with identity {} was not found", type.getSimpleName(), identity);
        } else {
            logger.info("Found {} with identity {}", type.getSimpleName(), identity);
        }
        return Optional.ofNullable(found);
    }

    /** Returns an immutable defensive snapshot of repository values. */
    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    /** Returns a one-shot stream over current repository values without making a list copy. */
    public Stream<T> stream() {
        return items.values().stream();
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator must not be null");
        }
        List<T> result = stream().sorted(comparator).toList();
        logger.info("Sorted {} by custom comparator; returned {} items", type.getSimpleName(), result.size());
        return result;
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        if (order == null) {
            throw new IllegalArgumentException("Sort order must not be null");
        }
        Comparator<String> comparator = Comparator.naturalOrder();
        if (order == SortOrder.DESC) {
            comparator = comparator.reversed();
        }
        List<T> result = items.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(comparator))
                .map(Map.Entry::getValue)
                .toList();
        logger.info("Sorted {} by identity {}: {} items", type.getSimpleName(), order, result.size());
        return result;
    }

    public int size() {
        return items.size();
    }

    private void validateIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            throw new IllegalArgumentException("Identity must not be null or blank");
        }
    }

    private String identityOf(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null");
        }
        String identity = extractor.identityOf(item);
        if (identity == null || identity.isBlank()) {
            throw new IllegalArgumentException("Identity must not be null or blank");
        }
        return identity;
    }
}
