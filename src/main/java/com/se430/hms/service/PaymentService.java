package com.se430.hms.service;

import com.se430.hms.model.Invoice;
import com.se430.hms.model.InvoiceStatus;
import com.se430.hms.model.Payment;
import com.se430.hms.model.PaymentMethod;
import com.se430.hms.repository.InvoiceRepository;
import com.se430.hms.repository.PaymentRepository;
import com.se430.hms.util.BusinessRuleException;
import com.se430.hms.util.Money;
import com.se430.hms.util.Validator;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentService {

    public static final BigDecimal AMOUNT_MIN = Money.of("0.01");

    private final PaymentRepository payments;
    private final InvoiceRepository invoices;
    private final Clock clock;

    public PaymentService(PaymentRepository payments, InvoiceRepository invoices, Clock clock) {
        this.payments = payments;
        this.invoices = invoices;
        this.clock = clock;
    }

    /** Records a full or partial payment and returns the invoice with its new balance. */
    public OperationResult<Invoice> record(long invoiceId, BigDecimal amount, PaymentMethod method) {
        Invoice invoice = requireInvoice(invoiceId);
        if (invoice.status() == InvoiceStatus.PAID) {
            throw new BusinessRuleException("Invoice is already fully paid");
        }
        BigDecimal validAmount = Validator.amount("Payment amount", amount, AMOUNT_MIN, invoice.balance());
        Validator.required("Payment method", method);
        payments.insert(invoiceId, validAmount, method, LocalDateTime.now(clock));

        Invoice updated = requireInvoice(invoiceId);
        if (updated.status() == InvoiceStatus.PAID) {
            return new OperationResult<>(updated, "Payment recorded. Invoice is fully paid");
        }
        return new OperationResult<>(updated,
                "Payment recorded. Remaining balance: " + Money.format(updated.balance()));
    }

    public List<Payment> findByInvoice(long invoiceId) {
        requireInvoice(invoiceId);
        return payments.findByInvoice(invoiceId);
    }

    public List<Payment> findAll() {
        return payments.findAll();
    }

    private Invoice requireInvoice(long id) {
        return invoices.findById(id).orElseThrow(() -> new BusinessRuleException("Invoice not found"));
    }
}
