@api @database
Feature: API Likes, comments and notifications

  Scenario: A like and its notifications are synced to SQLite
    Given a registered user "sender" with a balance of 10000
    And a registered user "receiver" with a balance of 0
    And a payment of 10 from "sender" to "receiver" was made through the API
    When "sender" likes the transaction through the API
    Then the API response status is 200
    And a like by "sender" on the transaction is stored in both databases with 2 notifications
    And the notifications of the like are addressed to "sender" and "receiver" in both databases

  Scenario: A comment and its notifications are synced to SQLite
    Given a registered user "sender" with a balance of 10000
    And a registered user "receiver" with a balance of 0
    And a payment of 10 from "sender" to "receiver" was made through the API
    When "sender" comments "Thanks for the sync!" on the transaction through the API
    Then the API response status is 200
    And the comment "Thanks for the sync!" by "sender" on the transaction is stored in both databases with 2 notifications
    And the notifications of the comment are addressed to "sender" and "receiver" in both databases

  Scenario: A third-party like appears on the transaction and notifies its parties
    Given a registered user "sender" with a balance of 10000
    And a registered user "receiver" with a balance of 0
    And a registered user "third-party" with a balance of 0
    And "sender" is logged in through the API
    When "sender" pays "receiver" 23 through the API with the description "Third-party like"
    Then the API response status is 200
    And the created transaction is a payment of 2300 cents from "sender" to "receiver" with the description "Third-party like"
    When "third-party" is logged in through the API
    Then the API response status is 200
    When "third-party" likes the transaction through the API
    Then the API response status is 200
    When the client retrieves likes for the transaction through the API
    Then the API response status is 200
    And the likes response contains a like by "third-party" for this transaction
    And a like by "third-party" on the transaction is stored in both databases with 2 notifications
    And the notifications of the like are addressed to "sender" and "receiver" in both databases

  Scenario: A third-party comment appears on the transaction and notifies its parties
    Given a registered user "sender" with a balance of 10000
    And a registered user "receiver" with a balance of 0
    And a registered user "third-party" with a balance of 0
    And "sender" is logged in through the API
    When "sender" pays "receiver" 23 through the API with the description "Third-party comment"
    Then the API response status is 200
    And the created transaction is a payment of 2300 cents from "sender" to "receiver" with the description "Third-party comment"
    When "third-party" is logged in through the API
    Then the API response status is 200
    When "third-party" comments "Comment from third party" on the transaction through the API
    Then the API response status is 200
    When the client retrieves comments for the transaction through the API
    Then the API response status is 200
    And the comments response contains "Comment from third party" by "third-party" for this transaction
    And the comment "Comment from third party" by "third-party" on the transaction is stored in both databases with 2 notifications
    And the notifications of the comment are addressed to "sender" and "receiver" in both databases

  Scenario: Marking a notification as read is synced to SQLite
    Given a registered user "sender" with a balance of 10000
    And a registered user "receiver" with a balance of 0
    And a payment of 10 from "sender" to "receiver" was made through the API
    And the notification of "receiver" for the transaction is stored as unread in both databases
    When "receiver" is logged in through the API
    And "receiver" marks the notification as read through the API
    Then the API response status is 204
    And the notification is stored as read in both databases
