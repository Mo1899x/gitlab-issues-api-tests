package com.abnamro.assignment;

import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class IssueSteps {

    private static final String BASE_URL = "https://gitlab.com/api/v4";
    private static int projectId;
    private Integer issueId;
    private Response response;

    @BeforeAll
    public static void createTestProject() {
        projectId = given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + Config.get("gitlab.token"))
                .contentType(ContentType.JSON)
                .body(Map.of("name", "gitlab-issues-api-tests-" + System.currentTimeMillis()))
                .post("/projects")
                .then().statusCode(201)
                .extract().jsonPath().getInt("id");
    }
    @AfterAll
    public static void deleteTestProject() {
        given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + Config.get("gitlab.token"))
                .delete("/projects/{projectId}", projectId)
                .then().statusCode(202);
    }

    @When("I create an issue with title {string}")
    public void iCreateAnIssueWithTitle(String title) {
        response = given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + Config.get("gitlab.token"))
                .contentType(ContentType.JSON)
                .body(Map.of("title", title))
                .post("/projects/{projectId}/issues", projectId);
        issueId = response.path("iid");
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int status) {
        response.then().statusCode(status);
    }

    @Then("the issue title is {string}")
    public void theIssueTitleIs(String title) {
        response.then().body("title", equalTo(title));
    }

    @When("I get the issue")
    public void iGetTheIssue() {
        response = given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + Config.get("gitlab.token"))
                .get("/projects/{projectId}/issues/{iid}", projectId, issueId);
    }

    @When("I update the issue title to {string} and the description to {string}")
    public void iUpdateTheIssueTitleToAndTheDescriptionTo(String title, String description) {
        response = given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + Config.get("gitlab.token"))
                .contentType(ContentType.JSON)
                .body(Map.of("title", title, "description", description))
                .put("/projects/{projectId}/issues/{iid}", projectId, issueId);
    }

    @And("the issue description is {string}")
    public void theIssueDescriptionIs(String description) {
        response.then().body("description", equalTo(description));
    }
}