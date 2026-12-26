package com.se430.hms.view;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.Invoice;
import com.se430.hms.util.Money;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Turns values into the text shown on screen. */
public final class Formats {

    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);

    private Formats() {
    }

    public static String dateTime(LocalDateTime value) {
        return DATE_TIME.format(value);
    }

    public static String money(BigDecimal value) {
        return "JOD " + Money.format(value);
    }

    public static String appointment(Appointment appointment) {
        return "#%d  %s, %s".formatted(appointment.id(), appointment.patientName(),
                appointment.start().toLocalDate());
    }

    public static String invoice(Invoice invoice) {
        return "#%d  %s, balance %s".formatted(invoice.id(), invoice.patientName(),
                money(invoice.balance()));
    }
}
