package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Doctor;
import com.se430.hms.model.Page;
import com.se430.hms.support.RequirementTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Doctors are listed by name, ten on each page. */
@DisplayName("Requirement 11: View Doctors")
class Req11ViewDoctorsTest extends RequirementTest {

    Req11ViewDoctorsTest() {
        super(11);
    }

    private void saveDoctors(int count) {
        for (int i = 0; i < count; i++) {
            char letter = (char) ('A' + i);
            context.doctors().add(newDoctor("Doctor " + letter, "doctor." + letter + "@hospital.test"));
        }
    }

    private String view(int page) {
        Page<Doctor> result = context.doctors().viewPage(page);
        return "Page %d of %d with %d doctor(s)".formatted(
                result.number(), result.totalPages(), result.items().size());
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-11-01 | Valid: only page                            | 4  | 1   | Page 1 of 1 with 4 doctor(s)
        EP-11-02 | Valid: middle page is full                  | 23 | 2   | Page 2 of 3 with 10 doctor(s)
        EP-11-03 | Valid: there are no doctors                 | 0  | 1   | Page 1 of 1 with 0 doctor(s)
        EP-11-04 | Invalid: page number is negative            | 4  | -1  | Page number must be between 1 and 1
        EP-11-05 | Invalid: page number is after the last page | 4  | 100 | Page number must be between 1 and 1
        """)
    void equivalencePartitions(String id, String condition, int doctors, int page, String expected) {
        saveDoctors(doctors);
        partition(id, condition, input("doctors", doctors, "page", page), expected, () -> view(page));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-11-01 | Page 0 (just below first page 1)   | 15 | 0 | Page number must be between 1 and 2
        BVA-11-02 | Page 1 (first page)                | 15 | 1 | Page 1 of 2 with 10 doctor(s)
        BVA-11-03 | Page 2 (last page)                 | 15 | 2 | Page 2 of 2 with 5 doctor(s)
        BVA-11-04 | Page 3 (just above last page 2)    | 15 | 3 | Page number must be between 1 and 2
        BVA-11-05 | 10 doctors (maximum for one page)  | 10 | 1 | Page 1 of 1 with 10 doctor(s)
        BVA-11-06 | 11 doctors (just above one page)   | 11 | 2 | Page 2 of 2 with 1 doctor(s)
        """)
    void boundaryValues(String id, String condition, int doctors, int page, String expected) {
        saveDoctors(doctors);
        boundary(id, condition, input("doctors", doctors, "page", page), expected, () -> view(page));
    }

    @Test
    void statements() {
        saveDoctors(11);
        statement("ST-11-01", "viewPage(): the requested rows are loaded", input("doctors", 11, "page", 2),
                "Page 2 of 2 with 1 doctor(s)", () -> view(2));
        assertEquals("Doctor K", context.doctors().viewPage(2).items().getFirst().fullName());

        statement("ST-11-02", "Page.load(): throw for page out of range", input("doctors", 11, "page", 3),
                "Page number must be between 1 and 2", () -> view(3));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BR-11-01 | number < 1: TRUE                             | -3 | Page number must be between 1 and 2
        BR-11-02 | number < 1: FALSE, number > totalPages: TRUE | 5  | Page number must be between 1 and 2
        BR-11-03 | both conditions: FALSE                       | 2  | Page 2 of 2 with 1 doctor(s)
        """)
    void branches(String id, String condition, int page, String expected) {
        saveDoctors(11);
        branch(id, condition, input("doctors", 11, "page", page), expected, () -> view(page));
    }
}
