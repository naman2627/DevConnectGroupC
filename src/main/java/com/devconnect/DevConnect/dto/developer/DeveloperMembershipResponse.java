package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;

/**
 * One row of a developer's project membership: which project they joined, in
 * what role, and when. Carries the project id/title only — not the project
 * object — to keep the response graph bounded.
 */
public record DeveloperMembershipResponse(
        Long projectId,
        String projectTitle,
        ProjectMemberRole role,
        LocalDateTime joinedAt
) {}
