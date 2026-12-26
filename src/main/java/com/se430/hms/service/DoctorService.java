package com.se430.hms.service;

import com.se430.hms.model.Department;
import com.se430.hms.model.Doctor;
import com.se430.hms.model.Page;
import com.se430.hms.repository.DepartmentRepository;
import com.se430.hms.repository.DoctorRepository;
import com.se430.hms.util.BusinessRuleException;
import com.se430.hms.util.Money;
import com.se430.hms.util.Validator;
import java.math.BigDecimal;
import java.util.List;

public class DoctorService {

    public static final BigDecimal FEE_MIN = Money.of("5");
    public static final BigDecimal FEE_MAX = Money.of("500");
    public static final int SPECIALIZATION_MIN = 3;
    public static final int SPECIALIZATION_MAX = 50;

    private final DoctorRepository doctors;
    private final DepartmentRepository departments;

    public DoctorService(DoctorRepository doctors, DepartmentRepository departments) {
        this.doctors = doctors;
        this.departments = departments;
    }

    public OperationResult<Doctor> add(Doctor doctor) {
        Doctor validDoctor = validate(doctor);
        return new OperationResult<>(doctors.insert(validDoctor), "Doctor added successfully");
    }

    public OperationResult<Doctor> update(Doctor doctor) {
        if (doctors.findById(doctor.id()).isEmpty()) {
            throw new BusinessRuleException("Doctor not found");
        }
        Doctor validDoctor = validate(doctor);
        doctors.update(validDoctor);
        return new OperationResult<>(validDoctor, "Doctor updated successfully");
    }

    public Page<Doctor> viewPage(int number) {
        return Page.load(number, doctors.count(), doctors::findPage);
    }

    /** Matches the doctor's name, specialization or department. */
    public List<Doctor> search(String keyword) {
        return doctors.search(Validator.keyword(keyword));
    }

    public List<Doctor> findAll() {
        return doctors.findAll();
    }

    private Doctor validate(Doctor doctor) {
        Doctor valid = new Doctor(
                doctor.id(),
                Validator.personName(doctor.fullName()),
                Validator.email(doctor.email()),
                Validator.phone(doctor.phone()),
                requireDepartment(doctor.department()),
                Validator.text("Specialization", doctor.specialization(),
                        SPECIALIZATION_MIN, SPECIALIZATION_MAX),
                Validator.amount("Consultation fee", doctor.consultationFee(), FEE_MIN, FEE_MAX));
        if (doctors.emailExists(valid.email(), valid.id())) {
            throw new BusinessRuleException("Doctor email is already registered");
        }
        return valid;
    }

    private Department requireDepartment(Department department) {
        Validator.required("Department", department);
        return departments.findById(department.id())
                .orElseThrow(() -> new BusinessRuleException("Department not found"));
    }
}
