package com.se430.hms.repository;

import com.se430.hms.database.Database;
import com.se430.hms.database.SqlTypes;
import com.se430.hms.model.Invoice;
import com.se430.hms.util.Money;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class InvoiceRepository {

    private static final String SELECT = """
            SELECT i.*, p.full_name AS patient_name,
                   (SELECT COALESCE(SUM(y.amount_cents), 0) FROM payments y WHERE y.invoice_id = i.id)
                       AS paid_cents
            FROM invoices i
            JOIN appointments a ON a.id = i.appointment_id
            JOIN patients p ON p.id = a.patient_id
            """;

    private final Database database;

    public InvoiceRepository(Database database) {
        this.database = database;
    }

    public long insert(long appointmentId, BigDecimal consultationFee, BigDecimal additionalCharges,
                       int discountPercent, BigDecimal total, LocalDate issuedOn) {
        return database.insert("""
                INSERT INTO invoices
                    (appointment_id, consultation_fee_cents, additional_charges_cents, discount_percent,
                     total_cents, issued_on)
                VALUES (?, ?, ?, ?, ?, ?)""",
                appointmentId, consultationFee, additionalCharges, discountPercent, total, issuedOn);
    }

    public Optional<Invoice> findById(long id) {
        return database.queryOne(SELECT + " WHERE i.id = ?", InvoiceRepository::map, id);
    }

    public List<Invoice> findAll() {
        return database.query(SELECT + " ORDER BY i.id DESC", InvoiceRepository::map);
    }

    public boolean existsForAppointment(long appointmentId) {
        return database.queryNumber("SELECT COUNT(*) FROM invoices WHERE appointment_id = ?",
                appointmentId) > 0;
    }

    public BigDecimal outstandingBalance() {
        return Money.fromCents(database.queryNumber("""
                SELECT (SELECT COALESCE(SUM(total_cents), 0) FROM invoices)
                     - (SELECT COALESCE(SUM(amount_cents), 0) FROM payments)"""));
    }

    private static Invoice map(ResultSet row) throws SQLException {
        return new Invoice(
                row.getLong("id"),
                row.getLong("appointment_id"),
                row.getString("patient_name"),
                SqlTypes.money(row, "consultation_fee_cents"),
                SqlTypes.money(row, "additional_charges_cents"),
                row.getInt("discount_percent"),
                SqlTypes.money(row, "total_cents"),
                SqlTypes.money(row, "paid_cents"),
                SqlTypes.date(row, "issued_on"));
    }
}
