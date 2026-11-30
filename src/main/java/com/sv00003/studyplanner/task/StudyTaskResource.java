package com.sv00003.studyplanner.task;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Study tasks")
public class StudyTaskResource {

    private final StudyTaskService service;

    public StudyTaskResource(StudyTaskService service) {
        this.service = service;
    }

    @POST
    @Operation(summary = "Create a study task")
    @APIResponses({
            @APIResponse(
                    responseCode = "201",
                    description = "Task created",
                    content = @Content(schema = @Schema(implementation = StudyTask.class))
            ),
            @APIResponse(responseCode = "400", description = "Request validation failed")
    })
    public Response create(@Valid CreateStudyTaskRequest request) {
        StudyTask task = service.create(request);
        return Response
                .created(URI.create("/api/tasks/" + task.id()))
                .entity(task)
                .build();
    }

    @GET
    @Operation(summary = "List all study tasks")
    @APIResponse(responseCode = "200", description = "Current study tasks")
    public List<StudyTask> findAll() {
        return service.findAll();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get one study task")
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Requested task",
                    content = @Content(schema = @Schema(implementation = StudyTask.class))
            ),
            @APIResponse(responseCode = "404", description = "Task not found")
    })
    public StudyTask findById(@PathParam("id") UUID id) {
        return service.findById(id);
    }

    @PATCH
    @Path("/{id}/complete")
    @Operation(summary = "Mark a study task complete")
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Completed task",
                    content = @Content(schema = @Schema(implementation = StudyTask.class))
            ),
            @APIResponse(responseCode = "404", description = "Task not found")
    })
    public StudyTask complete(@PathParam("id") UUID id) {
        return service.complete(id);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a study task")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Task deleted"),
            @APIResponse(responseCode = "404", description = "Task not found")
    })
    public Response delete(@PathParam("id") UUID id) {
        service.delete(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/summary")
    @Operation(summary = "Summarise task completion")
    @APIResponse(
            responseCode = "200",
            description = "Task totals",
            content = @Content(schema = @Schema(implementation = TaskSummary.class))
    )
    public TaskSummary summary() {
        return service.summary();
    }
}
