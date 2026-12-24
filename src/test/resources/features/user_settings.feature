@ui @api @database @hw @converted_three

Feature: User profile settings


    Scenario: Persist prfoile changes in both databases
        Given a user with an account is logged in 
        And the user is on the profile settings page
        When the user updates their first name and phone number
        And saves the profile settings
        Then the user's first name, last name, email address, and phone number match the expected values in both databases
