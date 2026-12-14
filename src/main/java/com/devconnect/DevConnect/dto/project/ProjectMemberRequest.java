package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;

/**
 * A project member supplied by the client, as an id plus a role. The service
 * resolves developerId through DeveloperRepository before assigning the
 * relationship; an unknown id is a 404 and the same id twice in one request
 * is a 409 (the ProjectMember table is unique on developer_id + project_id).
 */
public record ProjectMemberRequest(

        @NotNull(message = "developerId is required for a project member")
        Long developerId,

        @NotNull(message = "role is required for a project member (ADMIN, MENTOR or MEMBER)")
        ProjectMemberRole role
) {}
