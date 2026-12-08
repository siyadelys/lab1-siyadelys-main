package ua.autoservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.autoservice.exception.InvalidDataException;
import ua.autoservice.model.Mechanic;
import ua.autoservice.model.Specialization;
import ua.autoservice.repository.MechanicCsvReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MechanicCsvReaderTest {
    @TempDir
    Path tempDir;

    @Test
    void createsMechanicFromValidCsvLine() throws Exception {
        Mechanic mechanic = MechanicCsvReader.parseLine("M-101,Ірина Петренко,REPAIR");
        assertEquals("M-101", mechanic.badgeNumber());
        assertEquals("Ірина Петренко", mechanic.fullName());
        assertEquals(Specialization.REPAIR, mechanic.specialization());
    }

    @Test
    void parsesQuotedNameContainingComma() throws Exception {
        Mechanic mechanic = MechanicCsvReader.parseLine("M-102,\"Петренко, Ірина\",DIAGNOSTICS");
        assertEquals("Петренко, Ірина", mechanic.fullName());
    }

    @Test
    void throwsInvalidDataExceptionWhenColumnCountIsWrong() {
        assertThrows(InvalidDataException.class,
                () -> MechanicCsvReader.parseLine("M-103,Олег,REPAIR,EXTRA"));
    }

    @Test
    void throwsInvalidDataExceptionWhenSpecializationIsUnknown() {
        assertThrows(InvalidDataException.class,
                () -> MechanicCsvReader.parseLine("M-104,Олег,ASTRONAUT"));
    }

    @Test
    void throwsInvalidDataExceptionWhenNameIsMissing() {
        assertThrows(InvalidDataException.class,
                () -> MechanicCsvReader.parseLine("M-105, ,REPAIR"));
    }


    @Test
    void reportsMissingFileAsIOException() {
        Path missing = tempDir.resolve("does-not-exist.csv");
        assertThrows(IOException.class, () -> MechanicCsvReader.read(missing));
    }

    @Test
    void skipsInvalidRowsAndContinuesReading() throws IOException {
        Path csv = tempDir.resolve("mechanics.csv");
        Files.writeString(csv, "badgeNumber,fullName,specialization\n"
                + "M-201,Олена,REPAIR\n"
                + "M-202,Петро,UNKNOWN\n"
                + "M-203,Марія,PAINTING\n"
                + "M-204,Андрій,REPAIR,EXTRA\n");

        List<Mechanic> mechanics = MechanicCsvReader.read(csv);
        assertEquals(2, mechanics.size());
        assertEquals("M-201", mechanics.get(0).badgeNumber());
        assertEquals("M-203", mechanics.get(1).badgeNumber());
    }
}
