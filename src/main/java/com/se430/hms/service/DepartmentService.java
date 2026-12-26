package com.se430.hms.service;

import com.se430.hms.model.Department;
import com.se430.hms.repository.DepartmentRepository;
import com.se430.hms.util.BusinessRuleException;
import com.se430.hms.util.Validator;
import java.util.List;

public class DepartmentService {

    public static final int NAME_MIN = 2;
    public static final int NAME_MAX = 50;
    public static final int DESCRIPTION_MAX = 200;

    private final DepartmentRepository departments;

    public DepartmentService(DepartmentRepository departments) {
        this.departments = departments;
    }

    public OperationResult<Department> add(String name, String description) {
        Department valid = validate(0, name, description);
        Department saved = departments.insert(valid.name(), valid.description());
        return new OperationResult<>(saved, "Department added successfully");
    }

    public OperationResult<Department> update(long id, String name, String description) {
        requireDepartment(id);
        Department valid = validate(id, name, description);
        departments.update(valid);
        return new OperationResult<>(valid, "Department updated successfully");
    }

    public OperationResult<Department> delete(long id) {
        Department department = requireDepartment(id);
        if (departments.countDoctors(id) > 0) {
            throw new BusinessRuleException("Department has doctors and cannot be deleted");
        }
        departments.delete(id);
        return new OperationResult<>(department, "Department deleted successfully");
    }

    public List<Department> findAll() {
        return departments.findAll();
    }

    private Department requireDepartment(long id) {
        return departments.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Department not found"));
    }

    private Department validate(long id, String name, String description) {
        String validName = Validator.text("Department name", name, NAME_MIN, NAME_MAX);
        String validDescription = Validator.optionalText("Description", description, DESCRIPTION_MAX);
        if (departments.nameExists(validName, id)) {
            throw new BusinessRuleException("Department name already exists");
        }
        return new Department(id, validName, validDescription);
    }
}
