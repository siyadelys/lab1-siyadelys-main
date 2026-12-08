package ua.autoservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.exception.DuplicateIdentityException;
import ua.autoservice.model.*;
import ua.autoservice.repository.GenericRepository;
import ua.autoservice.exception.InvalidDataException;
import ua.autoservice.model.*;
import ua.autoservice.repository.MechanicCsvReader;
import ua.autoservice.util.AutoserviceUtils;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        if (args.length > 0 && "benchmark".equalsIgnoreCase(args[0])) {
            ua.autoservice.repository.SearchBenchmark.main(new String[0]);
            return;
        }
        System.out.println("=== Репозиторії трьох типів ===");

        GenericRepository<Mechanic> mechanics =
                new GenericRepository<>(Mechanic.class, Mechanic::badgeNumber);
        GenericRepository<Vehicle> vehicles =
                new GenericRepository<>(Vehicle.class, Vehicle::vinCode);
        GenericRepository<ServiceOrder> orders =
                new GenericRepository<>(ServiceOrder.class,
                        order -> order.getVehicle().vinCode() + "-" + order.getStartDate());

        CarOwner owner = new CarOwner("+380000000001", "Олена Коваль");
        Vehicle vehicle = Vehicle.of("VIN-DEMO-001", "Toyota Corolla", 2021, owner);
        Mechanic mechanic = new Mechanic("M-DEMO-01", "Іван Петренко", Specialization.REPAIR);
        ServiceOrder order = ServiceOrder.of(vehicle, mechanic, LocalDate.now().minusDays(2),
                null, 2500.0, OrderStatus.IN_PROGRESS);

        vehicles.add(vehicle);
        mechanics.add(mechanic);
        orders.add(order);

        System.out.println("Пошук механіка: " + mechanics.findByIdentity("M-DEMO-01").orElse(null));
        System.out.println("Відсутній механік: " + mechanics.findByIdentity("M-UNKNOWN"));
        System.out.println("Пошук автомобіля: " + vehicles.findByIdentity("VIN-DEMO-001").orElse(null));
        System.out.println("Пошук замовлення: " + orders.findByIdentity(
                "VIN-DEMO-001-" + order.getStartDate()).orElse(null));

        System.out.println("\n=== Завантаження механіків із CSV ===");
        Path csvPath = Path.of("src/main/resources/data/mechanics.csv");
        try {
            List<Mechanic> fromCsv = MechanicCsvReader.read(csvPath);
            GenericRepository<Mechanic> csvRepository =
                    new GenericRepository<>(Mechanic.class, Mechanic::badgeNumber);
            for (Mechanic item : fromCsv) {
                try {
                    csvRepository.add(item);
                } catch (DuplicateIdentityException ex) {
                    System.out.println("Дублікат із CSV пропущено: " + ex.getMessage());
                }
            }
            System.out.println("У репозиторії після CSV: " + csvRepository.size());
            System.out.println("Усі механіки: " + csvRepository.findAll());

            Mechanic duplicate = fromCsv.get(0);
            try {
                csvRepository.add(duplicate);
            } catch (DuplicateIdentityException ex) {
                System.out.println("add: дублікат відхилено — " + ex.getMessage());
            }
            System.out.println("addIfAbsent для дубліката: " + csvRepository.addIfAbsent(duplicate));
            System.out.println("Кількість після спроб дублювання: " + csvRepository.size());
            System.out.println("Видалення наявного M-007: " + csvRepository.removeByIdentity("M-007"));
            System.out.println("Видалення відсутнього M-999: " + csvRepository.removeByIdentity("M-999"));
        } catch (IOException ex) {
            logger.error("Unable to read mechanics CSV", ex);
            System.out.println("Не вдалося прочитати CSV: " + ex.getMessage());
        }

        System.out.println("\n=== Перевірка некоректної identity ===");
        try {
            mechanics.findByIdentity(" ");
        } catch (IllegalArgumentException ex) {
            System.out.println("Некоректний запит відхилено: " + ex.getMessage());
        }

        System.out.println("\n=== Обчислення з попередніх лабораторних ===");
        System.out.println("Вік автомобіля: " + AutoserviceUtils.vehicleAgeYears(vehicle));
System.out.println("Програму завершено.");

demonstrateExceptionsAndLogging();
}

  private static void demonstrateExceptionsAndLogging() {
        logger.info("Програму автосервісу запущено");

        Path csvPath = Path.of("src/main/resources/data/mechanics.csv");
        List<Mechanic> mechanics = List.of();

        System.out.println("=== Читання механіків із CSV ===");
        try {
            mechanics = MechanicCsvReader.read(csvPath);
            mechanics.forEach(System.out::println);
            logger.info("Операцію читання механіків успішно завершено");
        } catch (NoSuchFileException | AccessDeniedException ex) {
            logger.error("Файл відсутній або недоступний: {}", csvPath, ex);
            System.out.println("Не вдалося відкрити CSV-файл: " + ex.getMessage());
        } catch (IOException | SecurityException ex) {
            logger.error("Помилка під час читання CSV-файлу", ex);
            System.out.println("Помилка читання файлу: " + ex.getMessage());
        } finally {
            logger.info("Завершено спробу читання CSV-файлу (finally)");
        }

        System.out.println("\n=== Демонстрація відсутнього файлу ===");
        try {
            MechanicCsvReader.read(Path.of("src/main/resources/data/missing-mechanics.csv"));
        } catch (NoSuchFileException | AccessDeniedException ex) {
            logger.warn("Продемонстровано обробку відсутнього або недоступного файлу: {}", ex.getMessage());
            System.out.println("Файл відсутній або недоступний — помилку оброблено.");
        } catch (IOException | SecurityException ex) {
            logger.error("Інша помилка доступу до файлу", ex);
        }

        System.out.println("\n=== Демонстрація власного виключення ===");
        try {
            MechanicCsvReader.parseLine("M-404, ,REPAIR");
        } catch (InvalidDataException ex) {
            logger.warn("Перехоплено InvalidDataException: {}", ex.getMessage());
            System.out.println("Некоректні дані: " + ex.getMessage());
        }

        System.out.println("\n=== Демонстрація стандартного виключення ===");
        try {
            Specialization.valueOf("PILOT");
        } catch (IllegalArgumentException ex) {
            logger.warn("Перехоплено стандартне виключення: {}", ex.getMessage());
            System.out.println("Такої спеціалізації не існує.");
        }

        System.out.println("\n=== Порушення правила домену ===");
        try {
            new Mechanic(" ", "Некоректний механік", Specialization.REPAIR);
        } catch (IllegalArgumentException ex) {
            logger.warn("Перехоплено порушення правила домену: {}", ex.getMessage());
            System.out.println("Помилка домену: " + ex.getMessage());
        }

        System.out.println("\n=== Обчислювані методи ===");
        if (!mechanics.isEmpty()) {
            Mechanic mechanic = mechanics.get(0);
            CarOwner owner = new CarOwner("+380000000000", "Тестовий власник");
            Vehicle vehicle = Vehicle.of("VIN-TEST-001", "Toyota Corolla", 2018, owner);
            ServiceOrder order = ServiceOrder.of(vehicle, mechanic,
                    LocalDate.now().minusDays(5), LocalDate.now().minusDays(2),
                    4500.0, OrderStatus.COMPLETED);

            System.out.println("Тривалість ремонту: " + AutoserviceUtils.workDays(order) + " днів");
            System.out.println("Вік автомобіля: " + AutoserviceUtils.vehicleAgeYears(vehicle) + " років");
        }

        logger.info("Програму успішно завершено");
    }
}
