package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Project module HTTP boundary. Same contract rules as DeveloperController:
 * DTOs only, thin methods, statuses for success / missing / conflict.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * GET /api/v1/projects → 200 with a list of summaries.
     *
     * An empty table is an empty list, not a 404: the starter returned 404 here,
     * which conflates "no projects yet" with "this endpoint does not exist".
     */
    @GetMapping
    public ResponseEntity<List<ProjectSummaryResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    /** GET /api/v1/projects/{projectId} → 200 with the full project, or 404. */
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectById(projectId));
    }

    /** GET /api/v1/projects/search?skill=Java → 200, empty list when nothing matches. */
    @GetMapping("/search")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectBySkill(
            @RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectBySkill(skill));
    }

    /**
     * GET /api/v1/projects/developer/{developerId} → 200 with the projects the
     * developer owns or is a member of, or 404 when the developer is unknown.
     */
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectByDeveloperId(
            @PathVariable Long developerId) {
        return ResponseEntity.ok(projectService.getProjectByDeveloperId(developerId));
    }

    /** POST /api/v1/projects → 201 with Location, 404 unknown owner/member, 409 duplicate title. */
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest createProjectRequest) {

        ProjectResponse created = projectService.createProject(createProjectRequest);

        return ResponseEntity
                .created(URI.create("/api/v1/projects/" + created.projectId()))
                .body(created);
    }

    /** PUT /api/v1/projects/{projectId} → 200 with the replaced project, or 404 / 409. */
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest updateProjectRequest) {

        return ResponseEntity.ok(projectService.replaceProject(projectId, updateProjectRequest));
    }

    /** PATCH /api/v1/projects/{projectId} → 200 with the updated project, or 404 / 409. */
    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody PatchProjectRequest patchProjectRequest) {

        return ResponseEntity.ok(projectService.updateProject(projectId, patchProjectRequest));
    }
}
