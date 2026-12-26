Feature: Add Patient
  As a staff member I want to add a patient so that visits can be recorded.

  Scenario: Add a patient with valid information
    Given the user provides name "Sara Haddad", national ID "1234567890", date of birth "1990-05-20", gender "Female", phone "0791234567" and blood type "A+"
    When the user saves the form
    Then the patient is stored in the database
    And the user receives the message "Patient added successfully"

  Scenario: The national ID is already used
    Given a patient with national ID "1234567890" exists
    When the user saves another patient with national ID "1234567890"
    Then the patient is not stored
    And the form shows the message "National ID is already registered"

  Scenario: The national ID has a wrong length
    Given the user provides national ID "123456789"
    When the user saves the form
    Then the form shows the message "National ID must be exactly 10 digits"

  Scenario: The date of birth is in the future
    Given the user provides tomorrow as date of birth
    When the user saves the form
    Then the form shows the message "Date of birth cannot be in the future"
