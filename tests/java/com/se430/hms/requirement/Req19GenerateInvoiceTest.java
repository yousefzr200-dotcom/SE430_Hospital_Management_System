package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Invoice;
import com.se430.hms.model.InvoiceStatus;
import com.se430.hms.support.RequirementTest;
import com.se430.hms.util.Money;
import com.se430.hms.util.NumberParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The doctor's consultation fee is 50.00. Total = (fee + charges) x (100 - discount) / 100. */
@DisplayName("Requirement 19: Generate Invoice")
class Req19GenerateInvoiceTest extends RequirementTest {

    private static final String NOT_COMPLETED = "Only completed appointments can be invoiced";
    private static final String ALREADY_INVOICED = "Appointment already has an invoice";

    Req19GenerateInvoiceTest() {
        super(19);
    }

    private String generate(long appointmentId, String charges, int discount) {
        return context.invoices()
                .generate(appointmentId, NumberParser.decimal("Additional charges", charges), discount)
                .message();
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-19-01 | Valid: consultation fee only          | 0     | 0   | Invoice generated. Total: 50.00
        EP-19-02 | Valid: charges and discount           | 30    | 10  | Invoice generated. Total: 72.00
        EP-19-03 | Valid: total is rounded to cents      | 0.55  | 5   | Invoice generated. Total: 48.02
        EP-19-04 | Invalid: charges are negative         | -10   | 0   | Additional charges must be between 0.00 and 10000.00
        EP-19-05 | Invalid: charges are too high         | 50000 | 0   | Additional charges must be between 0.00 and 10000.00
        EP-19-06 | Invalid: charges are not a number     | ten   | 0   | Additional charges must be a number
        EP-19-07 | Invalid: discount is negative         | 0     | -20 | Discount percent must be between 0 and 50
        EP-19-08 | Invalid: discount is too high         | 0     | 80  | Discount percent must be between 0 and 50
        """)
    void equivalencePartitions(String id, String condition, String charges, int discount, String expected) {
        long appointment = completedAppointment().id();
        partition(id, condition, input("charges", charges, "discount", discount), expected,
                () -> generate(appointment, charges, discount));
    }

    @Test
    void equivalencePartitionsOfAppointment() {
        partition("EP-19-09", "Invalid: appointment does not exist", input("appointment", UNKNOWN_ID),
                "Appointment not found", () -> generate(UNKNOWN_ID, "0", 0));
        long appointment = savedAppointment().id();
        partition("EP-19-10", "Invalid: appointment is not completed", input("status", "Scheduled"),
                NOT_COMPLETED, () -> generate(appointment, "0", 0));
    }

    @Test
    void equivalencePartitionForInvoicedAppointment() {
        long appointment = savedInvoice().appointmentId();
        partition("EP-19-11", "Invalid: appointment already has an invoice",
                input("appointment", appointment), ALREADY_INVOICED, () -> generate(appointment, "0", 0));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-19-01 | Charges -0.01 (just below minimum 0.00)        | -0.01    | 0  | Additional charges must be between 0.00 and 10000.00
        BVA-19-02 | Charges 0.00 (minimum)                         | 0.00     | 0  | Invoice generated. Total: 50.00
        BVA-19-03 | Charges 10000.00 (maximum)                     | 10000.00 | 0  | Invoice generated. Total: 10050.00
        BVA-19-04 | Charges 10000.01 (just above maximum 10000.00) | 10000.01 | 0  | Additional charges must be between 0.00 and 10000.00
        BVA-19-05 | Discount -1 (just below minimum 0)             | 0        | -1 | Discount percent must be between 0 and 50
        BVA-19-06 | Discount 0 (minimum)                           | 0        | 0  | Invoice generated. Total: 50.00
        BVA-19-07 | Discount 50 (maximum)                          | 0        | 50 | Invoice generated. Total: 25.00
        BVA-19-08 | Discount 51 (just above maximum 50)            | 0        | 51 | Discount percent must be between 0 and 50
        """)
    void boundaryValues(String id, String condition, String charges, int discount, String expected) {
        long appointment = completedAppointment().id();
        boundary(id, condition, input("charges", charges, "discount", discount), expected,
                () -> generate(appointment, charges, discount));
    }

    @Test
    void statementsOfSuccessfulPath() {
        long appointment = completedAppointment().id();
        statement("ST-19-01", "generate(): total calculated and invoice inserted",
                input("charges", "25.50", "discount", 20), "Invoice generated. Total: 60.40",
                () -> generate(appointment, "25.50", 20));

        Invoice saved = context.invoices().findAll().getFirst();
        assertAll("saved invoice",
                () -> assertEquals(Money.of("50"), saved.consultationFee()),
                () -> assertEquals(Money.of("25.50"), saved.additionalCharges()),
                () -> assertEquals(Money.of("60.40"), saved.balance()),
                () -> assertEquals(InvoiceStatus.UNPAID, saved.status()));
    }

    @Test
    void statementsOfFailurePaths() {
        statement("ST-19-02", "generate(): throw for unknown appointment", input("appointment", UNKNOWN_ID),
                "Appointment not found", () -> generate(UNKNOWN_ID, "0", 0));
        long appointment = savedAppointment().id();
        statement("ST-19-03", "generate(): throw for scheduled appointment", input("status", "Scheduled"),
                NOT_COMPLETED, () -> generate(appointment, "0", 0));
        context.prescriptions().add(appointment, "Influenza", "Paracetamol", "500 mg", 5, "");
        generate(appointment, "0", 0);
        statement("ST-19-04", "generate(): throw for second invoice", input("appointment", appointment),
                ALREADY_INVOICED, () -> generate(appointment, "0", 0));
        assertEquals(1, context.invoices().findAll().size());
    }

    @Test
    void branches() {
        branch("BR-19-01", "findById() is empty: TRUE", input("appointment", UNKNOWN_ID),
                "Appointment not found", () -> generate(UNKNOWN_ID, "0", 0));
        long appointment = savedAppointment().id();
        branch("BR-19-02", "status != COMPLETED: TRUE", input("status", "Scheduled"), NOT_COMPLETED,
                () -> generate(appointment, "0", 0));
        context.prescriptions().add(appointment, "Influenza", "Paracetamol", "500 mg", 5, "");
        branch("BR-19-03", "status != COMPLETED: FALSE, existsForAppointment(): FALSE",
                input("status", "Completed", "charges", "10"), "Invoice generated. Total: 60.00",
                () -> generate(appointment, "10", 0));
        branch("BR-19-04", "existsForAppointment(): TRUE", input("appointment", appointment),
                ALREADY_INVOICED, () -> generate(appointment, "10", 0));
    }
}
