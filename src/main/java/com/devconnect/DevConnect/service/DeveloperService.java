package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;

import java.util.List;

/**
 * Developer module use cases. The interface speaks DTOs in both directions —
 * entities never cross this boundary, so controllers cannot reach persistence
 * objects and the HTTP contract stays independent of the entity model.
 */
public interface DeveloperService {

    /** All developer profiles, as bounded list summaries. */
    List<DeveloperSummaryResponse> getAllDevelopers();

    /**
     * One developer profile.
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if no such id
     */
    DeveloperResponse getDeveloperById(Long id);

    /**
     * Developers holding the given skill (case-insensitive exact match on the
     * skill name), optionally narrowed by a partial name match. Returns an
     * empty list when nothing matches.
     */
    List<DeveloperSummaryResponse> getDeveloperBySkill(String skill, String nameFilter);

    /**
     * Creates a developer profile.
     * @throws com.devconnect.DevConnect.exception.DuplicateResourceException on a taken email or phone number
     */
    DeveloperResponse createDeveloper(CreateDeveloperRequest createDeveloperRequest);

    /**
     * Full update (PUT): replaces every client-owned field, preserving the id,
     * createdAt and the project relationships.
     */
    DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest updateDeveloperRequest);

    /** Partial update (PATCH): applies only the fields the request supplied. */
    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest patchDeveloperRequest);
}
