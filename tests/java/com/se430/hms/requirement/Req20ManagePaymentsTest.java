package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.InvoiceStatus;
import com.se430.hms.model.Payment;
import com.se430.hms.model.PaymentMethod;
import com.se430.hms.support.RequirementTest;
import com.se430.hms.util.Money;
import com.se430.hms.util.NumberParser;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Every test starts with one unpaid invoice of 50.00. */
@DisplayName("Requirement 20: Manage Payments")
class Req20ManagePaymentsTest extends RequirementTest {

    private static final String FULLY_PAID = "Payment recorded. Invoice is fully paid";
    private static final String ALREADY_PAID = "Invoice is already fully paid";

    private long invoiceId;

    Req20ManagePaymentsTest() {
        super(20);
    }

    @BeforeEach
    void generateInvoice() {
        invoiceId = savedInvoice().id();
    }

    private String pay(long invoice, String amount, PaymentMethod method) {
        return context.payments()
                .record(invoice, NumberParser.decimal("Payment amount", amount), method).message();
    }

    private String pay(String amount) {
        return pay(invoiceId, amount, PaymentMethod.CASH);
    }

    private InvoiceStatus storedStatus() {
        return context.invoices().findAll().getFirst().status();
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-20-01 | Valid: full payment by card            | 50     | CARD      | Payment recorded. Invoice is fully paid
        EP-20-02 | Valid: partial payment in cash         | 20     | CASH      | Payment recorded. Remaining balance: 30.00
        EP-20-03 | Valid: partial payment by insurance    | 35.25  | INSURANCE | Payment recorded. Remaining balance: 14.75
        EP-20-04 | Invalid: amount is empty               | ''     | CASH      | Payment amount is required
        EP-20-05 | Invalid: amount is not a number        | abc    | CASH      | Payment amount must be a number
        EP-20-06 | Invalid: amount is negative            | -5     | CASH      | Payment amount must be between 0.01 and 50.00
        EP-20-07 | Invalid: amount is above the balance   | 80     | CASH      | Payment amount must be between 0.01 and 50.00
        EP-20-08 | Invalid: amount has 3 decimal places   | 10.005 | CASH      | Payment amount must have at most 2 decimal places
        EP-20-09 | Invalid: payment method is missing     | 50     |           | Payment method is required
        """)
    void equivalencePartitions(String id, String condition, String amount, PaymentMethod method,
                               String expected) {
        partition(id, condition, input("amount", amount, "method", method), expected,
                () -> pay(invoiceId, amount, method));
    }

    @Test
    void equivalencePartitionsOfInvoice() {
        partition("EP-20-10", "Invalid: invoice does not exist", input("invoice", UNKNOWN_ID),
                "Invoice not found", () -> pay(UNKNOWN_ID, "10", PaymentMethod.CASH));
        pay("50");
        partition("EP-20-11", "Invalid: invoice is already paid", input("status", "Paid"), ALREADY_PAID,
                () -> pay("10"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-20-01 | Amount 0.00 (just below minimum 0.01)    | 0.00  | Payment amount must be between 0.01 and 50.00
        BVA-20-02 | Amount 0.01 (minimum)                    | 0.01  | Payment recorded. Remaining balance: 49.99
        BVA-20-03 | Amount 49.99 (just below the balance)    | 49.99 | Payment recorded. Remaining balance: 0.01
        BVA-20-04 | Amount 50.00 (maximum: whole balance)    | 50.00 | Payment recorded. Invoice is fully paid
        BVA-20-05 | Amount 50.01 (just above the balance)    | 50.01 | Payment amount must be between 0.01 and 50.00
        """)
    void boundaryValues(String id, String condition, String amount, String expected) {
        boundary(id, condition, input("amount", amount), expected, () -> pay(amount));
    }

    @Test
    void statementsOfSuccessfulPaths() {
        statement("ST-20-01", "record(): partial payment is inserted", input("amount", "15"),
                "Payment recorded. Remaining balance: 35.00", () -> pay("15"));
        assertEquals(InvoiceStatus.PARTIALLY_PAID, storedStatus());

        statement("ST-20-02", "record(): remaining balance is paid", input("amount", "35"), FULLY_PAID,
                () -> pay("35"));
        List<Payment> payments = context.payments().findByInvoice(invoiceId);
        assertAll("payment history",
                () -> assertEquals(InvoiceStatus.PAID, storedStatus()),
                () -> assertEquals(2, payments.size()),
                () -> assertEquals(Money.of("15"), payments.get(0).amount()),
                () -> assertEquals(NOW, payments.get(0).paidAt()),
                () -> assertEquals(2, context.payments().findAll().size()));
    }

    @Test
    void statementsOfFailurePaths() {
        statement("ST-20-03", "requireInvoice(): throw for unknown invoice", input("invoice", UNKNOWN_ID),
                "Invoice not found", () -> pay(UNKNOWN_ID, "10", PaymentMethod.CARD));
        pay("50");
        statement("ST-20-04", "record(): throw for paid invoice", input("status", "Paid"), ALREADY_PAID,
                () -> pay("1"));
        statement("ST-20-05", "findByInvoice(): throw for unknown invoice", input("invoice", UNKNOWN_ID),
                "Invoice not found",
                () -> "Payments: " + context.payments().findByInvoice(UNKNOWN_ID).size());
    }

    @Test
    void branches() {
        branch("BR-20-01", "findById() is empty: TRUE", input("invoice", UNKNOWN_ID), "Invoice not found",
                () -> pay(UNKNOWN_ID, "10", PaymentMethod.CASH));
        branch("BR-20-02", "invoice is PAID before: FALSE, PAID after: FALSE", input("amount", "20"),
                "Payment recorded. Remaining balance: 30.00", () -> pay("20"));
        branch("BR-20-03", "invoice is PAID before: FALSE, PAID after: TRUE", input("amount", "30"),
                FULLY_PAID, () -> pay("30"));
        branch("BR-20-04", "invoice is PAID before: TRUE", input("amount", "1"), ALREADY_PAID,
                () -> pay("1"));
    }
}
