package com.se430.hms.database;

import java.nio.file.Path;
import java.util.List;

/** Prints the tables, row counts and relationships of a database file, to verify what is stored. */
public final class DatabaseReport {

    private DatabaseReport() {
    }

    public static void main(String[] args) {
        Path file = Path.of(args.length > 0 ? args[0] : "database/hospital.db");
        try (Database database = Database.open(file)) {
            System.out.println("Database file: " + file);
            System.out.println("Integrity check: " + text(database, "PRAGMA integrity_check").getFirst());
            System.out.println("Foreign key violations: " + text(database, "PRAGMA foreign_key_check").size());
            System.out.println();
            for (String table : text(database, """
                    SELECT name FROM sqlite_master
                    WHERE type = 'table' AND name NOT LIKE 'sqlite%' ORDER BY name""")) {
                System.out.printf("%-15s %3d rows   foreign keys: %s%n", table,
                        database.queryNumber("SELECT COUNT(*) FROM " + table),
                        String.join(", ", text(database,
                                "SELECT \"from\" || ' -> ' || \"table\" FROM pragma_foreign_key_list('" + table + "')")));
            }
            System.out.println();
            System.out.println("SELECT appointments JOIN patients JOIN doctors:");
            text(database, """
                    SELECT printf('%-3d %-20s %-16s %-14s %s', a.id, a.start_time, p.full_name, d.full_name, a.status)
                    FROM appointments a JOIN patients p ON p.id = a.patient_id
                    JOIN doctors d ON d.id = a.doctor_id ORDER BY a.id""").forEach(System.out::println);
        }
    }

    private static List<String> text(Database database, String sql) {
        return database.query(sql, row -> row.getString(1));
    }
}
