package com.se430.hms.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Invoice(long id, long appointmentId, String patientName, BigDecimal consultationFee,
                      BigDecimal additionalCharges, int discountPercent, BigDecimal total,
                      BigDecimal paid, LocalDate issuedOn) {

    public BigDecimal balance() {
        return total.subtract(paid);
    }

    /** Status is derived from the payments, so it can never disagree with them. */
    public InvoiceStatus status() {
        if (balance().signum() == 0) {
            return InvoiceStatus.PAID;
        }
        return paid.signum() == 0 ? InvoiceStatus.UNPAID : InvoiceStatus.PARTIALLY_PAID;
    }
}
