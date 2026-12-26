Feature: Search Patients
  As a staff member I want to find a patient by name, national ID or phone number.

  Background:
    Given the patients "Sara Haddad", "Omar Zaid" and "Sami Haddad" are stored

  Scenario: Search by part of a name
    When the user searches for "Haddad"
    Then "Sami Haddad" and "Sara Haddad" are shown

  Scenario: Search by national ID
    Given "Omar Zaid" has national ID "5555555555"
    When the user searches for "5555555555"
    Then only "Omar Zaid" is shown

  Scenario: Nothing matches
    When the user searches for "Khalil"
    Then the table is empty and shows the message "No patients found"

  Scenario: The keyword is too short
    When the user searches for "S"
    Then the user receives the message "Search keyword must be between 2 and 50 characters"
