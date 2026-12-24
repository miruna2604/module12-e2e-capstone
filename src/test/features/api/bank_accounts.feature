@api
Feature: API Bank accounts

  Scenario: An unauthenticated client cannot list bank accounts
    When an anonymous client requests the bank accounts list
    Then the API response status is 401

  @database
  Scenario: Creating and deleting a bank account is synced to SQLite
    Given a registered user "owner" with a balance of 0
    And "owner" is logged in through the API
    When "owner" creates the bank account "Sync Bank" with routing number "987654321" and account number "123456789" through the API
    Then the API response contains no errors
    And the bank account of "owner" is stored in both databases as "Sync Bank" with routing number "987654321" and account number "123456789"
    When "owner" deletes the bank account through the API
    Then the API response contains no errors
    And the bank account is marked as deleted in both databases
