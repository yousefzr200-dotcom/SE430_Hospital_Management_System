Feature: Manage Departments
  As a staff member I want to add, update, view and delete departments.

  Background:
    Given the departments "Cardiology" and "Neurology" exist

  Scenario: Add a department
    When the user adds the department "Radiology"
    Then the department appears in the table
    And the user receives the message "Department added successfully"

  Scenario: The department name is already used
    When the user adds the department "CARDIOLOGY"
    Then the form shows the message "Department name already exists"

  Scenario: Rename a department
    When the user renames "Neurology" to "Neuroscience"
    Then the user receives the message "Department updated successfully"

  Scenario: Delete a department without doctors
    Given no doctor works in "Neurology"
    When the user deletes "Neurology" and confirms the question
    Then the user receives the message "Department deleted successfully"

  Scenario: Delete a department with doctors
    Given a doctor works in "Cardiology"
    When the user deletes "Cardiology" and confirms the question
    Then the department is not removed
    And the user receives the message "Department has doctors and cannot be deleted"
