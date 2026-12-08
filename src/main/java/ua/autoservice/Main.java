package ua.autoservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.exception.DuplicateIdentityException;
import ua.autoservice.model.*;
import ua.autoservice.repository.GenericRepository;
import ua.autoservice.repository.MechanicCsvReader;
import ua.autoservice.util.AutoserviceUtils;

import java.io.IOException;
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
    }
}
