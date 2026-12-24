@database
Feature: JSON and SQLite data integrity validation
  Content parity, unique keys and referential integrity are checked against both databases.

  Background:
    Given the JSON and SQLite databases are available

  Scenario Outline: Every row of <table> has the same values in JSON and SQLite
    Then every row of "<table>" has the same values in JSON and SQLite

    Examples:
      | table         |
      | users         |
      | bankaccounts  |
      | contacts      |
      | transactions  |
      | likes         |
      | comments      |
      | notifications |
      | banktransfers |

  Scenario Outline: The ids of <table> are unique in JSON and SQLite
    Then the ids of "<table>" are unique in JSON and SQLite

    Examples:
      | table         |
      | users         |
      | bankaccounts  |
      | contacts      |
      | transactions  |
      | likes         |
      | comments      |
      | notifications |
      | banktransfers |

  Scenario Outline: <child>.<column> has no orphaned references to <parent> in JSON or SQLite
    Then "<child>" has no "<column>" value without a matching row in "<parent>" in JSON or SQLite

    Examples:
      | child         | column        | parent       |
      | bankaccounts  | userId        | users        |
      | contacts      | userId        | users        |
      | contacts      | contactUserId | users        |
      | transactions  | senderId      | users        |
      | transactions  | receiverId    | users        |
      | likes         | userId        | users        |
      | likes         | transactionId | transactions |
      | comments      | userId        | users        |
      | comments      | transactionId | transactions |
      | notifications | userId        | users        |
      | notifications | transactionId | transactions |
      | notifications | likeId        | likes        |
      | notifications | commentId     | comments     |
      | banktransfers | userId        | users        |
      | banktransfers | transactionId | transactions |

  Scenario: Every notification refers to exactly one kind in both databases
    Then every notification refers to exactly one kind in JSON and SQLite

  Scenario: Boolean fields are consistent between the databases
    Then boolean fields only contain true or false in JSON and 0 or 1 in SQLite
