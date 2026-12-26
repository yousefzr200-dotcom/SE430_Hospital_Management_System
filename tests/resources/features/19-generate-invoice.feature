Feature: Generate Invoice
  As a staff member I want to invoice a completed appointment.
  The total is (consultation fee + additional charges) minus the discount.

  Background:
    Given the consultation fee of the doctor is 50.00

  Scenario: Generate an invoice with charges and discount
    Given the appointment is completed
    When the user generates an invoice with additional charges "30" and discount "10" percent
    Then the invoice is stored with status "Unpaid"
    And the user receives the message "Invoice generated. Total: 72.00"

  Scenario: The appointment is not completed
    Given the appointment is scheduled
    When an invoice is requested for the appointment
    Then the system answers with the message "Only completed appointments can be invoiced"

  Scenario: The appointment already has an invoice
    Given an invoice exists for the appointment
    When another invoice is requested for the appointment
    Then the system answers with the message "Appointment already has an invoice"

  Scenario: The discount is too high
    Given the appointment is completed
    When the user generates an invoice with discount "51" percent
    Then the form shows the message "Discount percent must be between 0 and 50"
