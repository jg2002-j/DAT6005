package com.sv00003.studyplanner.task;

import java.util.UUID;

public class StudyTaskNotFoundException extends RuntimeException {

    public StudyTaskNotFoundException(UUID id) {
        super("Study task not found: " + id);
    }
}
