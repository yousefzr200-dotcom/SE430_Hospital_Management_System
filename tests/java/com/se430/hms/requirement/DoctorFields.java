package com.se430.hms.requirement;

import com.se430.hms.model.Department;
import com.se430.hms.model.Doctor;
import java.math.BigDecimal;

/** A valid doctor form in which a test replaces a single field with text from its data table. */
final class DoctorFields {

    private DoctorFields() {
    }

    static Doctor with(long id, Department department, String field, String value) {
        return new Doctor(id,
                field.equals("name") ? value : "Omar Nasser",
                field.equals("email") ? value : "omar@hospital.test",
                field.equals("phone") ? value : "0781234567",
                department(department, field, value),
                field.equals("specialization") ? value : "Cardiologist",
                field.equals("fee") ? fee(value) : new BigDecimal("50"));
    }

    private static Department department(Department department, String field, String value) {
        if (!field.equals("department")) {
            return department;
        }
        return value == null ? null : new Department(Long.parseLong(value), "Unknown", "");
    }

    private static BigDecimal fee(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
