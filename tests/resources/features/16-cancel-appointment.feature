Feature: Cancel Appointment
  As a staff member I want to cancel an appointment at least two hours before it starts.

  Background:
    Given "Sara Haddad" has a scheduled appointment tomorrow at 10:00

  Scenario: Cancel in time
    When the user cancels the appointment and confirms the question
    Then the status changes to "Cancelled"
    And the slot of the doctor is free again
    And the user receives the message "Appointment cancelled successfully"

  Scenario: Cancel too late
    Given the appointment starts in 1 hour and 59 minutes
    When the user cancels the appointment and confirms the question
    Then the status stays "Scheduled"
    And the user receives the message "Appointments must be cancelled at least 2 hours in advance"

  Scenario: The appointment is already cancelled
    Given the appointment is cancelled
    When the user cancels the appointment again
    Then the user receives the message "Only scheduled appointments can be cancelled"
