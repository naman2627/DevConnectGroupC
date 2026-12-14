package com.devconnect.DevConnect.dto.project;

/**
 * Minimal reference to a project, embedded in developer responses to list the
 * projects a developer owns without nesting the project graph.
 */
public record ProjectRefResponse(
        Long projectId,
        String projectTitle
) {}
