package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperRefResponse;
import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;

/**
 * One membership row inside a project response. The developer is a bounded
 * reference, so the project does not drag a full developer profile (and its
 * own project list) into the payload.
 */
public record ProjectMemberResponse(
        Long membershipId,
        DeveloperRefResponse developer,
        ProjectMemberRole role,
        LocalDateTime joinedAt
) {}
