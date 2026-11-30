package ua.autoservice;

/** Package-private example: Main can access this class because it is in the same package. */
final class PackagePrivateDemo {
    static final String ACCESS_LEVEL = "package-private";

    private PackagePrivateDemo() {}

    static String describe() {
        return "Доступ до package-private члена: " + ACCESS_LEVEL;
    }
}
