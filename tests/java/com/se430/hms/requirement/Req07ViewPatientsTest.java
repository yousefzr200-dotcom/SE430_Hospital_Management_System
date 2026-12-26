package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Page;
import com.se430.hms.model.Patient;
import com.se430.hms.support.RequirementTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Patients are listed by name, ten on each page. */
@DisplayName("Requirement 7: View Patients")
class Req07ViewPatientsTest extends RequirementTest {

    Req07ViewPatientsTest() {
        super(7);
    }

    private String view(int page) {
        Page<Patient> result = context.patients().viewPage(page);
        return "Page %d of %d with %d patient(s)".formatted(
                result.number(), result.totalPages(), result.items().size());
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-07-01 | Valid: first page of several                | 25 | 1  | Page 1 of 3 with 10 patient(s)
        EP-07-02 | Valid: last page is partly filled           | 25 | 3  | Page 3 of 3 with 5 patient(s)
        EP-07-03 | Valid: there are no patients                | 0  | 1  | Page 1 of 1 with 0 patient(s)
        EP-07-04 | Invalid: page number is negative            | 25 | -5 | Page number must be between 1 and 3
        EP-07-05 | Invalid: page number is after the last page | 25 | 9  | Page number must be between 1 and 3
        """)
    void equivalencePartitions(String id, String condition, int patients, int page, String expected) {
        savePatients(patients);
        partition(id, condition, input("patients", patients, "page", page), expected, () -> view(page));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-07-01 | Page 0 (just below first page 1)             | 15 | 0 | Page number must be between 1 and 2
        BVA-07-02 | Page 1 (first page)                          | 15 | 1 | Page 1 of 2 with 10 patient(s)
        BVA-07-03 | Page 2 (last page)                           | 15 | 2 | Page 2 of 2 with 5 patient(s)
        BVA-07-04 | Page 3 (just above last page 2)              | 15 | 3 | Page number must be between 1 and 2
        BVA-07-05 | 0 patients (minimum)                         | 0  | 1 | Page 1 of 1 with 0 patient(s)
        BVA-07-06 | 1 patient (just above minimum)               | 1  | 1 | Page 1 of 1 with 1 patient(s)
        BVA-07-07 | 10 patients (maximum for one page)           | 10 | 1 | Page 1 of 1 with 10 patient(s)
        BVA-07-08 | 11 patients (just above one page)            | 11 | 2 | Page 2 of 2 with 1 patient(s)
        """)
    void boundaryValues(String id, String condition, int patients, int page, String expected) {
        savePatients(patients);
        boundary(id, condition, input("patients", patients, "page", page), expected, () -> view(page));
    }

    @Test
    void statements() {
        savePatients(12);
        statement("ST-07-01", "Page.load(): the requested rows are loaded", input("patients", 12, "page", 2),
                "Page 2 of 2 with 2 patient(s)", () -> view(2));

        Page<Patient> page = context.patients().viewPage(2);
        assertAll("second page",
                () -> assertEquals("Patient K", page.items().get(0).fullName()),
                () -> assertEquals("Patient L", page.items().get(1).fullName()),
                () -> assertEquals(12, page.totalItems()));

        statement("ST-07-02", "Page.load(): throw for page out of range", input("patients", 12, "page", 7),
                "Page number must be between 1 and 2", () -> view(7));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BR-07-01 | number < 1: TRUE                             | -1 | Page number must be between 1 and 2
        BR-07-02 | number < 1: FALSE, number > totalPages: TRUE | 4  | Page number must be between 1 and 2
        BR-07-03 | both conditions: FALSE                       | 1  | Page 1 of 2 with 10 patient(s)
        """)
    void branches(String id, String condition, int page, String expected) {
        savePatients(12);
        branch(id, condition, input("patients", 12, "page", page), expected, () -> view(page));
    }
}
