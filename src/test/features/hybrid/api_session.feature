@hybrid
Feature: Browser session created by the API

  Scenario: My Account loads using the API login session cookie
    Given a new user is registered and logged in through the API
    When the browser reuses the API login session
    Then the My Account page is displayed
