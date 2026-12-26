Feature: User Logout
  As a logged-in user I want to log out so that nobody else can use my session.

  Scenario: A logged-in user logs out
    Given "Alice Smith" is logged in
    When the user clicks "Log out"
    Then the session ends and the login screen is opened
    And the user receives the message "Logout successful"

  Scenario: Logout without a session
    Given no user is logged in
    When a logout is requested
    Then the system answers with the message "No user is logged in"
