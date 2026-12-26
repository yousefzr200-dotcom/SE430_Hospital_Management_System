package com.se430.hms.repository;

import com.se430.hms.database.Database;
import com.se430.hms.database.SqlTypes;
import com.se430.hms.model.Appointment;
import com.se430.hms.model.AppointmentStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class AppointmentRepository {

    private static final String SELECT = """
            SELECT a.*, p.full_name AS patient_name, d.full_name AS doctor_name
            FROM appointments a
            JOIN patients p ON p.id = a.patient_id
            JOIN doctors d ON d.id = a.doctor_id
            """;

    private final Database database;

    public AppointmentRepository(Database database) {
        this.database = database;
    }

    public long insert(long patientId, long doctorId, LocalDateTime start, String reason,
                       AppointmentStatus status) {
        return database.insert("""
                INSERT INTO appointments (patient_id, doctor_id, start_time, reason, status)
                VALUES (?, ?, ?, ?, ?)""", patientId, doctorId, start, reason, status);
    }

    public void update(long id, long doctorId, LocalDateTime start, String reason) {
        database.update("UPDATE appointments SET doctor_id = ?, start_time = ?, reason = ? WHERE id = ?",
                doctorId, start, reason, id);
    }

    public void updateStatus(long id, AppointmentStatus status) {
        database.update("UPDATE appointments SET status = ? WHERE id = ?", status, id);
    }

    public Optional<Appointment> findById(long id) {
        return database.queryOne(SELECT + " WHERE a.id = ?", AppointmentRepository::map, id);
    }

    public List<Appointment> findAll() {
        return database.query(SELECT + " ORDER BY a.start_time DESC, a.id", AppointmentRepository::map);
    }

    public List<Appointment> findByPatient(long patientId) {
        return database.query(SELECT + " WHERE a.patient_id = ? ORDER BY a.start_time DESC, a.id",
                AppointmentRepository::map, patientId);
    }

    public List<Appointment> findUpcoming(LocalDateTime from, int limit) {
        return database.query(SELECT
                        + " WHERE a.status = 'SCHEDULED' AND a.start_time >= ? ORDER BY a.start_time LIMIT ?",
                AppointmentRepository::map, from, limit);
    }

    public List<Appointment> findCompletedWithoutInvoice() {
        return database.query(SELECT + """
                WHERE a.status = 'COMPLETED'
                  AND NOT EXISTS (SELECT 1 FROM invoices i WHERE i.appointment_id = a.id)
                ORDER BY a.start_time DESC, a.id""", AppointmentRepository::map);
    }

    public long countOn(LocalDate day) {
        return database.queryNumber("""
                SELECT COUNT(*) FROM appointments
                WHERE status <> 'CANCELLED' AND DATE(start_time) = ?""", day);
    }

    public boolean isDoctorBusy(long doctorId, LocalDateTime start, long excludedId) {
        return database.queryNumber("""
                SELECT COUNT(*) FROM appointments
                WHERE doctor_id = ? AND start_time = ? AND id <> ? AND status <> 'CANCELLED'""",
                doctorId, start, excludedId) > 0;
    }

    public boolean isPatientBusy(long patientId, LocalDateTime start, long excludedId) {
        return database.queryNumber("""
                SELECT COUNT(*) FROM appointments
                WHERE patient_id = ? AND start_time = ? AND id <> ? AND status <> 'CANCELLED'""",
                patientId, start, excludedId) > 0;
    }

    private static Appointment map(ResultSet row) throws SQLException {
        return new Appointment(
                row.getLong("id"),
                row.getLong("patient_id"),
                row.getString("patient_name"),
                row.getLong("doctor_id"),
                row.getString("doctor_name"),
                SqlTypes.dateTime(row, "start_time"),
                row.getString("reason"),
                SqlTypes.constant(row, "status", AppointmentStatus.class));
    }
}
