@list
Feature: Find issues in a project
  Filter and search must return exactly the right issues.

  Scenario Outline: Filtering by state "<state>" returns only the <state> issue

    Given an open and a closed issue exist with the same unique label
    When I list the issues with that label and state "<state>"
    Then the response status is 200
    And the list contains only the <state> issue
    Examples:
      | state  |
      | opened |
      | closed |

  Scenario: Issues can be found by searching for their title

    Given an issue exists with a unique title
    When I search the issues for that title
    Then the response status is 200
    And the list contains only that issue