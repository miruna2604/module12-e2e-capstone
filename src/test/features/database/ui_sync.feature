@database @ui
Feature: UI changes are stored in JSON and SQLite
  Every scenario changes data through the RWA web UI and verifies the result in both databases: the JSON database
  (the source of truth) and its SQLite mirror. The test users are prepared through the API.

  Scenario: Signing up in the UI stores the user in JSON and SQLite
    When a new user signs up in the UI
    Then the new user is stored in both databases with a balance of 0

  Scenario: A payment made in the UI is stored in JSON and SQLite
    Given a user "sender" with a balance of 10000 and a bank account
    And a user "receiver" with a balance of 0 and a bank account
    And "sender" is logged in to the UI
    When "sender" pays "receiver" 25 with the description "UI payment"
    Then a completed payment from "sender" to "receiver" of 2500 cents with the description "UI payment" is stored in both databases
    And the balance of "sender" is 7500 in both databases
    And the balance of "receiver" is 2500 in both databases
    And "receiver" has a "received" notification for the transaction in both databases

  Scenario: A request made in the UI and accepted in the UI is stored in JSON and SQLite
    Given a user "requester" with a balance of 0 and a bank account
    And a user "payer" with a balance of 5000 and a bank account
    And "requester" is logged in to the UI
    When "requester" requests 15 from "payer" with the description "UI request"
    Then a pending request from "requester" to "payer" of 1500 cents is stored in both databases
    And "payer" has a "requested" notification for the transaction in both databases
    When "payer" logs in to the UI in a new browser session
    And "payer" accepts the request in the UI
    Then the request is stored as accepted and complete in both databases
    And the balance of "requester" is 1500 in both databases
    And the balance of "payer" is 3500 in both databases

  Scenario: A rejected UI request is stored without moving money
    Given a user "requester" with a balance of 0 and a bank account
    And a user "payer" with a balance of 5000 and a bank account
    And "requester" is logged in to the UI
    When "requester" requests 15 from "payer" with the description "UI rejected request"
    Then a pending request from "requester" to "payer" of 1500 cents is stored in both databases
    When "payer" logs in to the UI in a new browser session
    And "payer" rejects the request in the UI
    Then the request is stored as rejected and complete in both databases
    And the balance of "requester" is 0 in both databases
    And the balance of "payer" is 5000 in both databases

  Scenario: A like and a comment added in the UI are stored in JSON and SQLite
    Given a user "sender" with a balance of 10000 and a bank account
    And a user "receiver" with a balance of 0 and a bank account
    And a payment of 10 from "sender" to "receiver" was made through the API
    And "sender" is logged in to the UI
    When "sender" likes the transaction in the UI
    Then a like by "sender" on the transaction is stored in both databases with 2 notifications
    When "sender" comments "Commented from the UI" on the transaction in the UI
    Then the comment "Commented from the UI" by "sender" on the transaction is stored in both databases with 2 notifications

  Scenario: A notification marked as read in the UI is stored in JSON and SQLite
    Given a user "sender" with a balance of 10000 and a bank account
    And a user "receiver" with a balance of 0 and a bank account
    And a payment of 10 from "sender" to "receiver" was made through the API
    And the notification of "receiver" for the transaction is stored as unread in both databases
    And "receiver" is logged in to the UI
    When "receiver" marks the notification as read in the UI
    Then the notification is stored as read in both databases

  Scenario: A bank account created in the onboarding dialog is stored in JSON and SQLite
    Given a registered user "newcomer" with a balance of 0
    When "newcomer" signs in and creates the bank account "UI Sync Bank" with routing number "987654321" and account number "123456789" in the onboarding dialog
    Then the bank account of "newcomer" is stored in both databases as "UI Sync Bank" with routing number "987654321" and account number "123456789"

  Scenario: A bank account deleted in the UI is marked deleted in JSON and SQLite
    Given a user "owner" with a balance of 0 and a bank account
    And the bank account of "owner" is stored in both databases
    And "owner" is logged in to the UI
    When "owner" deletes the bank account in the UI
    Then the bank account is marked as deleted in both databases

  Scenario: Signup with mismatched passwords is rejected and not stored
    Given the signup form is completed with valid details and a password
    When the user confirms with a different password
    Then the password mismatch message is displayed
    And the signup button is disabled
    And the user is absent from both databases

  Scenario: Updating user settings in the UI is stored in JSON and SQLite
    Given a user "user" with a balance of 0 and a bank account
    And "user" is logged in to the UI
    When "user" updates their profile settings in the UI
    Then "user" has updated profile settings stored in both databases