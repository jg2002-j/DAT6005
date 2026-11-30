package com.sv00003.studyplanner.task;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Summary of current task completion")
public record TaskSummary(long total, long completed, long outstanding) {
}
