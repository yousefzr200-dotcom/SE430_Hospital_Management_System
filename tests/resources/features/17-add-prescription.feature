Feature: Add Medical Prescription
  As a staff member I want to record the diagnosis and medication of a visit.

  Background:
    Given "Sara Haddad" has a scheduled appointment

  Scenario: Add a prescription with valid information
    Given the user provides diagnosis "Influenza", medication "Paracetamol", dosage "500 mg twice daily" and duration "7"
    When the user saves the form
    Then the prescription is stored
    And the status of the appointment changes to "Completed"
    And the user receives the message "Prescription added successfully"

  Scenario: The duration is outside the allowed range
    Given the user provides the duration "91"
    When the user saves the form
    Then the appointment stays "Scheduled"
    And the form shows the message "Duration in days must be between 1 and 90"

  Scenario: The appointment is cancelled
    Given the appointment is cancelled
    When a prescription is added to the appointment
    Then the system answers with the message "Cancelled appointments cannot receive a prescription"
