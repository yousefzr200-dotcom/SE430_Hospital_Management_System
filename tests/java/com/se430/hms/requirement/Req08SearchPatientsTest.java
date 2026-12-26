package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;

import com.se430.hms.model.Patient;
import com.se430.hms.support.RequirementTest;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Requirement 8: Search Patients")
class Req08SearchPatientsTest extends RequirementTest {

    Req08SearchPatientsTest() {
        super(8);
    }

    @BeforeEach
    void savePatients() {
        context.patients().add(newPatient("Sara Haddad", "1234567890"));
        context.patients().add(newPatient("Omar Zaid", "5555555555"));
        context.patients().add(newPatient("Sami Haddad", "9876543210"));
    }

    private String search(String keyword) {
        List<Patient> matches = context.patients().search(keyword);
        return matches.isEmpty()
                ? "No patients found"
                : matches.stream().map(Patient::fullName).collect(Collectors.joining(", "));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-08-01 | Valid: complete name                  | Omar Zaid  | Omar Zaid
        EP-08-02 | Valid: part of a name, several match  | Haddad     | Sami Haddad, Sara Haddad
        EP-08-03 | Valid: different letter case          | hADDad     | Sami Haddad, Sara Haddad
        EP-08-04 | Valid: national ID                    | 5555555555 | Omar Zaid
        EP-08-05 | Valid: phone number shared by all     | 0791234567 | Omar Zaid, Sami Haddad, Sara Haddad
        EP-08-06 | Valid: nothing matches                | Khalil     | No patients found
        EP-08-07 | Invalid: keyword is empty             | ''         | Search keyword is required
        EP-08-08 | Invalid: keyword contains only spaces | '    '     | Search keyword is required
        """)
    void equivalencePartitions(String id, String condition, String keyword, String expected) {
        partition(id, condition, input("keyword", keyword), expected, () -> search(keyword));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-08-01 | Keyword length 1 (just below minimum 2)   | 1  | Search keyword must be between 2 and 50 characters
        BVA-08-02 | Keyword length 2 (minimum)                | 2  | No patients found
        BVA-08-03 | Keyword length 50 (maximum)               | 50 | No patients found
        BVA-08-04 | Keyword length 51 (just above maximum 50) | 51 | Search keyword must be between 2 and 50 characters
        """)
    void boundaryValues(String id, String condition, int length, String expected) {
        String keyword = letters(length);
        boundary(id, condition, input("keyword", keyword), expected, () -> search(keyword));
    }

    @Test
    void statements() {
        statement("ST-08-01", "search(): matching rows are returned", input("keyword", "Sara"),
                "Sara Haddad", () -> search("Sara"));
        assertIterableEquals(List.of("1234567890"),
                context.patients().search("Sara").stream().map(Patient::nationalId).toList());

        statement("ST-08-02", "text(): throw for short keyword", input("keyword", "S"),
                "Search keyword must be between 2 and 50 characters", () -> search("S"));
        statement("ST-08-03", "requiredText(): throw for missing keyword", input("keyword", null),
                "Search keyword is required", () -> search(null));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BR-08-01 | keyword == null: TRUE                      |      | Search keyword is required
        BR-08-02 | keyword == null: FALSE, isBlank: TRUE      | ' '  | Search keyword is required
        BR-08-03 | length < 2: TRUE                           | O    | Search keyword must be between 2 and 50 characters
        BR-08-04 | length < 2: FALSE, length > 50: FALSE      | Om   | Omar Zaid
        BR-08-05 | wildcard characters are treated as text    | %%   | No patients found
        """)
    void branches(String id, String condition, String keyword, String expected) {
        branch(id, condition, input("keyword", keyword), expected, () -> search(keyword));
    }

    @Test
    void branchForLongKeyword() {
        String keyword = letters(70);
        branch("BR-08-06", "length < 2: FALSE, length > 50: TRUE", input("keyword", keyword),
                "Search keyword must be between 2 and 50 characters", () -> search(keyword));
    }
}
