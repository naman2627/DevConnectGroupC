package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperRefResponse;
import com.devconnect.DevConnect.dto.skill.SkillResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Single-object response for a project: POST, GET /{projectId}, PUT and PATCH.
 * The owner and members are bounded developer references, so the payload has
 * no Project -> Developer -> Project cycle.
 */
public record ProjectResponse(
        Long projectId,
        String projectTitle,
        String projectDescription,
        DeveloperRefResponse owner,
        List<String> skills,
        List<SkillResponse> techStack,
        List<ProjectMemberResponse> members,
        String gitHubUrl,
        LocalDateTime projectCreatedAt
) {}
