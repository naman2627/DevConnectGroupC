package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{projectId} — a partial update.
 *
 * Null handling (the documented contract for this lab):
 *   - An omitted field arrives as null and is left unchanged.
 *   - An explicit null is indistinguishable from an omitted field under plain
 *     Jackson binding and is likewise treated as "leave unchanged", so PATCH
 *     cannot null out a field. Use PUT to clear optional fields, or send an
 *     empty array to empty "skills", "techStack" or "members".
 *   - A supplied collection replaces the stored one wholesale; it is not merged.
 *   - ownerId, when supplied, re-resolves the owning developer.
 */
public record PatchProjectRequest(

        @Size(max = 255, message = "Project title must not exceed 255 characters")
        String projectTitle,

        @Size(max = 2000, message = "Project description must not exceed 2000 characters")
        String projectDescription,

        Long ownerId,

        List<String> skills,

        List<String> techStack,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String gitHubUrl,

        @Valid
        List<ProjectMemberRequest> members
) {}
