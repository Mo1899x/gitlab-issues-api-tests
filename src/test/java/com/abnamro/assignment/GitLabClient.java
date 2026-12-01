package com.abnamro.assignment;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class GitLabClient {

    private static final String BASE_URL = "https://gitlab.com/api/v4";

    private final RequestSpecification spec;

    GitLabClient(String token) {
        spec = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    static GitLabClient authenticated() {
        return new GitLabClient(Config.get("gitlab.token"));
    }

    Response createProject(String name) {
        return request().body(Map.of("name", name)).post("/projects");
    }

    Response deleteProject(long projectId) {
        return request().delete("/projects/{projectId}", projectId);
    }

    Response createIssue(long projectId, String title) {
        return request().body(Map.of("title", title)).post("/projects/{projectId}/issues", projectId);
    }

    Response getIssue(long projectId, int iid) {
        return request().get("/projects/{projectId}/issues/{iid}", projectId, iid);
    }

    Response updateIssue(long projectId, int iid, Map<String, Object> changes) {
        return request().body(changes).put("/projects/{projectId}/issues/{iid}", projectId, iid);
    }

    Response deleteIssue(long projectId, int iid) {
        return request().delete("/projects/{projectId}/issues/{iid}", projectId, iid);
    }

    private RequestSpecification request() {
        return given().spec(spec);
    }
}
