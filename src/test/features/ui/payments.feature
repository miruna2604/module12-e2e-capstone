@ui
Feature: UI Payments

  Scenario Outline: A user pays another user <amount> with the description <description>
    Given a user "sender" with a balance of 10000 and a bank account
    And a user "receiver" with a balance of 0 and a bank account
    And "sender" is logged in to the UI
    When "sender" pays "receiver" <amount> with the description "<description>"
    Then the payment confirmation is displayed
    And the user remains on the new transaction page
    And the payment completion message is displayed for description "<description>"
    And the create-another-transaction option is displayed

    Examples:
      | amount | description   |
      | 25     | Lunch payment |

    @ignore
    Examples: Disabled, the old test targeted the amount field wrapper instead of the input
      | amount | description     |
      | 50     | Dinner payment  |
      | 75     | Shared expenses |

  Scenario: A user can verify their payment in Mine
    Given a user "sender" with a balance of 10000 and a bank account
    And a user "receiver" with a balance of 0 and a bank account
    And "sender" is logged in to the UI
    When "sender" pays "receiver" 25 with the description "UI details payment"
    And "sender" opens their transaction with description "UI details payment" in Mine
    Then the transaction details show "receiver" as recipient, description "UI details payment", and amount "-$25.00"

  Scenario: A user can comment on their transaction in Mine
    Given a user "sender" with a balance of 10000 and a bank account
    And a user "receiver" with a balance of 0 and a bank account
    And "sender" is logged in to the UI
    When "sender" pays "receiver" 25 with the description "UI comment payment"
    And "sender" opens their transaction with description "UI comment payment" in Mine
    And "sender" comments "A comment from Mine" on the transaction in Mine
    Then the comment "A comment from Mine" is visible on the transaction
