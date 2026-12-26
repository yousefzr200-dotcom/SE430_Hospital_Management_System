package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Department;
import com.se430.hms.model.Doctor;
import com.se430.hms.support.RequirementTest;
import com.se430.hms.util.Money;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Requirement 12: Search Doctors")
class Req12SearchDoctorsTest extends RequirementTest {

    Req12SearchDoctorsTest() {
        super(12);
    }

    @BeforeEach
    void saveDoctors() {
        Department cardiology = context.departments().add("Cardiology", "").value();
        Department neurology = context.departments().add("Neurology", "").value();
        save("Omar Nasser", "omar@hospital.test", cardiology, "Heart Surgery");
        save("Lina Khoury", "lina@hospital.test", cardiology, "Heart Failure");
        save("Tariq Saleh", "tariq@hospital.test", neurology, "Epilepsy");
    }

    private void save(String name, String email, Department department, String specialization) {
        context.doctors().add(
                new Doctor(0, name, email, "0781234567", department, specialization, Money.of("50")));
    }

    private String search(String keyword) {
        List<Doctor> matches = context.doctors().search(keyword);
        return matches.isEmpty()
                ? "No doctors found"
                : matches.stream().map(Doctor::fullName).collect(Collectors.joining(", "));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-12-01 | Valid: name                             | Tariq      | Tariq Saleh
        EP-12-02 | Valid: specialization                   | Surgery    | Omar Nasser
        EP-12-03 | Valid: department, several match        | Cardiology | Lina Khoury, Omar Nasser
        EP-12-04 | Valid: different letter case            | NEURO      | Tariq Saleh
        EP-12-05 | Valid: nothing matches                  | Dentist    | No doctors found
        EP-12-06 | Invalid: keyword is empty               | ''         | Search keyword is required
        """)
    void equivalencePartitions(String id, String condition, String keyword, String expected) {
        partition(id, condition, input("keyword", keyword), expected, () -> search(keyword));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-12-01 | Keyword length 1 (just below minimum 2)   | 1  | Search keyword must be between 2 and 50 characters
        BVA-12-02 | Keyword length 2 (minimum)                | 2  | No doctors found
        BVA-12-03 | Keyword length 50 (maximum)               | 50 | No doctors found
        BVA-12-04 | Keyword length 51 (just above maximum 50) | 51 | Search keyword must be between 2 and 50 characters
        """)
    void boundaryValues(String id, String condition, int length, String expected) {
        String keyword = letters(length);
        boundary(id, condition, input("keyword", keyword), expected, () -> search(keyword));
    }

    @Test
    void statements() {
        statement("ST-12-01", "search(): matching rows are returned", input("keyword", "Heart"),
                "Lina Khoury, Omar Nasser", () -> search("Heart"));
        assertEquals(2, context.doctors().search("Heart").size());
        statement("ST-12-02", "text(): throw for short keyword", input("keyword", "H"),
                "Search keyword must be between 2 and 50 characters", () -> search("H"));
        statement("ST-12-03", "requiredText(): throw for missing keyword", input("keyword", null),
                "Search keyword is required", () -> search(null));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BR-12-01 | keyword == null: TRUE                 |      | Search keyword is required
        BR-12-02 | keyword == null: FALSE, isBlank: TRUE | '  ' | Search keyword is required
        BR-12-03 | length < 2: TRUE                      | L    | Search keyword must be between 2 and 50 characters
        BR-12-04 | length < 2: FALSE, length > 50: FALSE | Li   | Lina Khoury
        """)
    void branches(String id, String condition, String keyword, String expected) {
        branch(id, condition, input("keyword", keyword), expected, () -> search(keyword));
    }

    @Test
    void branchForLongKeyword() {
        String keyword = letters(80);
        branch("BR-12-05", "length < 2: FALSE, length > 50: TRUE", input("keyword", keyword),
                "Search keyword must be between 2 and 50 characters", () -> search(keyword));
    }
}
