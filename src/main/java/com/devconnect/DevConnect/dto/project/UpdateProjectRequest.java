package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PUT /api/v1/projects/{projectId} — a full replacement.
 *
 * Every client-owned field must be supplied; optional fields left out are
 * cleared, and the member list replaces the existing one (memberships that
 * disappear are deleted). projectId and createdAt are preserved. ownerId may
 * be changed, which re-resolves the owning developer.
 */
public record UpdateProjectRequest(

        @NotBlank(message = "Project title is required and must not be blank")
        @Size(max = 255, message = "Project title must not exceed 255 characters")
        String projectTitle,

        @NotBlank(message = "Project description is required and must not be blank")
        @Size(max = 2000, message = "Project description must not exceed 2000 characters")
        String projectDescription,

        @NotNull(message = "ownerId is required — a project must have an owning developer")
        Long ownerId,

        List<String> skills,

        List<String> techStack,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String gitHubUrl,

        @Valid
        List<ProjectMemberRequest> members
) {}
