@api @database
Feature: API Contacts

  Scenario: Removing a contact preserves users and transaction history
    Given a registered user "owner" with a balance of 10000
    And a registered user "contact" with a balance of 0
    And "owner" is logged in through the API
    When "owner" adds "contact" as a contact through the API
    Then the API response status is 200
    And the contact of "owner" with "contact" is stored in both databases
    When "owner" pays "contact" 10 through the API with the description "Payment before contact removal"
    Then the API response status is 200
    And a completed payment from "owner" to "contact" of 1000 cents with the description "Payment before contact removal" is stored in both databases
    And the users and completed transaction are recorded before contact removal
    When "owner" removes the contact through the API
    Then the API response status is 200
    And the contact is absent from both databases
    And the users and completed transaction remain unchanged in both databases
