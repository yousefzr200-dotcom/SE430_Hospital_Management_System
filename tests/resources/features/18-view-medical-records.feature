Feature: View Medical Records
  As a staff member I want to see all visits and prescriptions of a patient, newest first.

  Scenario: The patient has visits
    Given the patient has 2 visits
    When the user chooses the patient on the medical records screen
    Then every visit is shown with its doctor, status, diagnosis and medication
    And the screen shows the message "2 visit(s) found"

  Scenario: The patient has no visits
    Given the patient has no visits
    When the user chooses the patient on the medical records screen
    Then the screen shows the message "No medical records found"

  Scenario: The patient does not exist
    When the medical record of patient ID 999 is requested
    Then the system answers with the message "Patient not found"
