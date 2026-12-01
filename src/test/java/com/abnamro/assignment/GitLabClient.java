package com.abnamro.assignment;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

final class GitLabClient {

    private static final String BASE_URL = "https://gitlab.com/api/v4";

    private final RequestSpecification spec;

    GitLabClient(String token) {
        this(Map.of("Authorization", "Bearer " + token));
    }

    private GitLabClient(Map<String, String> headers) {
        spec = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .addHeaders(headers)
                .build();
    }

    static GitLabClient authenticated() {
        return new GitLabClient(Config.get("gitlab.token"));
    }

    static GitLabClient withoutToken() {
        return new GitLabClient(Map.of());
    }


    Response createProject(String name) {
        return request().body(Map.of("name", name)).post("/projects");
    }

    Response deleteProject(long projectId) {
        return request().delete("/projects/{projectId}", projectId);
    }

    Response createIssue(long projectId, Map<String, Object> fields) {
        return request().body(fields).post("/projects/{projectId}/issues", projectId);
    }

    Response getIssue(long projectId, int iid) {
        return request().get("/projects/{projectId}/issues/{iid}", projectId, iid);
    }

    Response listIssues(long projectId, Map<String, Object> filters) {
        return request().queryParams(filters).get("/projects/{projectId}/issues", projectId);
    }

    Response updateIssue(long projectId, int iid, Map<String, Object> changes) {
        return request().body(changes).put("/projects/{projectId}/issues/{iid}", projectId, iid);
    }

    Response deleteIssue(long projectId, int iid) {
        return request().delete("/projects/{projectId}/issues/{iid}", projectId, iid);
    }

    Response setTimeEstimate(long projectId, int iid, String duration) {
        return request().body(Map.of("duration", duration))
                .post("/projects/{projectId}/issues/{iid}/time_estimate", projectId, iid);
    }

    Response resetTimeEstimate(long projectId, int iid) {
        return request().post("/projects/{projectId}/issues/{iid}/reset_time_estimate", projectId, iid);
    }

    Response cloneIssue(long projectId, int iid, long targetProjectId) {
        return request().body(Map.of("to_project_id", targetProjectId))
                .post("/projects/{projectId}/issues/{iid}/clone", projectId, iid);
    }

    Response moveIssue(long projectId, int iid, long targetProjectId) {
        return request().body(Map.of("to_project_id", targetProjectId))
                .post("/projects/{projectId}/issues/{iid}/move", projectId, iid);
    }

    private RequestSpecification request() {
        return given().spec(spec);
    }
}