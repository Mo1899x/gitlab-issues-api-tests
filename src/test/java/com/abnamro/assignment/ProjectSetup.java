package com.abnamro.assignment;

public class ProjectSetup {
    private static final GitLabClient CLIENT = GitLabClient.authenticated();

    static long projectId;

    private ProjectSetup() {
    }

    static void create() {
        projectId = CLIENT.createProject("gitlab-issues-api-tests-" + System.currentTimeMillis())
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    static void delete() {
        CLIENT.deleteProject(projectId).then().statusCode(202);
    }
}
