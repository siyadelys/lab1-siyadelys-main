package ua.autoservice.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.exception.DuplicateIdentityException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    public void addAll(Collection<? extends T> items) {
        if (items == null) {
            logger.error("Cannot add a null collection to {}", type.getSimpleName());
            throw new IllegalArgumentException("Items collection must not be null");
        }
        for (T item : items) {
            add(item);
        }
    }

    public boolean removeByIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            logger.error("Identity must not be null or blank for {}", type.getSimpleName());
            throw new IllegalArgumentException("Identity must not be null or blank");
        }
        T removed = items.remove(identity);
        if (removed == null) {
            logger.warn("{} with identity {} was not found for removal", type.getSimpleName(), identity);
            return false;
        }
        logger.info("Removed {} with identity {}", type.getSimpleName(), identity);
        return true;
    }

    public Optional<T> findByIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            logger.error("Identity must not be null or blank for {}", type.getSimpleName());
            throw new IllegalArgumentException("Identity must not be null or blank");
        }
        T found = items.get(identity);
        if (found == null) {
            logger.warn("{} with identity {} was not found", type.getSimpleName(), identity);
        } else {
            logger.info("Found {} with identity {}", type.getSimpleName(), identity);
        }
        return Optional.ofNullable(found);
    }

    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public int size() {
        return items.size();
    }

    private String identityOf(T item) {
        if (item == null) {
            logger.error("Cannot store null in {}", type.getSimpleName());
            throw new IllegalArgumentException("Item must not be null");
        }
        String identity = extractor.identityOf(item);
        if (identity == null || identity.isBlank()) {
            logger.error("Empty identity for {}", type.getSimpleName());
            throw new IllegalArgumentException("Identity must not be null or blank");
        }
        return identity;
    }
}
