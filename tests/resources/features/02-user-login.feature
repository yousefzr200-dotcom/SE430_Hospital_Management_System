Feature: User Login
  As a registered user I want to log in so that only authorised staff can see hospital data.

  Background:
    Given an account exists with email "alice@uni.edu" and password "Secure@123"

  Scenario: Login with correct credentials
    When the user logs in with email "alice@uni.edu" and password "Secure@123"
    Then the dashboard is opened
    And the user receives the message "Login successful"

  Scenario: Login with a wrong password
    When the user logs in with email "alice@uni.edu" and password "Wrong@123"
    Then the user stays on the login screen
    And the user receives the message "Invalid email or password"

  Scenario: The account is locked after five failed attempts
    Given the user has entered a wrong password 4 times
    When the user enters a wrong password again
    Then the user receives the message "Too many failed attempts. Account locked for 15 minutes"
    And a login with the correct password shows the message "Account is locked. Try again later"

  Scenario: The account unlocks after 15 minutes
    Given the account was locked 15 minutes ago
    When the user logs in with the correct password
    Then the user receives the message "Login successful"
