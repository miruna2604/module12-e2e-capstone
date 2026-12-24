@api
Feature: API Login

  Scenario: Successful API login with configured credentials
    Given configured API login credentials
    When the client calls login API
    Then the API response status is 200
    And the API response contains the configured username

  Scenario: Successful API login and list bank accounts
    Given configured API login credentials
    When the client calls login API
    Then the API response status is 200
    And the API response contains the configured username
    And the API response contains the user balance stored in the JSON database
    When the client calls list bank accounts API
    Then the bank accounts response contains bank accounts data

  Scenario Outline: Rejecting API login with <credential>
    Given configured API login credentials
    When the client attempts login with "<credential>"
    Then the API response status is <status>
    And the login API error message is "<message>"

    Examples:
      | credential       | status | message     |
      | invalid password | 401    | Unauthorized |
      | invalid username | 401    | Unauthorized |
      | missing username | 400    | Bad Request  |
      | missing password | 400    | Bad Request  |
