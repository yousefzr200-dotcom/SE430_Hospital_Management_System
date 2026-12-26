Feature: Manage Payments
  As a staff member I want to record full and partial payments and see the payment history.

  Background:
    Given an unpaid invoice of 50.00 exists

  Scenario: Pay the whole balance
    When the user records a payment of "50" by "Card"
    Then the status of the invoice changes to "Paid"
    And the user receives the message "Payment recorded. Invoice is fully paid"

  Scenario: Pay a part of the balance
    When the user records a payment of "20" by "Cash"
    Then the status of the invoice changes to "Partially paid"
    And the user receives the message "Payment recorded. Remaining balance: 30.00"

  Scenario: The payment is higher than the balance
    When the user records a payment of "50.01" by "Cash"
    Then no payment is stored
    And the form shows the message "Payment amount must be between 0.01 and 50.00"

  Scenario: The invoice is already paid
    Given the invoice is fully paid
    When another payment is recorded
    Then the system answers with the message "Invoice is already fully paid"
