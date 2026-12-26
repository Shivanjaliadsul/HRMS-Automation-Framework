@employee
Feature: Employee management
  As an HR admin
  I want to add employees and get clear errors for invalid data
  So that the employee records stay correct

  # All test data is in the Examples tables; the steps contain no fixed values.

  # Scenario 3 (positive, end-to-end): create -> search -> open profile -> verify.
  # The step adds a timestamp to the last name, email and phone, so every run is unique.
  # The created employee is NOT deleted, so it can be checked afterwards.
  @positive
  Scenario Outline: Admin onboards a new employee and verifies the profile
    Given the admin is logged in
    When the admin opens the new employee form
    And the admin enters a unique employee with first name "<first name>", last name "<last name>" and email domain "<email domain>"
    And the admin saves the employee
    Then the employee save message is "<message>"
    When the admin searches for the new employee
    Then exactly one employee is listed with the entered email and phone
    When the admin opens the new employee's profile
    Then the profile shows the entered name, email and phone

    Examples:
      | first name | last name | email domain | message             |
      | AutoEmp    | Test      | example.com  | New Employee Added. |

  # Scenario 4 (negative): invalid data is refused and nothing is saved.
  # A non-empty first name gets a timestamp, so the "not saved" search can only match this run.
  # These messages come from the browser itself and the wording is Chrome's.
  # Hooks skips @chrome-only scenarios automatically when another browser is used.
  @negative @chrome-only
  Scenario Outline: Employee form rejects invalid data - <case>
    Given the admin is logged in
    When the admin opens the new employee form
    And the admin enters first name "<first name>" and email "<email>"
    And the admin saves the employee
    Then the employee form shows the validation message "<message>"
    And the employee is not saved

    Examples:
      | case                 | first name | email        | message                                                                       |
      | empty first name     |            |              | Please fill out this field.                                                   |
      | invalid email format | ValCheck   | not-an-email | Please include an '@' in the email address. 'not-an-email' is missing an '@'. |

  # Scenario 4 (negative), server-side check: an email that already belongs to another employee.
  # It first checks that the existing employee is in the demo data; if not, the scenario is skipped.
  @negative
  Scenario Outline: Employee form rejects an email that is already used
    Given the admin is logged in
    And the existing employee "<existing employee>" with email "<email>" is listed
    When the admin opens the new employee form
    And the admin enters first name "<first name>" and email "<email>"
    And the admin saves the employee
    Then the employee form shows the validation message "<message>"
    And the employee is not saved

    Examples:
      | existing employee | first name | email                           | message                                                                           |
      | Emily Carter      | ValCheck   | emily.carter@northwind-tech.com | An Employee with this Email already exists in company Northwind Technologies Inc. |
