package com.sv00003.studyplanner;

import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.info.Contact;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.info.License;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@OpenAPIDefinition(
        info = @Info(
                title = "DAT6005 Study Planner API",
                version = "1.0",
                description = "A small Quarkus REST API used to demonstrate a complete DevOps lifecycle.",
                contact = @Contact(name = "DAT6005 student"),
                license = @License(name = "Coursework demonstration")
        ),
        tags = @Tag(
                name = "Study tasks",
                description = "Create, review, complete and delete study tasks."
        )
)
public final class StudyPlannerOpenApi {

    private StudyPlannerOpenApi() {
    }
}
