package com.sv00003.studyplanner.task;

import static org.assertj.core.api.Assertions.assertThat;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudyTaskResourceUnitTest {

    private StudyTaskResource resource;

    @BeforeEach
    void setUp() {
        resource = new StudyTaskResource(
                new StudyTaskService(new SimpleMeterRegistry())
        );
    }

    @Test
    void delegatesTaskLifecycleToService() {
        Response createdResponse = resource.create(new CreateStudyTaskRequest(
                "Prepare deployment",
                "DAT6005",
                LocalDate.now().plusDays(5)
        ));
        StudyTask created = (StudyTask) createdResponse.getEntity();

        assertThat(createdResponse.getStatus()).isEqualTo(201);
        assertThat(createdResponse.getLocation().getPath())
                .endsWith("/api/tasks/" + created.id());
        assertThat(resource.findById(created.id())).isEqualTo(created);
        assertThat(resource.findAll()).containsExactly(created);
        assertThat(resource.complete(created.id()).completed()).isTrue();
        assertThat(resource.summary()).isEqualTo(new TaskSummary(1, 1, 0));

        assertThat(resource.delete(created.id()).getStatus()).isEqualTo(204);
        assertThat(resource.findAll()).isEmpty();
    }

    @Test
    void mapsMissingTaskToJsonNotFoundResponse() {
        UUID id = UUID.randomUUID();
        StudyTaskNotFoundException exception = new StudyTaskNotFoundException(id);

        Response response = new StudyTaskNotFoundExceptionMapper()
                .toResponse(exception);

        assertThat(response.getStatus()).isEqualTo(404);
        assertThat(response.getEntity())
                .isEqualTo(Map.of("message", "Study task not found: " + id));
    }
}
