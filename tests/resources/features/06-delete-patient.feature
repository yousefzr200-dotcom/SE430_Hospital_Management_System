Feature: Delete Patient
  As a staff member I want to delete a patient who was added by mistake.

  Scenario: Delete a patient without appointments
    Given a patient without appointments is selected
    When the user clicks "Delete" and confirms the question
    Then the patient is removed from the database
    And the user receives the message "Patient deleted successfully"

  Scenario: The patient has appointments
    Given a patient with one appointment is selected
    When the user clicks "Delete" and confirms the question
    Then the patient is not removed
    And the user receives the message "Patient has appointments and cannot be deleted"

  Scenario: The patient does not exist
    When a deletion is requested for patient ID 999
    Then the system answers with the message "Patient not found"
