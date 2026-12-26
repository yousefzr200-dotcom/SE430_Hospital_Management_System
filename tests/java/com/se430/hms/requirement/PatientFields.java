package com.se430.hms.requirement;

import com.se430.hms.model.BloodType;
import com.se430.hms.model.Gender;
import com.se430.hms.model.Patient;
import java.time.LocalDate;

/** A valid patient form in which a test replaces a single field with text from its data table. */
final class PatientFields {

    static final Patient VALID = new Patient(0, "Sara Haddad", "1234567890", LocalDate.of(1990, 5, 20),
            Gender.FEMALE, "0791234567", BloodType.A_POSITIVE, "Irbid");

    private PatientFields() {
    }

    static Patient with(long id, String field, String value) {
        return new Patient(id,
                field.equals("name") ? value : VALID.fullName(),
                field.equals("nationalId") ? value : VALID.nationalId(),
                field.equals("birthDate") ? date(value) : VALID.dateOfBirth(),
                field.equals("gender") ? null : VALID.gender(),
                field.equals("phone") ? value : VALID.phone(),
                field.equals("bloodType") ? null : VALID.bloodType(),
                field.equals("address") ? value : VALID.address());
    }

    private static LocalDate date(String value) {
        return value == null ? null : LocalDate.parse(value);
    }
}
