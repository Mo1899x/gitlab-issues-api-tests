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

  Rule: The title is required and at most 255 characters

    Scenario: An issue without a title is rejected
    The error names the missing field.

      When I create an issue without a title
      Then the response status is 400
      And the error message mentions "title"

    Scenario: Changing the title to empty is rejected
    An issue cannot lose its title.

      Given an issue exists with title "Keep this title"
      When I change the issue field "title" to ""
      Then the response status is 400
      And the error message mentions "title"

    Scenario Outline: A title of length <length> gives status <status>
    Boundary values around the limit.

      When I create an issue with a title of <length> characters
      Then the response status is <status>

      Examples:
        | length | status |
        | 0      | 400    |
        | 1      | 201    |
        | 255    | 201    |
        | 256    | 400    |

    Scenario: A title with accents and HTML is kept as it was sent
    Special characters are stored unchanged.

      When I create an issue with title "Café résumé <b>bold</b> & 'quotes'"
      Then the response status is 201
      And the issue title is "Café résumé <b>bold</b> & 'quotes'"