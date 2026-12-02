# ABN AMRO coding challenge assignment for Quality Engineer API

## Objective

Test assignment to check knowledge in automated testing of APIs.

The goal is to write automated tests for the CRUD operations plus some edge cases of the GitLab Issues API.
Documentation: https://docs.gitlab.com/api/issues/

I did not use any GitLab library, all requests are sent with Rest Assured directly to the API.

## Assumptions

- Tests run on gitlab.com
- The token has `api` scope
- The test projects are private
- Max title length is 255

## Tools used

- Java 17
- Maven 3.9
- Cucumber 7
- JUnit 5
- Rest Assured 5

## Before running

You need a GitLab account and a personal access token with `api` scope.

Create a file `local.properties` in the project root and put the token in it:

```
gitlab.token=your-token
```

This file is in .gitignore so it will not be pushed.

## Installation

Use the maven command line to install framework.

```
mvn clean install
```

(this also runs the tests, so add the token first)

## Running Testcases

Use the maven command line to run testcases

```
mvn test
```

To run only some tests use the tags:

```
mvn test "-Dcucumber.filter.tags=@smoke"
mvn test "-Dcucumber.filter.tags=@list"
mvn test "-Dcucumber.filter.tags=@edge"
```

## How the tests work

Before the tests start, 2 private projects are created in GitLab (main and target, the target is used for clone and move).
Each scenario creates its own issues so the scenarios don't depend on each other, that's why they can run in parallel.
At the end both projects are deleted.

If you stop a run in the middle, the projects can stay in your account (`gitlab-issues-api-tests-...`), just delete them from GitLab.

Feature files:
- `issues_lifecycle.feature` - full flow of an issue: create, get, list, update, labels, time estimate, close, reopen, clone, move and delete
- `issues_list.feature` - filter by state and search by title
- `issues_edge_cases.feature` - invalid/missing token and title validation

The test cases are described in [testplan.txt](testplan.txt).

## Notes

- I'm testing against the real GitLab API, no mocks, so you need internet to run the tests.
- I kept the lifecycle as one long scenario because each step needs the issue from the step before it. Splitting it would mean creating the issue again in every scenario.
- Every scenario creates its own issues. It's a few more calls, but this way nothing is shared and the tests can run in parallel without breaking each other.
- By default the issues list only returns 20 issues. Right now a run creates around 12, so it's fine, but I added `per_page=100` so the list test doesn't break later when more tests are added.
- Something I didn't expect: getting a private issue without a token gives 404, not 401. GitLab just hides the project, so the test checks for 404.
