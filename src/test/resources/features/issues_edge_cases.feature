@edge
Feature: Edge cases and errors
  Wrong access, invalid input and missing resources.

  Rule: A valid token is required

    Scenario Outline: Reading the issue as <user> gives status <status>
    Without a token, GitLab hides the private project: 404, not 401.

      Given an issue exists with title "Protected issue"
      And the request is sent by "<user>"
      When I get the issue
      Then the response status is <status>

      Examples:
        | user                         | status |
        | a user with an invalid token | 401    |
        | a user without a token       | 404    |

    Scenario Outline: Creating an issue as <user> gives status 401
    Writing always needs a valid token.

      Given the request is sent by "<user>"
      When I create an issue with title "Should not be created"
      Then the response status is 401

      Examples:
        | user                         |
        | a user with an invalid token |
        | a user without a token       |