@ui
Feature: UI My Account

  Scenario: A logged-in user can navigate to My Account
    Given the user opens the login page
    When the user logs in with configured credentials
    And the user navigates to My Account
    Then the My Account page is displayed
