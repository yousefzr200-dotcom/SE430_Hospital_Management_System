package com.se430.hms.repository;

import com.se430.hms.database.Database;
import com.se430.hms.database.SqlTypes;
import com.se430.hms.model.BloodType;
import com.se430.hms.model.Gender;
import com.se430.hms.model.Page;
import com.se430.hms.model.Patient;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PatientRepository {

    private final Database database;

    public PatientRepository(Database database) {
        this.database = database;
    }

    public Patient insert(Patient patient) {
        long id = database.insert("""
                INSERT INTO patients
                    (full_name, national_id, date_of_birth, gender, phone, blood_type, address)
                VALUES (?, ?, ?, ?, ?, ?, ?)""",
                patient.fullName(), patient.nationalId(), patient.dateOfBirth(), patient.gender(),
                patient.phone(), patient.bloodType(), patient.address());
        return patient.withId(id);
    }

    public void update(Patient patient) {
        database.update("""
                UPDATE patients
                SET full_name = ?, national_id = ?, date_of_birth = ?, gender = ?, phone = ?,
                    blood_type = ?, address = ?
                WHERE id = ?""",
                patient.fullName(), patient.nationalId(), patient.dateOfBirth(), patient.gender(),
                patient.phone(), patient.bloodType(), patient.address(), patient.id());
    }

    public void delete(long id) {
        database.update("DELETE FROM patients WHERE id = ?", id);
    }

    public Optional<Patient> findById(long id) {
        return database.queryOne("SELECT * FROM patients WHERE id = ?", PatientRepository::map, id);
    }

    public List<Patient> findAll() {
        return database.query("SELECT * FROM patients ORDER BY full_name, id", PatientRepository::map);
    }

    public List<Patient> findPage(int offset) {
        return database.query("SELECT * FROM patients ORDER BY full_name, id LIMIT ? OFFSET ?",
                PatientRepository::map, Page.SIZE, offset);
    }

    /** Case-insensitive "contains" search; INSTR treats % and _ as ordinary characters. */
    public List<Patient> search(String keyword) {
        return database.query("""
                SELECT * FROM patients
                WHERE INSTR(LOWER(full_name), LOWER(?1)) > 0
                   OR INSTR(national_id, ?1) > 0
                   OR INSTR(phone, ?1) > 0
                ORDER BY full_name, id""", PatientRepository::map, keyword);
    }

    public long count() {
        return database.queryNumber("SELECT COUNT(*) FROM patients");
    }

    public boolean nationalIdExists(String nationalId, long excludedId) {
        return database.queryNumber("SELECT COUNT(*) FROM patients WHERE national_id = ? AND id <> ?",
                nationalId, excludedId) > 0;
    }

    public long countAppointments(long id) {
        return database.queryNumber("SELECT COUNT(*) FROM appointments WHERE patient_id = ?", id);
    }

    private static Patient map(ResultSet row) throws SQLException {
        return new Patient(
                row.getLong("id"),
                row.getString("full_name"),
                row.getString("national_id"),
                SqlTypes.date(row, "date_of_birth"),
                SqlTypes.constant(row, "gender", Gender.class),
                row.getString("phone"),
                SqlTypes.constant(row, "blood_type", BloodType.class),
                row.getString("address"));
    }
}
