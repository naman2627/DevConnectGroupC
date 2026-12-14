package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * List response for developers: GET /api/v1/developers and
 * GET /api/v1/developers/search.
 *
 * Deliberately narrower than DeveloperResponse — a list does not carry bios,
 * contact details or project graphs. Skills appear as plain names, which is
 * what a results list needs.
 */
public record DeveloperSummaryResponse(
        Long id,
        String name,
        String email,
        String city,
        Double yearsOfExperience,
        List<String> skills
) {}
