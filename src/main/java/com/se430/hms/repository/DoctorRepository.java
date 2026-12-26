package com.se430.hms.repository;

import com.se430.hms.database.Database;
import com.se430.hms.database.SqlTypes;
import com.se430.hms.model.Department;
import com.se430.hms.model.Doctor;
import com.se430.hms.model.Page;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DoctorRepository {

    private static final String SELECT = """
            SELECT d.*, p.name AS department_name, p.description AS department_description
            FROM doctors d
            JOIN departments p ON p.id = d.department_id
            """;
    private static final String ORDER = " ORDER BY d.full_name, d.id";

    private final Database database;

    public DoctorRepository(Database database) {
        this.database = database;
    }

    public Doctor insert(Doctor doctor) {
        long id = database.insert("""
                INSERT INTO doctors
                    (full_name, email, phone, department_id, specialization, consultation_fee_cents)
                VALUES (?, ?, ?, ?, ?, ?)""",
                doctor.fullName(), doctor.email(), doctor.phone(), doctor.department().id(),
                doctor.specialization(), doctor.consultationFee());
        return doctor.withId(id);
    }

    public void update(Doctor doctor) {
        database.update("""
                UPDATE doctors
                SET full_name = ?, email = ?, phone = ?, department_id = ?, specialization = ?,
                    consultation_fee_cents = ?
                WHERE id = ?""",
                doctor.fullName(), doctor.email(), doctor.phone(), doctor.department().id(),
                doctor.specialization(), doctor.consultationFee(), doctor.id());
    }

    public Optional<Doctor> findById(long id) {
        return database.queryOne(SELECT + " WHERE d.id = ?", DoctorRepository::map, id);
    }

    public List<Doctor> findAll() {
        return database.query(SELECT + ORDER, DoctorRepository::map);
    }

    public List<Doctor> findPage(int offset) {
        return database.query(SELECT + ORDER + " LIMIT ? OFFSET ?", DoctorRepository::map, Page.SIZE, offset);
    }

    /** Case-insensitive "contains" search; INSTR treats % and _ as ordinary characters. */
    public List<Doctor> search(String keyword) {
        return database.query(SELECT + """
                WHERE INSTR(LOWER(d.full_name), LOWER(?1)) > 0
                   OR INSTR(LOWER(d.specialization), LOWER(?1)) > 0
                   OR INSTR(LOWER(p.name), LOWER(?1)) > 0
                """ + ORDER, DoctorRepository::map, keyword);
    }

    public long count() {
        return database.queryNumber("SELECT COUNT(*) FROM doctors");
    }

    public boolean emailExists(String email, long excludedId) {
        return database.queryNumber("SELECT COUNT(*) FROM doctors WHERE email = ? AND id <> ?",
                email, excludedId) > 0;
    }

    private static Doctor map(ResultSet row) throws SQLException {
        return new Doctor(
                row.getLong("id"),
                row.getString("full_name"),
                row.getString("email"),
                row.getString("phone"),
                new Department(row.getLong("department_id"), row.getString("department_name"),
                        row.getString("department_description")),
                row.getString("specialization"),
                SqlTypes.money(row, "consultation_fee_cents"));
    }
}
