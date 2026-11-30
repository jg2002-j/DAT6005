package com.sv00003.studyplanner.task;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "A study task managed by the student")
public record StudyTask(
        @Schema(description = "Unique task identifier")
        UUID id,
        @Schema(description = "Task description")
        String title,
        @Schema(description = "Module code")
        String module,
        @Schema(description = "Due date")
        LocalDate dueDate,
        @Schema(description = "Whether the task is complete")
        boolean completed,
        @Schema(description = "Creation time")
        Instant createdAt
) {
}
