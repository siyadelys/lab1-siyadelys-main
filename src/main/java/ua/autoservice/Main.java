package ua.autoservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.model.*;
import ua.autoservice.repository.MechanicRepository;
import ua.autoservice.repository.SortOrder;
import ua.autoservice.repository.VehicleRepository;

import java.util.Comparator;
import java.util.TreeSet;
import java.util.stream.Stream;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        MechanicRepository mechanics = new MechanicRepository();
        VehicleRepository vehicles = new VehicleRepository();

        CarOwner owner1 = new CarOwner("+380000000001", "Олена Коваль");
        CarOwner owner2 = new CarOwner("+380000000002", "Іван Петренко");
        CarOwner owner3 = new CarOwner("+380000000003", "Марія Шевченко");

        mechanics.addAll(java.util.List.of(
                new Mechanic("M-003", "Іван Петренко", Specialization.REPAIR),
                new Mechanic("M-001", "Олена Коваль", Specialization.DIAGNOSTICS),
                new Mechanic("M-002", "Андрій Мельник", Specialization.REPAIR),
                new Mechanic("M-004", "Марія Шевченко", Specialization.PAINTING)));

        vehicles.addAll(java.util.List.of(
                Vehicle.of("VIN-003", "Toyota Corolla", 2021, owner1),
                Vehicle.of("VIN-001", "BMW X3", 2019, owner2),
                Vehicle.of("VIN-002", "Toyota Camry", 2023, owner3),
                Vehicle.of("VIN-004", "Toyota Corolla", 2024, owner2)));

        System.out.println("=== Природний порядок ===");
        System.out.println("Механіки: " + mechanics.findAllSorted(Comparator.naturalOrder()));
        System.out.println("Автомобілі: " + vehicles.findAllSorted(Comparator.naturalOrder()));

        System.out.println("\n=== Сортування за критеріями домену ===");
        System.out.println("Механіки за ім'ям: " + mechanics.sortByName());
        System.out.println("Механіки: спеціалізація та ім'я у зворотному порядку: "
                + mechanics.sortBySpecializationThenNameDescending());
        System.out.println("Автомобілі за роком: " + vehicles.sortByYear());
        System.out.println("Автомобілі: модель і рік за спаданням: "
                + vehicles.sortByMakeModelThenYearDescending());

        System.out.println("\n=== Сортування за identity ===");
        System.out.println("ASC: " + mechanics.findAllSortedByIdentity(SortOrder.ASC));
        System.out.println("DESC: " + mechanics.findAllSortedByIdentity(SortOrder.DESC));

        System.out.println("\n=== TreeSet із власним компаратором ===");
        TreeSet<Mechanic> bySpecialization = new TreeSet<>(
                Comparator.comparing(Mechanic::specialization));
        bySpecialization.add(new Mechanic("T-1", "Перший механік", Specialization.REPAIR));
        bySpecialization.add(new Mechanic("T-2", "Другий механік", Specialization.REPAIR));
        System.out.println("Додано два різні об'єкти однієї спеціалізації, розмір TreeSet: "
                + bySpecialization.size());

        System.out.println("\n=== Пошук механіків ===");
        System.out.println("За частиною імені: " + mechanics.searchByName("енко"));
        System.out.println("За діапазоном табельних номерів: "
                + mechanics.searchByBadgeNumberRange("M-001", "M-003"));
        System.out.println("За спеціалізацією та ім'ям: "
                + mechanics.searchBySpecializationAndName(Specialization.REPAIR, "Іван"));
        System.out.println("Перший механік-діагност: "
                + mechanics.findFirstBySpecialization(Specialization.DIAGNOSTICS)
                .map(Object::toString).orElse("Не знайдено"));

        System.out.println("\n=== Пошук автомобілів ===");
        System.out.println("За моделлю: " + vehicles.searchByModel("Toyota"));
        System.out.println("За діапазоном років: " + vehicles.searchByYearRange(2020, 2024));
        System.out.println("За роком і власником: " + vehicles.searchByYearAndOwner(2019, "Іван"));
        System.out.println("Відсутня модель: "
                + vehicles.findFirstByModel("Невідома модель").map(Object::toString).orElse("Автомобіль не знайдено"));

        System.out.println("\n=== Групування й агрегація ===");
        System.out.println("Механіки за спеціалізацією: " + mechanics.groupBySpecialization());
        System.out.println("Кількість механіків за спеціалізацією: " + mechanics.countBySpecialization());
        System.out.println("Автомобілі за роком: " + vehicles.groupByYear());
        System.out.println("Кількість за моделями: " + vehicles.countByModel());
        System.out.println("Статистика років: " + vehicles.yearStatistics());

        VehicleRepository emptyRepository = new VehicleRepository();
        System.out.println("Агрегація порожнього репозиторію: " + emptyRepository.yearStatistics());
        System.out.println("Optional.empty(): "
                + mechanics.findFirstBySpecialization(Specialization.MAINTENANCE));

        System.out.println("\n=== Дробові значення ===");
        Mechanic costMechanic = new Mechanic("C-1", "Майстер", Specialization.REPAIR);
        Vehicle costVehicle = Vehicle.of("COST-VIN", "Demo", 2022, owner1);
        var cheaperOrder = ServiceOrder.of(costVehicle, costMechanic,
                java.time.LocalDate.now().minusDays(1), null, 1000.25, OrderStatus.OPEN);
        var expensiveOrder = ServiceOrder.of(costVehicle, costMechanic,
                java.time.LocalDate.now(), null, 1000.75, OrderStatus.OPEN);
        System.out.println("Замовлення за вартістю: "
                + Stream.of(expensiveOrder, cheaperOrder)
                .sorted(Comparator.comparingDouble(ServiceOrder::getEstimatedCost)).toList());

        System.out.println("\n=== Одноразовість стріму ===");
        Stream<Mechanic> oneShot = mechanics.stream();
        System.out.println("Перший прохід: " + oneShot.count());
        try {
            oneShot.forEach(System.out::println);
        } catch (IllegalStateException ex) {
            logger.warn("Повторне використання спожитого стріму перехоплено: {}", ex.toString());
            System.out.println("Повторне використання стріму неможливе: " + ex.getClass().getSimpleName());
        }

        logger.info("Lab 5 demonstration completed");
        System.out.println("\nЛабораторну роботу №5 продемонстровано.");
    }
}
