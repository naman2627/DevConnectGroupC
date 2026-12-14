package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.project.ProjectRefResponse;
import com.devconnect.DevConnect.dto.skill.SkillResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Single-object response for a developer: POST, GET /{id}, PUT and PATCH.
 *
 * Relationships are represented as bounded summaries (skill rows, project
 * references, membership rows) rather than nested entity graphs, so the JSON
 * has a fixed depth and no cycles.
 */
public record DeveloperResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        Double yearsOfExperience,
        String githubUrl,
        String linkedInUrl,
        List<SkillResponse> skills,
        List<ProjectRefResponse> ownedProjects,
        List<DeveloperMembershipResponse> joinedProjects,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
