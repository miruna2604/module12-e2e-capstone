@api
Feature: API Transactions

  Scenario: An unauthenticated client cannot list transactions
    When an anonymous client requests the transactions list
    Then the API response status is 401

  @database
  Scenario: A payment above the balance triggers a bank withdrawal
    Given a registered user "sender" with a balance of 1000
    And a registered user "receiver" with a balance of 0
    And "sender" is logged in through the API
    When "sender" pays "receiver" 59 through the API with the description "API payment"
    Then the API response status is 200
    And the created transaction is a payment of 5900 cents from "sender" to "receiver" with the description "API payment"
    And the JSON database holds 1 complete payments of 5900 cents from "sender" to "receiver"
    And the notifications of "receiver" in the JSON database match the payments and likes
    And a completed payment from "sender" to "receiver" of 5900 cents with the description "API payment" is stored in both databases
    And a bank transfer of 4900 cents of type "withdrawal" for "sender" is stored in both databases
    And "receiver" has 0 bank transfers in both databases
    And the balance of "sender" is 0 in both databases
    And the balance of "receiver" is 5900 in both databases
    And "receiver" has a "received" notification for the transaction in both databases

  @database
  Scenario Outline: A sender with enough balance makes <payments> payments and likes <likes> of them
    Given a registered user "sender" with a balance of 10000
    And a registered user "receiver" with a balance of 0
    And "sender" is logged in through the API
    When "sender" makes <payments> payments of 2300 cents to "receiver" through the API
    And "sender" likes <likes> of the payments through the API
    Then the payment and like responses are valid for payments of 2300 cents from "sender" to "receiver"
    And "sender" has 0 bank transfers in both databases
    And "receiver" has 0 bank transfers in both databases
    And the JSON database holds <payments> complete payments of 2300 cents from "sender" to "receiver"
    And the notifications of "receiver" in the JSON database match the payments and likes
    And the likes of "sender" in the JSON database match the liked payments
    And the balances of "sender" and "receiver" reflect the payments in both databases

    Examples:
      | payments | likes |
      | 1        | 0     |
      | 2        | 2     |

  @database
  Scenario: Several payments are all present in both databases
    Given a registered user "sender" with a balance of 100000
    And a registered user "receiver" with a balance of 0
    And "sender" is logged in through the API
    When "sender" pays "receiver" 10 through the API with the description "Payment 1"
    And "sender" pays "receiver" 20 through the API with the description "Payment 2"
    And "sender" pays "receiver" 30 through the API with the description "Payment 3"
    Then 3 transactions from "sender" with the amounts "1000, 2000, 3000" are stored in both databases
    And the balances of "sender" and "receiver" reflect the payments in both databases
    And "receiver" has 3 notifications in both databases

  @database
  Scenario: A request and its acceptance are synced to SQLite
    Given a registered user "requester" with a balance of 0
    And a registered user "payer" with a balance of 5000
    And "requester" is logged in through the API
    When "requester" requests 15 from "payer" through the API with the description "Please pay"
    Then the API response status is 200
    And a pending request from "requester" to "payer" of 1500 cents is stored in both databases
    And "payer" has a "requested" notification for the transaction in both databases
    When "payer" is logged in through the API
    And "payer" accepts the request through the API
    Then the API response status is 204
    And the request is stored as accepted and complete in both databases
    And the balance of "requester" is 1500 in both databases
    And the balance of "payer" is 3500 in both databases
    And the transaction has 2 notifications in both databases

  Scenario: An unrelated user cannot read a private transaction
    Given a registered user "owner" with a balance of 0
    And a registered user "recipient" with a balance of 0
    And a registered user "outsider" with a balance of 0
    And "owner" is logged in through the API
    When "owner" updates the profile through the API with first name "Private Owner", last name "Test", phone number "6155551212" and privacy level "private"
    Then the API response status is 204
    When "owner" requests 1 from "recipient" through the API with the description "Private security test"
    Then the API response status is 200
    When "outsider" is logged in through the API
    And the logged-in user reads the transaction through the API
    Then the API response status is 404

  @database
  Scenario: A negative payment is rejected without changing either database
    Given a registered user "sender" with a balance of 1000
    And a registered user "receiver" with a balance of 0
    And "sender" is logged in through the API
    When "sender" pays "receiver" -10 through the API with the description "Negative payment"
    Then the API response status is 422
    And no transactions from "sender" are stored in both databases
    And the balance of "sender" is 1000 in both databases
    And the balance of "receiver" is 0 in both databases

  @database
  Scenario Outline: An invalid transaction payload is rejected without changing balances
    Given a registered user "sender" with a balance of 10000
    And a registered user "receiver" with a balance of 0
    And "sender" is logged in through the API
    When "sender" submits an invalid transaction field "<field>" to "receiver" through the API
    Then the API response status is 422
    And the transaction validation error identifies "<field>"
    And no transactions from "sender" are stored in both databases
    And the balance of "sender" is 10000 in both databases
    And the balance of "receiver" is 0 in both databases

    Examples:
      | field         |
      | transactionType |
      | amount          |
      | receiverId      |

  Scenario Outline: The transaction list can be filtered by status
    Given a registered user "sender" with a balance of 10000
    And a registered user "receiver" with a balance of 0
    And "sender" is logged in through the API
    When "sender" pays "receiver" 23 through the API with the description "Status filter payment"
    And "sender" requests 10 from "receiver" through the API with the description "Status filter request"
    When the transaction list is filtered by status "<status>" through the API
    Then the API response status is 200
    And the filtered transaction list contains the expected "<status>" transaction

    Examples:
      | status   |
      | complete |
      | pending  |

  @database
  Scenario Outline: An invalid request status is rejected without changing the request
    Given a registered user "requester" with a balance of 10000
    And a registered user "payer" with a balance of 0
    And "requester" is logged in through the API
    When "requester" requests 10 from "payer" through the API with the description "Invalid request status"
    Then the API response status is 200
    And a pending request from "requester" to "payer" of 1000 cents is stored in both databases
    When "payer" is logged in through the API
    And "payer" tries to set request status "<status>" through the API
    Then the API response status is 422
    And the transaction validation error identifies "requestStatus"
    And a pending request from "requester" to "payer" of 1000 cents is stored in both databases
    And the balance of "requester" is 10000 in both databases
    And the balance of "payer" is 0 in both databases

    Examples:
      | status    |
      | unknown   |
      | completed |
