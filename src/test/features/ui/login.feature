@ui
Feature: UI Login

  Scenario: Successful login with configured credentials
    Given the user opens the login page
    When the user logs in with configured credentials
    Then the home page is displayed
    And the logout button is displayed

  Scenario: Invalid login credentials are rejected
    Given the user opens the login page
    When the user submits invalid credentials
    Then the invalid login error message is displayed