package com.se430.hms.database;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.se430.hms.ApplicationContext;
import com.se430.hms.DemoData;
import com.se430.hms.model.DashboardSummary;
import com.se430.hms.repository.DepartmentRepository;
import com.se430.hms.support.MutableClock;
import com.se430.hms.util.Money;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("database")
@DisplayName("SQLite database")
class DatabaseTest {

    @Nested
    @DisplayName("stored in a file")
    class FileDatabase {

        @TempDir
        private Path folder;

        @Test
        void createsMissingFolderAndKeepsDataAfterRestart() {
            Path file = folder.resolve("new-folder/hospital.db");
            try (Database database = Database.open(file)) {
                new DepartmentRepository(database).insert("Cardiology", "Heart care");
            }

            assertTrue(Files.exists(file));
            try (Database reopened = Database.open(file)) {
                assertEquals("Cardiology", new DepartmentRepository(reopened).findAll().getFirst().name());
            }
        }

        @Test
        void loadsDemoDataOnlyOnce() {
            MutableClock clock = new MutableClock(LocalDateTime.of(2027, 1, 10, 9, 0));
            try (ApplicationContext context = new ApplicationContext(Database.open(folder.resolve("a.db")), clock)) {
                DemoData.loadIfEmpty(context);
                DemoData.loadIfEmpty(context);

                DashboardSummary summary = context.dashboard().summary();
                assertAll("dashboard",
                        () -> assertEquals(12, summary.patients()),
                        () -> assertEquals(5, summary.doctors()),
                        () -> assertEquals(0, summary.appointmentsToday()),
                        () -> assertEquals(4, summary.upcomingAppointments().size()),
                        () -> assertEquals(Money.of("130.50"), summary.outstandingBalance()));
            }
        }

        @Test
        void reportsFolderThatCannotBeCreated() throws IOException {
            Path file = Files.createFile(folder.resolve("not-a-folder"));
            DataAccessException error = assertThrows(DataAccessException.class,
                    () -> Database.open(file.resolve("hospital.db")));
            assertInstanceOf(IOException.class, error.getCause());
        }

        @Test
        void reportsFileThatIsNotADatabase() throws IOException {
            Path file = Files.writeString(folder.resolve("text.db"), "This is not a database. ".repeat(100));
            DataAccessException error = assertThrows(DataAccessException.class, () -> Database.open(file));
            assertInstanceOf(SQLException.class, error.getCause());
        }
    }

    @Nested
    @DisplayName("while running SQL")
    class Sql {

        private final Database database = Database.inMemory();

        private long countDepartments() {
            return database.queryNumber("SELECT COUNT(*) FROM departments");
        }

        @ParameterizedTest(name = "table {0} exists")
        @ValueSource(strings = {"users", "departments", "patients", "doctors", "appointments",
                "prescriptions", "invoices", "payments"})
        void createsEveryTable(String table) {
            assertEquals(0, database.queryNumber("SELECT COUNT(*) FROM " + table));
        }

        @Test
        void enforcesForeignKeys() {
            assertThrows(DataAccessException.class, () -> database.update("""
                    INSERT INTO appointments (patient_id, doctor_id, start_time, reason, status)
                    VALUES (77, 88, '2027-01-11T10:00:00', 'No such people', 'SCHEDULED')"""));
        }

        @Test
        void rollsBackTheWholeTransactionAfterAnError() {
            assertThrows(DataAccessException.class, () -> database.inTransaction(() -> {
                database.insert("INSERT INTO departments (name) VALUES (?)", "Cardiology");
                database.insert("INSERT INTO departments (name) VALUES (?)", "Cardiology");
            }));
            assertEquals(0, countDepartments());
        }

        @Test
        void treatsInputAsDataAndNotAsSql() {
            String attack = "x'); DROP TABLE departments; --";
            database.insert("INSERT INTO departments (name) VALUES (?)", attack);
            assertEquals(1, countDepartments());
        }

        @Test
        void reportsInvalidQueries() {
            assertThrows(DataAccessException.class, () -> database.queryNumber("SELECT * FROM missing"));
        }

        @Test
        void answersQuickly() {
            assertTimeout(Duration.ofSeconds(2), this::countDepartments);
        }
    }
}
