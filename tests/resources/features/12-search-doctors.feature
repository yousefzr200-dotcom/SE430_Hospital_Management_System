Feature: Search Doctors
  As a staff member I want to find a doctor by name, specialization or department.

  Background:
    Given "Omar Nasser" (Heart Surgery) and "Lina Khoury" (Heart Failure) work in "Cardiology"
    And "Tariq Saleh" (Epilepsy) works in "Neurology"

  Scenario: Search by department
    When the user searches for "Cardiology"
    Then "Lina Khoury" and "Omar Nasser" are shown

  Scenario: Search by specialization
    When the user searches for "Surgery"
    Then only "Omar Nasser" is shown

  Scenario: Nothing matches
    When the user searches for "Dentist"
    Then the table is empty and shows the message "No doctors found"

  Scenario: The keyword is empty
    When the user searches without a keyword
    Then the user receives the message "Search keyword is required"
