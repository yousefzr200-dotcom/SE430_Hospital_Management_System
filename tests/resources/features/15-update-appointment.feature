Feature: Update Appointment
  As a staff member I want to change the doctor, time or reason of a scheduled appointment.

  Background:
    Given "Sara Haddad" has a scheduled appointment tomorrow at 10:00

  Scenario: Move the appointment to a free slot
    When the user moves the appointment to the day after tomorrow at 11:00
    Then the new time is stored
    And the user receives the message "Appointment updated successfully"

  Scenario: The doctor is busy at the new time
    Given the doctor has another appointment at the new time
    When the user moves the appointment to that time
    Then the form shows the message "Doctor already has an appointment at this time"

  Scenario: The appointment is already completed
    Given the appointment is completed
    When the user tries to change it
    Then the form shows the message "Only scheduled appointments can be updated"
