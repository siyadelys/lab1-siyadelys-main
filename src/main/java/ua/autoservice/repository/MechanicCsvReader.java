package ua.autoservice.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.autoservice.exception.InvalidDataException;
import ua.autoservice.model.Mechanic;
import ua.autoservice.model.Specialization;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Reads independent Mechanic records from CSV: badgeNumber,fullName,specialization. */
public final class MechanicCsvReader {
    private static final Logger logger = LoggerFactory.getLogger(MechanicCsvReader.class);

    private MechanicCsvReader() {}

    public static List<Mechanic> read(Path path) throws IOException {
        List<Mechanic> mechanics = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.isBlank()) {
                    logger.warn("Порожній рядок CSV №{} пропущено", lineNumber);
                    continue;
                }
                if (lineNumber == 1 && line.trim().equalsIgnoreCase(
                        "badgeNumber,fullName,specialization")) {
                    continue;
                }

                try {
                    Mechanic mechanic = parseLine(line);
                    mechanics.add(mechanic);
                    logger.info("Механіка успішно завантажено з CSV: {}", mechanic.badgeNumber());
                } catch (InvalidDataException ex) {
                    logger.warn("Некоректний рядок CSV №{} пропущено: {}", lineNumber, ex.getMessage());
                }
            }
        }

        logger.info("Читання CSV завершено. Завантажено механіків: {}", mechanics.size());
        return mechanics;
    }

    public static Mechanic parseLine(String line) throws InvalidDataException {
        if (line == null || line.isBlank()) {
            throw new InvalidDataException("Рядок не повинен бути порожнім");
        }

        List<String> fields = parseCsvFields(line);
        if (fields.size() != 3) {
            throw new InvalidDataException("Очікується 3 поля, отримано: " + fields.size());
        }

        String badgeNumber = fields.get(0).trim();
        String fullName = fields.get(1).trim();
        String specializationText = fields.get(2).trim().toUpperCase(Locale.ROOT);

        if (badgeNumber.isBlank()) {
            throw new InvalidDataException("Не вказано табельний номер механіка");
        }
        if (fullName.isBlank()) {
            throw new InvalidDataException("Не вказано ім'я механіка");
        }

        try {
            return new Mechanic(badgeNumber, fullName, Specialization.valueOf(specializationText));
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new InvalidDataException("Невідома спеціалізація або некоректні дані: "
                    + fields.get(2), ex);
        }
    }

    /** CSV parser supports quoted values, commas inside quotes and escaped double quotes. */
    private static List<String> parseCsvFields(String line) throws InvalidDataException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (current == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (current == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }

        if (quoted) {
            throw new InvalidDataException("Незакриті лапки в CSV-рядку");
        }
        fields.add(field.toString());
        return fields;
    }
}
