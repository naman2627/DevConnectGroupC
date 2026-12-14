package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * List response for projects: GET /api/v1/projects, GET /api/v1/projects/search
 * and GET /api/v1/projects/developer/{developerId}.
 *
 * Narrower than ProjectResponse — no description body and no membership rows,
 * just the owner id/name and the skill names a results list needs.
 */
public record ProjectSummaryResponse(
        Long projectId,
        String projectTitle,
        Long ownerId,
        String ownerName,
        List<String> skills,
        List<String> techStack,
        String gitHubUrl
) {}
