package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Request body for PUT /api/v1/developers/{id} — a full replacement.
 *
 * Every client-owned field must be supplied. Any optional field left out is
 * cleared, which is what distinguishes PUT from PATCH here. The id,
 * createdAt and ownership/membership relationships are server-controlled and
 * are preserved across the update.
 *
 * This is a separate type from CreateDeveloperRequest rather than a reused one:
 * the two contracts only look alike today, and create additionally decides
 * identity (email/phone uniqueness against a brand-new row).
 */
public record UpdateDeveloperRequest(

        @NotBlank(message = "Name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required and must not be blank")
        @Email(message = "Email must be a valid email address")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @NotBlank(message = "Phone number is required and must not be blank")
        @Size(max = 255, message = "Phone number must not exceed 255 characters")
        String phoneNumber,

        @NotBlank(message = "Bio is required and must not be blank")
        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio,

        @Size(max = 255, message = "City must not exceed 255 characters")
        String city,

        @NotNull(message = "Years of experience is required")
        @PositiveOrZero(message = "Years of experience cannot be negative")
        @DecimalMax(value = "60.0", message = "Years of experience cannot exceed 60")
        Double yearsOfExperience,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String githubUrl,

        @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
        String linkedInUrl,

        /** Replaces the whole skill set. Null or [] clears it. */
        List<String> skills
) {}
