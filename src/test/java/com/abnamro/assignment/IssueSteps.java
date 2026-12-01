package com.abnamro.assignment;

import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import java.util.Map;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;

public class IssueSteps {

    private final GitLabClient client = GitLabClient.authenticated();
    private Response response;
    private Integer issueId;

    @BeforeAll
    public static void createTestProject() {
        ProjectSetup.create();
    }

    @AfterAll
    public static void deleteTestProject() {
        ProjectSetup.delete();
    }

    @When("I get the issue")
    public void iGetTheIssue() {
        response = client.getIssue(ProjectSetup.projectId, issueId);
    }

    @When("I create an issue with title {string}, description {string} and labels {string}")
    public void iCreateAnIssueWithTitleDescriptionAndLabels(String title, String description, String labels) {
        response = client.createIssue(ProjectSetup.projectId,
                Map.of("title", title, "description", description, "labels", labels));
        issueId = response.path("iid");
    }

    @When("I update the issue title to {string} and the description to {string}")
    public void iUpdateTheIssueTitleToAndTheDescriptionTo(String title, String description) {
        response = client.updateIssue(ProjectSetup.projectId, issueId,
                Map.of("title", title, "description", description));
    }

    @When("I add the label {string} and remove the label {string}")
    public void iAddTheLabelAndRemoveTheLabel(String add, String remove) {
        response = client.updateIssue(ProjectSetup.projectId, issueId,
                Map.of("add_labels", add, "remove_labels", remove));
    }

    @When("I delete the issue")
    public void iDeleteTheIssue() {
        response = client.deleteIssue(ProjectSetup.projectId, issueId);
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

    @Then("the issue can no longer be found")
    public void theIssueCanNoLongerBeFound() {
        client.getIssue(ProjectSetup.projectId, issueId).then().statusCode(404);
    }

    @And("the issue has the labels {string}")
    public void theIssueHasTheLabels(String labels) {
        response.then().body("labels", containsInAnyOrder(labels.split(",")));
    }

    @And("the issue state is {string}")
    public void theIssueStateIs(String state) {
        response.then().body("state", equalTo(state));
    }

}