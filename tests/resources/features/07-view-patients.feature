Feature: View Patients
  As a staff member I want to see all patients in pages of ten, sorted by name.

  Scenario: View the first page
    Given 25 patients are stored
    When the user opens the patients screen
    Then page 1 of 3 with 10 patients is shown

  Scenario: View the last page
    Given 25 patients are stored
    When the user moves to page 3
    Then page 3 of 3 with 5 patients is shown

  Scenario: There are no patients
    Given no patients are stored
    When the user opens the patients screen
    Then page 1 of 1 is empty

  Scenario: The page does not exist
    Given 25 patients are stored
    When page 9 is requested
    Then the system answers with the message "Page number must be between 1 and 3"
