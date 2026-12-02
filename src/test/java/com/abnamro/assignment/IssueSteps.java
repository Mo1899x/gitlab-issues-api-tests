package com.abnamro.assignment;

import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.containsStringIgnoringCase;

public class IssueSteps {

    private final Map<String, Integer> issueIdsByState = new HashMap<>();
    private GitLabClient client = GitLabClient.authenticated();
    private Response response;
    private long issueProjectId;
    private Integer issueIid;
    private Integer issueId;
    private Integer originalIid;
    private String uniqueValue;

    @BeforeAll
    public static void createTestProjects() {
        ProjectSetup.create();
    }

    @AfterAll
    public static void deleteTestProjects() {
        ProjectSetup.delete();
    }

    private static String unique(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 8);
    }

    @Given("an open and a closed issue exist with the same unique label")
    public void anOpenAndAClosedIssueExistWithTheSameUniqueLabel() {
        uniqueValue = unique("label-");
        Response open = createForSetup(Map.of("title", "Open issue", "labels", uniqueValue));
        Response closed = createForSetup(Map.of("title", "Closed issue", "labels", uniqueValue));
        client.updateIssue(ProjectSetup.projectId, closed.path("iid"), Map.of("state_event", "close"))
                .then().statusCode(200);
        issueIdsByState.put("opened", open.path("id"));
        issueIdsByState.put("closed", closed.path("id"));
    }

    @Given("an issue exists with a unique title")
    public void anIssueExistsWithAUniqueTitle() {
        uniqueValue = unique("title-");
        issueId = createForSetup(Map.of("title", uniqueValue)).path("id");
    }

    @When("I create an issue with title {string}, description {string} and labels {string}")
    public void iCreateAnIssueWithTitleDescriptionAndLabels(String title, String description, String labels) {
        issueProjectId = ProjectSetup.projectId;
        response = client.createIssue(issueProjectId,
                Map.of("title", title, "description", description, "labels", labels));
        issueIid = response.path("iid");
        issueId = response.path("id");
    }

    @When("I get the issue")
    public void iGetTheIssue() {
        response = client.getIssue(issueProjectId, issueIid);
    }

    @When("I list the issues of the project")
    public void iListTheIssuesOfTheProject() {
        response = client.listIssues(issueProjectId, Map.of("per_page", 100));
    }

    @When("I list the issues with that label and state {string}")
    public void iListTheIssuesWithThatLabelAndState(String state) {
        response = client.listIssues(ProjectSetup.projectId, Map.of("labels", uniqueValue, "state", state));
    }

    @When("I search the issues for that title")
    public void iSearchTheIssuesForThatTitle() {
        response = client.listIssues(ProjectSetup.projectId, Map.of("search", uniqueValue));
    }

    @When("I update the issue title to {string} and the description to {string}")
    public void iUpdateTheIssueTitleToAndTheDescriptionTo(String title, String description) {
        response = client.updateIssue(issueProjectId, issueIid,
                Map.of("title", title, "description", description));
    }

    @When("I add the label {string} and remove the label {string}")
    public void iAddTheLabelAndRemoveTheLabel(String add, String remove) {
        response = client.updateIssue(issueProjectId, issueIid,
                Map.of("add_labels", add, "remove_labels", remove));
    }

    @When("I set the time estimate of the issue to {string}")
    public void iSetTheTimeEstimateOfTheIssueTo(String duration) {
        response = client.setTimeEstimate(issueProjectId, issueIid, duration);
    }

    @When("I remove the time estimate of the issue")
    public void iRemoveTheTimeEstimateOfTheIssue() {
        response = client.resetTimeEstimate(issueProjectId, issueIid);
    }

    @When("I close the issue")
    public void iCloseTheIssue() {
        response = client.updateIssue(issueProjectId, issueIid, Map.of("state_event", "close"));
    }

    @When("I reopen the issue")
    public void iReopenTheIssue() {
        response = client.updateIssue(issueProjectId, issueIid, Map.of("state_event", "reopen"));
    }

    @When("I clone the issue to the target project")
    public void iCloneTheIssueToTheTargetProject() {
        response = client.cloneIssue(issueProjectId, issueIid, ProjectSetup.targetProjectId);
    }

    @When("I move the issue to the target project")
    public void iMoveTheIssueToTheTargetProject() {
        originalIid = issueIid;
        response = client.moveIssue(issueProjectId, issueIid, ProjectSetup.targetProjectId);
        issueProjectId = ProjectSetup.targetProjectId;
        issueIid = response.path("iid");
        issueId = response.path("id");
    }

    @When("I delete the issue")
    public void iDeleteTheIssue() {
        response = client.deleteIssue(issueProjectId, issueIid);
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int status) {
        response.then().statusCode(status);
    }

    @Then("the issue title is {string}")
    public void theIssueTitleIs(String title) {
        response.then().body("title", equalTo(title));
    }

    @Then("the issue description is {string}")
    public void theIssueDescriptionIs(String description) {
        response.then().body("description", equalTo(description));
    }

    @Then("the issue has the labels {string}")
    public void theIssueHasTheLabels(String labels) {
        response.then().body("labels", containsInAnyOrder(labels.split(",")));
    }

    @Then("the issue state is {string}")
    public void theIssueStateIs(String state) {
        response.then().body("state", equalTo(state));
    }

    @Then("the time estimate is {string}")
    public void theTimeEstimateIs(String estimate) {
        response.then().body("human_time_estimate", equalTo(estimate));
    }

    @Then("the issue has no time estimate")
    public void theIssueHasNoTimeEstimate() {
        response.then()
                .body("time_estimate", equalTo(0))
                .body("human_time_estimate", nullValue());
    }

    @Then("the list contains the issue")
    public void theListContainsTheIssue() {
        response.then().body("id", hasItem(issueId));
    }

    @Then("the list contains only the {word} issue")
    public void theListContainsOnlyTheIssue(String state) {
        response.then().body("id", contains(issueIdsByState.get(state)));
    }

    @Then("the list contains only that issue")
    public void theListContainsOnlyThatIssue() {
        response.then().body("id", contains(issueId));
    }

    @Then("the issue belongs to the target project")
    public void theIssueBelongsToTheTargetProject() {
        assertThat(response.jsonPath().getLong("project_id"), equalTo(ProjectSetup.targetProjectId));
    }

    @Then("the clone is a different issue from the original")
    public void theCloneIsADifferentIssueFromTheOriginal() {
        response.then().body("id", not(equalTo(issueId)));
    }

    @Then("the original issue is closed and points to the moved issue")
    public void theOriginalIssueIsClosedAndPointsToTheMovedIssue() {
        client.getIssue(ProjectSetup.projectId, originalIid).then()
                .statusCode(200)
                .body("state", equalTo("closed"))
                .body("moved_to_id", equalTo(issueId));
    }

    @Then("the issue can no longer be found")
    public void theIssueCanNoLongerBeFound() {
        client.getIssue(issueProjectId, issueIid).then().statusCode(404);
    }

    private Response createForSetup(Map<String, Object> fields) {
        return client.createIssue(ProjectSetup.projectId, fields).then().statusCode(201).extract().response();
    }

    @Given("an issue exists with title {string}")
    public void anIssueExistsWithTitle(String title) {
        Response created = createForSetup(Map.of("title", title));
        issueProjectId = ProjectSetup.projectId;
        issueIid = created.path("iid");
        issueId = created.path("id");
    }

    @And("the request is sent by {string}")
    public void theRequestIsSentBy(String user) {
        client = switch (user) {
            case "a user with an invalid token" -> new GitLabClient("not-a-valid-token");
            case "a user without a token" -> GitLabClient.withoutToken();
            default -> throw new IllegalArgumentException("Unknown user: " + user);
        };
    }

    @When("I create an issue with title {string}")
    public void iCreateAnIssueWithTitle(String title) {
        response = client.createIssue(ProjectSetup.projectId, Map.of("title", title));
    }

    @When("I create an issue without a title")
    public void iCreateAnIssueWithoutATitle() {
        response = client.createIssue(ProjectSetup.projectId, Map.of());
    }

    @And("the error message mentions {string}")
    public void theErrorMessageMentions(String text) {
        assertThat(response.asString(), containsStringIgnoringCase(text));
    }

    @When("I change the issue field {string} to {string}")
    public void iChangeTheIssueFieldTo(String field, String value) {
        response = client.updateIssue(issueProjectId, issueIid, Map.of(field, value));
    }

    @When("I create an issue with a title of {int} characters")
    public void iCreateAnIssueWithATitleOfLengthCharacters(int length) {
        response = client.createIssue(ProjectSetup.projectId, Map.of("title", "a".repeat(length)));
    }
}