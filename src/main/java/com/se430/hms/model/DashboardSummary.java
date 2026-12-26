package com.se430.hms.model;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummary(long patients, long doctors, long appointmentsToday,
                               BigDecimal outstandingBalance, List<Appointment> upcomingAppointments) {
}
