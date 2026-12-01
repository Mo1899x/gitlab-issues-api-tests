Feature: The life of an issue
  Create, read, update and delete an issue through the GitLab Issues API.

  Scenario: An issue is created and read

    When I create an issue with title "Report export fails"
    Then the response status is 201
    Then the issue title is "Report export fails"


    When I get the issue
    Then the response status is 200
    And the issue title is "Report export fails"