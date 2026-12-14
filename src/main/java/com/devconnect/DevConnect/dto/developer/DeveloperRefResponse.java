package com.devconnect.DevConnect.dto.developer;

/**
 * Minimal reference to a developer, embedded inside project responses so a
 * project can name its owner and members without nesting a full profile (and
 * without the Developer -> Project -> Developer recursion that returning the
 * entity would produce).
 */
public record DeveloperRefResponse(
        Long id,
        String name,
        String email
) {}
