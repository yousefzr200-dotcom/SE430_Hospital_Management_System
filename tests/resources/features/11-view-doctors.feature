Feature: View Doctors
  As a staff member I want to see all doctors in pages of ten, sorted by name.

  Scenario: All doctors fit on one page
    Given 4 doctors are stored
    When the user opens the doctors screen
    Then page 1 of 1 with 4 doctors is shown

  Scenario: Move to the second page
    Given 23 doctors are stored
    When the user moves to page 2
    Then page 2 of 3 with 10 doctors is shown

  Scenario: The page does not exist
    Given 15 doctors are stored
    When page 3 is requested
    Then the system answers with the message "Page number must be between 1 and 2"
