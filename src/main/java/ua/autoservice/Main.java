package ua.autoservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
