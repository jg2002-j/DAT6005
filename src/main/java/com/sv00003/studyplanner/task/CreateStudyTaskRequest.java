package com.sv00003.studyplanner.task;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record CreateStudyTaskRequest(
        @Schema(description = "Task description")
        @NotBlank
        @Size(max = 120)
        String title,

        @Schema(description = "Module code")
        @NotBlank
        @Size(max = 40)
        String module,

        @Schema(description = "Due date")
        @NotNull
        @FutureOrPresent
        LocalDate dueDate
) {
}
