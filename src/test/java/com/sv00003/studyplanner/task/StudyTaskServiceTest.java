package com.sv00003.studyplanner.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudyTaskServiceTest {

    private SimpleMeterRegistry registry;
    private StudyTaskService service;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        service = new StudyTaskService(registry);
    }

    @Test
    void createsNormalisedTaskAndUpdatesMetrics() {
        StudyTask task = service.create(new CreateStudyTaskRequest(
                "  Finish report  ",
                " dat6005 ",
                LocalDate.now().plusDays(7)
        ));

        assertThat(task.title()).isEqualTo("Finish report");
        assertThat(task.module()).isEqualTo("DAT6005");
        assertThat(task.completed()).isFalse();
        assertThat(service.findAll()).containsExactly(task);
        assertThat(registry.counter("study.tasks.created").count()).isEqualTo(1);
        assertThat(registry.get("study.tasks.current").gauge().value()).isEqualTo(1);
    }

    @Test
    void completesTaskOnlyOnce() {
        StudyTask task = service.create(new CreateStudyTaskRequest(
                "Run Jenkins pipeline",
                "DAT6005",
                LocalDate.now().plusDays(1)
        ));

        assertThat(service.complete(task.id()).completed()).isTrue();
        assertThat(service.complete(task.id()).completed()).isTrue();
        assertThat(service.summary()).isEqualTo(new TaskSummary(1, 1, 0));
        assertThat(registry.counter("study.tasks.completed").count()).isEqualTo(1);
    }

    @Test
    void deletesTask() {
        StudyTask task = service.create(new CreateStudyTaskRequest(
                "Collect monitoring evidence",
                "DAT6005",
                LocalDate.now().plusDays(2)
        ));

        service.delete(task.id());

        assertThat(service.findAll()).isEmpty();
        assertThat(registry.get("study.tasks.current").gauge().value()).isZero();
    }

    @Test
    void rejectsUnknownTask() {
        UUID unknownId = UUID.randomUUID();

        assertThatThrownBy(() -> service.findById(unknownId))
                .isInstanceOf(StudyTaskNotFoundException.class)
                .hasMessageContaining(unknownId.toString());
    }
}
