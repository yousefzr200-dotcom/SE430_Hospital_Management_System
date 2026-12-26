Feature: Update Patient
  As a staff member I want to correct patient information so that it stays up to date.

  Background:
    Given a patient "Sara Haddad" with national ID "1234567890" exists

  Scenario: Update a patient with valid information
    When the user changes the address to "Aqaba" and saves the form
    Then the new address is stored
    And the user receives the message "Patient updated successfully"

  Scenario: The new national ID belongs to another patient
    Given another patient with national ID "5555555555" exists
    When the user changes the national ID of "Sara Haddad" to "5555555555"
    Then the stored patient does not change
    And the form shows the message "National ID is already registered"

  Scenario: The patient does not exist
    When an update is requested for patient ID 999
    Then the system answers with the message "Patient not found"
