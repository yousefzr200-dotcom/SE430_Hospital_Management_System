package com.se430.hms.service;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.AppointmentStatus;
import com.se430.hms.model.Doctor;
import com.se430.hms.model.Invoice;
import com.se430.hms.repository.AppointmentRepository;
import com.se430.hms.repository.DoctorRepository;
import com.se430.hms.repository.InvoiceRepository;
import com.se430.hms.util.BusinessRuleException;
import com.se430.hms.util.Money;
import com.se430.hms.util.Validator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class InvoiceService {

    public static final BigDecimal CHARGES_MAX = Money.of("10000");
    public static final int DISCOUNT_MIN = 0;
    public static final int DISCOUNT_MAX = 50;

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final InvoiceRepository invoices;
    private final AppointmentRepository appointments;
    private final DoctorRepository doctors;
    private final Clock clock;

    public InvoiceService(InvoiceRepository invoices, AppointmentRepository appointments,
                          DoctorRepository doctors, Clock clock) {
        this.invoices = invoices;
        this.appointments = appointments;
        this.doctors = doctors;
        this.clock = clock;
    }

    public OperationResult<Invoice> generate(long appointmentId, BigDecimal additionalCharges,
                                             int discountPercent) {
        Appointment appointment = appointments.findById(appointmentId)
                .orElseThrow(() -> new BusinessRuleException("Appointment not found"));
        if (appointment.status() != AppointmentStatus.COMPLETED) {
            throw new BusinessRuleException("Only completed appointments can be invoiced");
        }
        if (invoices.existsForAppointment(appointmentId)) {
            throw new BusinessRuleException("Appointment already has an invoice");
        }
        BigDecimal charges = Validator.amount("Additional charges", additionalCharges,
                Money.ZERO, CHARGES_MAX);
        int discount = Validator.range("Discount percent", discountPercent, DISCOUNT_MIN, DISCOUNT_MAX);

        Doctor doctor = doctors.findById(appointment.doctorId()).orElseThrow();
        BigDecimal total = calculateTotal(doctor.consultationFee(), charges, discount);
        long id = invoices.insert(appointmentId, doctor.consultationFee(), charges, discount, total,
                LocalDate.now(clock));
        return new OperationResult<>(invoices.findById(id).orElseThrow(),
                "Invoice generated. Total: " + Money.format(total));
    }

    public List<Invoice> findAll() {
        return invoices.findAll();
    }

    static BigDecimal calculateTotal(BigDecimal fee, BigDecimal charges, int discountPercent) {
        return fee.add(charges)
                .multiply(BigDecimal.valueOf(100L - discountPercent))
                .divide(HUNDRED, Money.SCALE, RoundingMode.HALF_UP);
    }
}
