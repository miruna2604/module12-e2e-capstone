@ui @database @hw @converted_three

Feature: Signup validation


    Scenario: Reject signup when the passwords do not match
        Given the user is on the signup page
        And the user has entered valid signup details and a password
        When the user enters a password confirmation that does not match the password
        Then signup button is disabled
        And no user with the entered username exists in either database