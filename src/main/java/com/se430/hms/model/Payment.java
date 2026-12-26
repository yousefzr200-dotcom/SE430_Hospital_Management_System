package com.se430.hms.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Payment(long id, long invoiceId, String patientName, BigDecimal amount, PaymentMethod method,
                      LocalDateTime paidAt) {
}
