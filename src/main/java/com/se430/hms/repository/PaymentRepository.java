package com.se430.hms.repository;

import com.se430.hms.database.Database;
import com.se430.hms.database.SqlTypes;
import com.se430.hms.model.Payment;
import com.se430.hms.model.PaymentMethod;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentRepository {

    private static final String SELECT = """
            SELECT y.*, p.full_name AS patient_name
            FROM payments y
            JOIN invoices i ON i.id = y.invoice_id
            JOIN appointments a ON a.id = i.appointment_id
            JOIN patients p ON p.id = a.patient_id
            """;

    private final Database database;

    public PaymentRepository(Database database) {
        this.database = database;
    }

    public long insert(long invoiceId, BigDecimal amount, PaymentMethod method, LocalDateTime paidAt) {
        return database.insert(
                "INSERT INTO payments (invoice_id, amount_cents, method, paid_at) VALUES (?, ?, ?, ?)",
                invoiceId, amount, method, paidAt);
    }

    public List<Payment> findAll() {
        return database.query(SELECT + " ORDER BY y.paid_at DESC, y.id DESC", PaymentRepository::map);
    }

    public List<Payment> findByInvoice(long invoiceId) {
        return database.query(SELECT + " WHERE y.invoice_id = ? ORDER BY y.id",
                PaymentRepository::map, invoiceId);
    }

    private static Payment map(ResultSet row) throws SQLException {
        return new Payment(
                row.getLong("id"),
                row.getLong("invoice_id"),
                row.getString("patient_name"),
                SqlTypes.money(row, "amount_cents"),
                SqlTypes.constant(row, "method", PaymentMethod.class),
                SqlTypes.dateTime(row, "paid_at"));
    }
}
