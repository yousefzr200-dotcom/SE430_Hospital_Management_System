Feature: Update Doctor
  As a staff member I want to change doctor information so that it stays correct.

  Background:
    Given the doctor "Omar Nasser" with email "omar@hospital.test" exists

  Scenario: Update a doctor with valid information
    When the user changes the fee to "75" and saves the form
    Then the new fee is stored
    And the user receives the message "Doctor updated successfully"

  Scenario: The new email belongs to another doctor
    Given another doctor with email "lina@hospital.test" exists
    When the user changes the email of "Omar Nasser" to "lina@hospital.test"
    Then the stored doctor does not change
    And the form shows the message "Doctor email is already registered"

  Scenario: The doctor does not exist
    When an update is requested for doctor ID 999
    Then the system answers with the message "Doctor not found"
