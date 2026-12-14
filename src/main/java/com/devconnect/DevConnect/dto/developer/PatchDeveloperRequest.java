package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id} — a partial update.
 *
 * Null handling (the documented contract for this lab):
 *   - A field omitted from the JSON body arrives as null and is left unchanged.
 *   - A field sent explicitly as null is indistinguishable from an omitted one
 *     with plain Jackson binding, so it is also treated as "leave unchanged".
 *     PATCH therefore cannot clear a field; use PUT to clear optional fields,
 *     or send "skills": [] to empty the skill set.
 *   - A field sent with a value replaces the stored value. "skills" is replaced
 *     wholesale rather than merged.
 *
 * Validation constraints only fire on fields that are actually present, so a
 * partial body is not rejected for the fields it omits.
 */
public record PatchDeveloperRequest(

        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @Email(message = "Email must be a valid email address")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Size(max = 255, message = "Phone number must not exceed 255 characters")
        String phoneNumber,

        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio,

        @Size(max = 255, message = "City must not exceed 255 characters")
        String city,

        @PositiveOrZero(message = "Years of experience cannot be negative")
        @DecimalMax(value = "60.0", message = "Years of experience cannot exceed 60")
        Double yearsOfExperience,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String githubUrl,

        @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
        String linkedInUrl,

        List<String> skills
) {}
