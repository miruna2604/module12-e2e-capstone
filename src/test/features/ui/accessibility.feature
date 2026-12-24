@ui
Feature: Transaction form accessibility

  Scenario: A request can be submitted using keyboard navigation
    Given the user opens the login page
    When the user logs in with configured credentials
    And the user selects the first recipient in the new transaction form
    Then the amount field has keyboard focus
    When the user types "1" and presses Tab
    Then the note field has keyboard focus
    When the user types "Accessibility test request" and presses Tab
    Then the Request button has keyboard focus
    When the user presses Enter to submit the request
    Then the request confirmation is displayed

  Scenario: Transaction form fields have accessible labels
    Given the user opens the login page
    When the user logs in with configured credentials
    And the user selects the first recipient in the new transaction form
    Then the transaction fields have accessible labels
