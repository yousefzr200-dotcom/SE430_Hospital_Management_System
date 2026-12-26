Feature: User Registration
  As a new employee I want to create an account so that I can use the hospital system.

  Scenario: A new employee registers with valid information
    Given no account exists for the email "alice@uni.edu"
    And the user provides name "Alice Smith", email "alice@uni.edu", and password "Secure@123"
    When the registration request is submitted
    Then the system creates a new account with role "STAFF"
    And the user receives the message "Registration successful"

  Scenario: The email is already registered
    Given an account exists for the email "alice@uni.edu"
    When another user registers with the email "ALICE@uni.edu"
    Then no account is created
    And the user receives the message "Email is already registered"

  Scenario: The passwords are different
    Given the user provides password "Secure@123" and confirmation "Secure@124"
    When the registration request is submitted
    Then no account is created
    And the user receives the message "Passwords do not match"

  Scenario: The password is too short
    Given the user provides a password with 7 characters
    When the registration request is submitted
    Then the user receives the message "Password must be between 8 and 20 characters"
