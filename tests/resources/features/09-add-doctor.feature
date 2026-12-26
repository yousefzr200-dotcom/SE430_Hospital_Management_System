Feature: Add Doctor
  As a staff member I want to add a doctor so that patients can book appointments.

  Background:
    Given the department "Cardiology" exists

  Scenario: Add a doctor with valid information
    Given the user provides name "Omar Nasser", email "omar@hospital.test", phone "0781234567", department "Cardiology", specialization "Cardiologist" and fee "50"
    When the user saves the form
    Then the doctor is stored in the database
    And the user receives the message "Doctor added successfully"

  Scenario: The email belongs to another doctor
    Given a doctor with email "omar@hospital.test" exists
    When the user saves another doctor with the same email
    Then the form shows the message "Doctor email is already registered"

  Scenario: The fee is outside the allowed range
    Given the user provides the fee "500.01"
    When the user saves the form
    Then the form shows the message "Consultation fee must be between 5.00 and 500.00"

  Scenario: No department is chosen
    When the user saves the form without a department
    Then the form shows the message "Department is required"
