@login
Feature: Login and logout
  As an HR admin
  I want to sign in and out of Horilla HR
  So that only authorised users can reach HR data

  # Scenario 1 (positive, end-to-end): login -> dashboard -> logout -> session really ended
  @positive
  Scenario: Admin logs in, checks the dashboard and logs out
    Given the user is on the login page
    When the user logs in with valid credentials
    Then the dashboard is displayed
    And the main menu shows "Employee" and "Leave"
    And the header shows the user name "Adam Admin"
    When the user logs out
    Then the login page is displayed
    When the user opens the dashboard URL directly
    Then the login page is displayed

  # Scenario 2 (negative): an invalid login is refused.
  # Only one row, to keep failed login attempts on the shared demo low.
  @negative
  Scenario Outline: Login is refused for invalid credentials - <case>
    Given the user is on the login page
    When the user logs in with username "<username>" and password "<password>"
    Then the login page is displayed
    And the login error message is "<message>"

    Examples:
      | case         | username           | password          | message                       |
      | unknown user | unknown.user.check | NotARealPassword1 | Invalid username or password. |
