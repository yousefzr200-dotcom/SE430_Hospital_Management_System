package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Department;
import com.se430.hms.support.RequirementTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Every test starts with Cardiology (ID 1) and Neurology (ID 2). */
@DisplayName("Requirement 13: Manage Departments")
class Req13ManageDepartmentsTest extends RequirementTest {

    private long cardiologyId;
    private long neurologyId;

    Req13ManageDepartmentsTest() {
        super(13);
    }

    @BeforeEach
    void saveDepartments() {
        cardiologyId = context.departments().add("Cardiology", "Heart care").value().id();
        neurologyId = context.departments().add("Neurology", "Brain care").value().id();
    }

    private String add(String name, String description) {
        return context.departments().add(name, description).message();
    }

    private String update(long id, String name) {
        return context.departments().update(id, name, "Updated").message();
    }

    private String delete(long id) {
        return context.departments().delete(id).message();
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-13-01 | Valid: add with name and description       | Radiology  | Medical imaging | Department added successfully
        EP-13-02 | Valid: add without description             | Radiology  |                 | Department added successfully
        EP-13-03 | Invalid: name is empty                     | ''         | Medical imaging | Department name is required
        EP-13-04 | Invalid: name exists in other letter case  | CARDIOLOGY | Heart           | Department name already exists
        """)
    void equivalencePartitionsOfAdding(String id, String condition, String name, String description,
                                       String expected) {
        partition(id, condition, input("action", "add", "name", name, "description", description), expected,
                () -> add(name, description));
    }

    @Test
    void equivalencePartitionsOfUpdating() {
        partition("EP-13-05", "Valid: rename a department",
                input("action", "update", "id", neurologyId, "name", "Neuroscience"),
                "Department updated successfully", () -> update(neurologyId, "Neuroscience"));
        partition("EP-13-06", "Invalid: rename to a used name",
                input("action", "update", "id", neurologyId, "name", "Cardiology"),
                "Department name already exists", () -> update(neurologyId, "Cardiology"));
        partition("EP-13-07", "Invalid: update an unknown department",
                input("action", "update", "id", UNKNOWN_ID, "name", "Radiology"),
                "Department not found", () -> update(UNKNOWN_ID, "Radiology"));
    }

    @Test
    void equivalencePartitionsOfDeleting() {
        context.doctors().add(newDoctor("Omar Nasser", "omar@hospital.test"));
        partition("EP-13-08", "Valid: delete a department without doctors",
                input("action", "delete", "id", neurologyId), "Department deleted successfully",
                () -> delete(neurologyId));
        partition("EP-13-09", "Invalid: delete a department with doctors",
                input("action", "delete", "id", cardiologyId),
                "Department has doctors and cannot be deleted", () -> delete(cardiologyId));
        partition("EP-13-10", "Invalid: delete an unknown department",
                input("action", "delete", "id", UNKNOWN_ID), "Department not found",
                () -> delete(UNKNOWN_ID));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-13-01 | Name length 1 (just below minimum 2)            | 1  | 10  | Department name must be between 2 and 50 characters
        BVA-13-02 | Name length 2 (minimum)                         | 2  | 10  | Department added successfully
        BVA-13-03 | Name length 50 (maximum)                        | 50 | 10  | Department added successfully
        BVA-13-04 | Name length 51 (just above maximum 50)          | 51 | 10  | Department name must be between 2 and 50 characters
        BVA-13-05 | Description length 200 (maximum)                | 10 | 200 | Department added successfully
        BVA-13-06 | Description length 201 (just above maximum 200) | 10 | 201 | Description must be at most 200 characters
        """)
    void boundaryLengths(String id, String condition, int nameLength, int descriptionLength,
                         String expected) {
        String name = letters(nameLength);
        String description = letters(descriptionLength);
        boundary(id, condition, input("name", name, "description", description), expected,
                () -> add(name, description));
    }

    @Test
    void boundaryOfDoctorCount() {
        context.doctors().add(newDoctor("Omar Nasser", "omar@hospital.test"));
        boundary("BVA-13-07", "0 doctors (maximum that allows deletion)", input("doctors", 0),
                "Department deleted successfully", () -> delete(neurologyId));
        boundary("BVA-13-08", "1 doctor (just above maximum 0)", input("doctors", 1),
                "Department has doctors and cannot be deleted", () -> delete(cardiologyId));
    }

    @Test
    void statementsOfSuccessfulPaths() {
        statement("ST-13-01", "add(): the department is inserted", input("name", "Radiology"),
                "Department added successfully", () -> add("Radiology", ""));
        statement("ST-13-02", "update(): the row is changed", input("id", neurologyId, "name", "Brain Unit"),
                "Department updated successfully", () -> update(neurologyId, "Brain Unit"));
        statement("ST-13-03", "delete(): the row is removed", input("id", cardiologyId),
                "Department deleted successfully", () -> delete(cardiologyId));

        assertEquals("Brain Unit, Radiology", String.join(", ",
                context.departments().findAll().stream().map(Department::name).toList()));
    }

    @Test
    void statementsOfFailurePaths() {
        statement("ST-13-04", "requireDepartment(): throw for unknown department", input("id", UNKNOWN_ID),
                "Department not found", () -> delete(UNKNOWN_ID));
        statement("ST-13-05", "validate(): throw for used name", input("name", "Neurology"),
                "Department name already exists", () -> add("Neurology", ""));
        context.doctors().add(newDoctor("Omar Nasser", "omar@hospital.test"));
        statement("ST-13-06", "delete(): throw for department with doctors", input("id", cardiologyId),
                "Department has doctors and cannot be deleted", () -> delete(cardiologyId));
        assertEquals(2, context.departments().findAll().size());
    }

    @Test
    void branches() {
        context.doctors().add(newDoctor("Omar Nasser", "omar@hospital.test"));
        branch("BR-13-01", "findById() is empty: TRUE", input("action", "update", "id", UNKNOWN_ID),
                "Department not found", () -> update(UNKNOWN_ID, "Radiology"));
        branch("BR-13-02", "nameExists(): TRUE", input("action", "add", "name", "cardiology"),
                "Department name already exists", () -> add("cardiology", ""));
        branch("BR-13-03", "findById() is empty: FALSE, nameExists(): FALSE (own name is ignored)",
                input("action", "update", "id", cardiologyId, "name", "Cardiology"),
                "Department updated successfully", () -> update(cardiologyId, "Cardiology"));
        branch("BR-13-04", "countDoctors() > 0: TRUE", input("action", "delete", "id", cardiologyId),
                "Department has doctors and cannot be deleted", () -> delete(cardiologyId));
        branch("BR-13-05", "countDoctors() > 0: FALSE", input("action", "delete", "id", neurologyId),
                "Department deleted successfully", () -> delete(neurologyId));
    }
}
