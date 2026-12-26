package com.se430.hms.service;

import com.se430.hms.model.Page;
import com.se430.hms.model.Patient;
import com.se430.hms.repository.PatientRepository;
import com.se430.hms.util.BusinessRuleException;
import com.se430.hms.util.Validator;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class PatientService {

    public static final int ADDRESS_MAX = 100;

    private final PatientRepository patients;
    private final Clock clock;

    public PatientService(PatientRepository patients, Clock clock) {
        this.patients = patients;
        this.clock = clock;
    }

    public OperationResult<Patient> add(Patient patient) {
        Patient validPatient = validate(patient);
        return new OperationResult<>(patients.insert(validPatient), "Patient added successfully");
    }

    public OperationResult<Patient> update(Patient patient) {
        requirePatient(patient.id());
        Patient validPatient = validate(patient);
        patients.update(validPatient);
        return new OperationResult<>(validPatient, "Patient updated successfully");
    }

    /** Patients with appointments are kept, because medical and billing records depend on them. */
    public OperationResult<Patient> delete(long id) {
        Patient patient = requirePatient(id);
        if (patients.countAppointments(id) > 0) {
            throw new BusinessRuleException("Patient has appointments and cannot be deleted");
        }
        patients.delete(id);
        return new OperationResult<>(patient, "Patient deleted successfully");
    }

    public Page<Patient> viewPage(int number) {
        return Page.load(number, patients.count(), patients::findPage);
    }

    public List<Patient> search(String keyword) {
        return patients.search(Validator.keyword(keyword));
    }

    public List<Patient> findAll() {
        return patients.findAll();
    }

    private Patient requirePatient(long id) {
        return patients.findById(id).orElseThrow(() -> new BusinessRuleException("Patient not found"));
    }

    private Patient validate(Patient patient) {
        Patient valid = new Patient(
                patient.id(),
                Validator.personName(patient.fullName()),
                Validator.nationalId(patient.nationalId()),
                Validator.dateOfBirth(patient.dateOfBirth(), LocalDate.now(clock)),
                Validator.required("Gender", patient.gender()),
                Validator.phone(patient.phone()),
                Validator.required("Blood type", patient.bloodType()),
                Validator.optionalText("Address", patient.address(), ADDRESS_MAX));
        if (patients.nationalIdExists(valid.nationalId(), valid.id())) {
            throw new BusinessRuleException("National ID is already registered");
        }
        return valid;
    }
}
