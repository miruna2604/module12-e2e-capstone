@database
Feature: JSON and SQLite structure validation
  The SQLite database must expose the same tables and fields as the JSON database.

  Background:
    Given the JSON and SQLite databases are available

  Scenario: The SQLite connection pool is established and answers queries
    Then the SQLite connection is established and answers a query

  Scenario: The JSON file can be read and exposes the expected collections
    Then the JSON database exposes all the RWA collections

  Scenario: JSON collections and SQLite tables have the same names
    Then the SQLite tables have the same names as the JSON collections

  Scenario: Several pooled connections read the same data
    Then a second SQLite connection reads the same row counts

  Scenario Outline: The SQLite columns of <table> are exactly the JSON fields
    Then the columns of the SQLite table "<table>" are exactly the JSON fields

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

  Scenario Outline: JSON and SQLite hold the same number of rows in <table>
    Then JSON and SQLite hold the same number of rows in "<table>"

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

  Scenario Outline: SQLite declares the reference columns of <table> as foreign keys
    Then SQLite declares the reference columns "<columns>" of "<table>" as foreign keys

    Examples:
      | table         | columns                                 |
      | bankaccounts  | userId                                  |
      | contacts      | userId, contactUserId                   |
      | transactions  | senderId, receiverId                    |
      | likes         | userId, transactionId                   |
      | comments      | userId, transactionId                   |
      | notifications | userId, transactionId, likeId, commentId |
      | banktransfers | userId, transactionId                   |
