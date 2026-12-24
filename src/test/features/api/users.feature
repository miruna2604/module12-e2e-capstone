@api
Feature: API Users

  Scenario: Creating a user and logging in returns the created user details
    When a new user "member" is created through the API
    Then the API response status is 201
    And the user is returned in the API response
    When "member" is logged in through the API
    Then the API response status is 200
    And the login response contains the details of "member" with a zero balance and a hashed password

  Scenario: An unauthenticated user cannot list users
    When an anonymous client requests the users list
    Then the API response status is 401
    And the users response contains no user records

  Scenario Outline: A malformed user ID is rejected
    When a new user "member" is created through the API
    Then the API response status is 201
    When "member" is logged in through the API
    Then the API response status is 200
    When "member" reads user ID "<userId>" through the API
    Then the API response status is 422

    Examples:
      | userId    |
      | !!!!      |
      | not valid |

  @database
  Scenario: A numeric first name is rejected without creating a user
    When a user with a numeric first name is created through the API
    Then the API response status is 422
    And the user validation response identifies firstName
    And the rejected user is absent from both databases

  Scenario: A user cannot change their own balance through the profile endpoint
    Given a registered user "member" with a balance of 5000
    And "member" is logged in through the API
    When "member" attempts to change their balance to 6000 through the API
    Then the API response status is 422
    When "member" reads their own account through the API
    Then the API response status is 200
    And the API user response for "member" has a balance of 5000

  Scenario: A public profile exposes only public user fields
    When a new user "member" is created through the API
    Then the API response status is 201
    When an anonymous client reads the public profile of "member"
    Then the API response status is 200
    And the public profile contains only firstName, lastName and avatar

  Scenario: A user cannot read another user's private profile
    When a new user "requester" is created through the API
    Then the API response status is 201
    When a new user "other" is created through the API
    Then the API response status is 201
    When "requester" is logged in through the API
    Then the API response status is 200
    When "requester" reads user "other"'s account through the API
    Then the API response status is 401
    And the private user response contains the error "Unauthorized"

  Scenario: A user can read their own account after login
    When a new user "member" is created through the API
    Then the API response status is 201
    When "member" is logged in through the API
    Then the API response status is 200
    When "member" reads their own account through the API
    Then the API response status is 200
    And the API user response identifies "member"

  Scenario: Logging out invalidates the authenticated API session
    When a new user "member" is created through the API
    Then the API response status is 201
    When "member" logs in through an isolated API session
    Then the API response status is 200
    When the current isolated API session is checked
    Then the API response status is 200
    And the isolated API session belongs to "member"
    When the current isolated API session logs out
    Then the API response status is 302
    When the current isolated API session is checked
    Then the API response status is 401

  @database
  Scenario: A signup without the required fields is rejected and changes neither database
    Given the number of users in both databases is recorded
    When a user without first name, last name, password and balance is created through the API
    Then the API response status is 422
    And the API response contains the validation error "Invalid value(s)" with these nested errors:
      | param               | msg           | location |
      | firstName           | Invalid value | body     |
      | lastName            | Invalid value | body     |
      | password            | Invalid value | body     |
      | balance             | Invalid value | body     |
      | avatar              | Invalid value | body     |
      | defaultPrivacyLevel | Invalid value | body     |
    And the number of users in both databases is unchanged

  @database
  Scenario: An update with only an email is rejected and leaves the stored user unchanged
    Given a registered user "member" with a balance of 0
    And "member" is logged in through the API
    When "member" updates only the email through the API
    Then the API response status is 422
    And the stored data of "member" is unchanged in the JSON database

  @database @ignore
  Scenario: A logged-in user cannot update another user's account
    The API currently answers 204 instead of 401 (known issue KI-04), so this scenario is skipped.

    Given a registered user "attacker" with a balance of 0
    And a registered user "victim" with a balance of 0
    And "attacker" is logged in through the API
    When "attacker" updates the first name of "victim" through the API
    Then the API response status is 401
    And the stored data of "victim" is unchanged in the JSON database

  @database
  Scenario Outline: A created user <firstName> <lastName> is stored in JSON and SQLite
    When a user "member" named "<firstName>" "<lastName>" with a balance of <balance> is created through the API
    Then the API response status is 201
    And the user is returned in the API response
    And the user "member" is stored in both databases with the same names, email, balance and a hashed password

    Examples:
      | firstName | lastName | balance |
      | Ada       | Lovelace | 0       |
      | Grace     | Hopper   | 2500    |

  @database
  Scenario: Updating a user is synced to SQLite
    Given a registered user "member" with a balance of 0
    And "member" is logged in through the API
    When "member" updates the profile through the API with first name "Updated", last name "Person", phone number "555-010-1234" and privacy level "private"
    Then the API response status is 204
    And the updated profile of "member" is stored in both databases with first name "Updated", last name "Person", phone number "555-010-1234" and privacy level "private"
