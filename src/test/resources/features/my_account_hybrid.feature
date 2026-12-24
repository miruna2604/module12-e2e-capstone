@hybrid @api @ui
Feature: My Account with an API login session

    Scenario: Open My Account using a session created through the API
    Given a user account is created and logged in through the API
    When the API session is used to open My Account in the browser
    Then the My Account page is visible