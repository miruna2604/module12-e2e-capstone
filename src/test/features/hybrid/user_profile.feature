@hybrid
Feature: User profile updates across API and browser

  Scenario: An API profile update is visible in My Account
    Given a user "member" with a balance of 0 and a bank account
    When "member" updates their first name to "API Updated" through the API
    Then the API response status is 204
    When "member" is logged in to the UI
    And the user navigates to My Account
    Then My Account displays the first name "API Updated"

  Scenario: A browser profile update is returned by the API
    Given a user "member" with a balance of 0 and a bank account
    And "member" has a valid phone number "6155551212" set through the API
    Then the API response status is 204
    When "member" is logged in to the UI
    When the user navigates to My Account
    And "member" updates their first name to "Browser Updated" in My Account
    Then the browser profile update status is 204
    When "member" reads their own account through the API
    Then the API response status is 200
    And the API user response for "member" has first name "Browser Updated"
