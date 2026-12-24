@api @database @hw @converted_three

Feature: Contact management

  Scenario: Removing a contact preserves both users and their transaction history
    Given two users exist and the owner has a contact with a completed transaction
    When the owner removes that contact
    Then the contact is absent from both JSON and SQLite
    And both users still exist in JSON and SQLite
    And the completed transaction remains unchanged in both databases