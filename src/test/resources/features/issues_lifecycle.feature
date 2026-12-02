@lifecycle @smoke
Feature: The life of an issue Create, read, update and delete an issue through the GitLab Issues API.

  Scenario: An issue is created, read, changed, cloned, moved and deleted

    When I create an issue with title "Report export fails", description "Export to CSV fails" and labels "bug,backend"
    Then the response status is 201
    And the issue title is "Report export fails"
    And the issue has the labels "bug,backend"
    And the issue state is "opened"

    When I get the issue
    Then the response status is 200
    And the issue title is "Report export fails"

    When I list the issues of the project
    Then the response status is 200
    And the list contains the issue

    When I update the issue title to "Report export fails for large reports" and the description to "reports with more than 1000 rows"
    Then the response status is 200
    And the issue title is "Report export fails for large reports"
    And the issue description is "reports with more than 1000 rows"

    When I get the issue
    Then the response status is 200
    And the issue title is "Report export fails for large reports"

    When I add the label "urgent" and remove the label "backend"
    Then the response status is 200
    And the issue has the labels "bug,urgent"

    When I set the time estimate of the issue to "1h"
    Then the response status is 200
    And the time estimate is "1h"

    When I remove the time estimate of the issue
    Then the response status is 200
    And the issue has no time estimate

    When I close the issue
    Then the response status is 200
    And the issue state is "closed"

    When I reopen the issue
    Then the response status is 200
    And the issue state is "opened"

    When I clone the issue to the target project
    Then the response status is 201
    And the issue belongs to the target project
    And the issue title is "Report export fails for large reports"
    And the clone is a different issue from the original

    When I move the issue to the target project
    Then the response status is 201
    And the issue belongs to the target project
    And the issue title is "Report export fails for large reports"
    And the original issue is closed and points to the moved issue

    When I delete the issue
    Then the response status is 204
    And the issue can no longer be found