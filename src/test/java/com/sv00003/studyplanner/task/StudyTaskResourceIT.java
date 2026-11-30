package com.sv00003.studyplanner.task;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import jakarta.ws.rs.core.MediaType;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

@QuarkusIntegrationTest
class StudyTaskResourceIT {

    @Test
    void createsReadsCompletesAndDeletesTask() {
        String dueDate = LocalDate.now().plusDays(5).toString();
        String taskId = given()
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "title": "Prepare deployment",
                          "module": "DAT6005",
                          "dueDate": "%s"
                        }
                        """.formatted(dueDate))
                .when()
                .post("/api/tasks")
                .then()
                .statusCode(201)
                .header("Location", containsString("/api/tasks/"))
                .body("title", equalTo("Prepare deployment"))
                .body("module", equalTo("DAT6005"))
                .extract()
                .path("id");

        given()
                .when()
                .get("/api/tasks/{id}", taskId)
                .then()
                .statusCode(200)
                .body("id", equalTo(taskId));

        given()
                .when()
                .patch("/api/tasks/{id}/complete", taskId)
                .then()
                .statusCode(200)
                .body("completed", equalTo(true));

        given()
                .when()
                .delete("/api/tasks/{id}", taskId)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/api/tasks/{id}", taskId)
                .then()
                .statusCode(404);
    }

    @Test
    void rejectsInvalidRequest() {
        given()
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "title": "",
                          "module": "",
                          "dueDate": "2020-01-01"
                        }
                        """)
                .when()
                .post("/api/tasks")
                .then()
                .statusCode(400);
    }

    @Test
    void exposesHealthMetricsOpenApiAndSwaggerUi() {
        given()
                .when()
                .get("/api/tasks")
                .then()
                .statusCode(200);

        given()
                .when()
                .get("/q/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));

        given()
                .when()
                .get("/q/metrics")
                .then()
                .statusCode(200)
                .body(containsString("study_tasks_current"));

        given()
                .accept(MediaType.APPLICATION_JSON)
                .when()
                .get("/q/openapi")
                .then()
                .statusCode(200)
                .body(containsString("/api/tasks"));

        given()
                .redirects()
                .follow(true)
                .when()
                .get("/q/swagger-ui/")
                .then()
                .statusCode(200)
                .body(containsString("OpenAPI UI"));
    }
}
