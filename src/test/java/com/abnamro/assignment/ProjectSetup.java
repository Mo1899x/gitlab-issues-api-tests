package com.abnamro.assignment;

final class ProjectSetup {

    private static final GitLabClient CLIENT = GitLabClient.authenticated();
    private static final String PROJECT_NAME = "gitlab-issues-api-tests-";

    static long projectId;
    static long targetProjectId;

    private ProjectSetup() {
    }

    static void create() {
        projectId = create("main-");
        targetProjectId = create("target-");
    }

    static void delete() {
        CLIENT.deleteProject(projectId).then().statusCode(202);
        CLIENT.deleteProject(targetProjectId).then().statusCode(202);
    }

    private static long create(String role) {
        return CLIENT.createProject(PROJECT_NAME  + role + System.currentTimeMillis())
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }
}