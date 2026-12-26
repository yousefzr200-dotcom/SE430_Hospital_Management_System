Feature: Book Appointment
  As a staff member I want to book an appointment for a patient with a doctor.
  Appointments start every 30 minutes from 08:00 to 15:30, at most 90 days ahead.

  Background:
    Given the patient "Sara Haddad" and the doctor "Omar Nasser" exist

  Scenario: Book a free slot
    When the user books tomorrow at 10:00 with the reason "Regular checkup"
    Then the appointment is stored with status "Scheduled"
    And the user receives the message "Appointment booked successfully"

  Scenario: The doctor is busy
    Given "Omar Nasser" has an appointment tomorrow at 10:00
    When the user books another patient with "Omar Nasser" tomorrow at 10:00
    Then the form shows the message "Doctor already has an appointment at this time"

  Scenario: The patient is busy
    Given "Sara Haddad" has an appointment tomorrow at 10:00
    When the user books "Sara Haddad" with another doctor tomorrow at 10:00
    Then the form shows the message "Patient already has an appointment at this time"

  Scenario: The time is in the past
    When the user books an appointment for a past date
    Then the form shows the message "Appointment must be in the future"

  Scenario: The date is more than 90 days ahead
    When the user books an appointment 91 days ahead
    Then the form shows the message "Appointment cannot be more than 90 days ahead"
