Feature: The life of an issue
  Create, read, update and delete an issue through the GitLab Issues API.

  Scenario: An issue is created
  Creating an issue with a title must succeed with status 201,
    and Gitlab must return the issue with that title.

    When I create an issue with title "Report export fails"
    Then the response status is 201
    Then the issue title is "Report export fails"