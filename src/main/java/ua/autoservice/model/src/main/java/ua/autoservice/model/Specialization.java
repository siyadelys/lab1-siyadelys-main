
package ua.autoservice.model;

public enum Specialization {
    DIAGNOSTICS("Діагностика"),
    REPAIR("Ремонт"),
    MAINTENANCE("Технічне обслуговування"),
    PAINTING("Фарбування");

    private final String displayName;

    Specialization(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
