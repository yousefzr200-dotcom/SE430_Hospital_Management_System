package com.se430.hms.repository;

import com.se430.hms.database.Database;
import com.se430.hms.database.SqlTypes;
import com.se430.hms.model.Prescription;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PrescriptionRepository {

    private final Database database;

    public PrescriptionRepository(Database database) {
        this.database = database;
    }

    public long insert(Prescription prescription) {
        return database.insert("""
                INSERT INTO prescriptions
                    (appointment_id, diagnosis, medication, dosage, duration_days, instructions, issued_on)
                VALUES (?, ?, ?, ?, ?, ?, ?)""",
                prescription.appointmentId(), prescription.diagnosis(), prescription.medication(),
                prescription.dosage(), prescription.durationDays(), prescription.instructions(),
                prescription.issuedOn());
    }

    public List<Prescription> findAll() {
        return database.query("SELECT * FROM prescriptions ORDER BY issued_on DESC, id DESC",
                PrescriptionRepository::map);
    }

    public List<Prescription> findByAppointment(long appointmentId) {
        return database.query("SELECT * FROM prescriptions WHERE appointment_id = ? ORDER BY id",
                PrescriptionRepository::map, appointmentId);
    }

    private static Prescription map(ResultSet row) throws SQLException {
        return new Prescription(
                row.getLong("id"),
                row.getLong("appointment_id"),
                row.getString("diagnosis"),
                row.getString("medication"),
                row.getString("dosage"),
                row.getInt("duration_days"),
                row.getString("instructions"),
                SqlTypes.date(row, "issued_on"));
    }
}
