package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 *
 * projectId and createdAt are server-controlled and absent. The owner and the
 * members are given as developer ids, which the service resolves through
 * DeveloperRepository; techStack is given as skill names, resolved through
 * SkillRepository.
 */
public record CreateProjectRequest(

        @NotBlank(message = "Project title is required and must not be blank")
        @Size(max = 255, message = "Project title must not exceed 255 characters")
        String projectTitle,

        @NotBlank(message = "Project description is required and must not be blank")
        @Size(max = 2000, message = "Project description must not exceed 2000 characters")
        String projectDescription,

        @NotNull(message = "ownerId is required — a project must have an owning developer")
        Long ownerId,

        /** Free-text skill tags stored on the project itself. Optional. */
        List<String> skills,

        /** Skill names resolved onto shared Skill rows. Optional. */
        List<String> techStack,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String gitHubUrl,

        /** Optional initial members. The owner does not have to be listed here. */
        @Valid
        List<ProjectMemberRequest> members
) {}
