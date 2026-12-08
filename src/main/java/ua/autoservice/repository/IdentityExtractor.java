package ua.autoservice.repository;

@FunctionalInterface
public interface IdentityExtractor<T> {
    String identityOf(T item);
}
