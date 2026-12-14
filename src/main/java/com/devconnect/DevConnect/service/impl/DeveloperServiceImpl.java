package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Developer module business logic: DTO/entity conversion, the project's
 * duplicate rules, and relationship resolution through repositories.
 *
 * Every method is transactional, which is what lets the mapper walk the lazy
 * skills / ownedProjects / joinedProjects collections while building a
 * response. Nothing here is held in memory between requests — all state lives
 * in PostgreSQL via JpaRepository.
 */
@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository,
                                DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    // ─── Reads ───────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getAllDevelopers() {
        return developerMapper.toSummaries(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.developer(id));
        return developerMapper.toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getDeveloperBySkill(String skill, String nameFilter) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        List<Developer> matches = (nameFilter == null || nameFilter.isBlank())
                ? developerRepository.getDeveloperBySkill(skill.trim())
                : developerRepository.getDeveloperBySkillAndName(skill.trim(), nameFilter.trim());
        return developerMapper.toSummaries(matches);
    }

    // ─── Writes ──────────────────────────────────────────────────

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        // Duplicate rule carried over from the entity's unique constraints.
        if (developerRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException(
                    "A developer already exists with email " + request.email());
        }
        if (developerRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException(
                    "A developer already exists with phone number " + request.phoneNumber());
        }

        List<Skill> skills = resolveSkills(request.skills());
        Developer developer = developerMapper.toEntity(request, skills);

        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.developer(id));

        requireEmailAvailable(request.email(), id);
        requirePhoneAvailable(request.phoneNumber(), id);

        // PUT clears the skill set when "skills" is absent, so pass an empty
        // list rather than null.
        List<Skill> skills = resolveSkills(request.skills());
        developerMapper.applyFullUpdate(developer, request, skills == null ? List.of() : skills);

        // saveAndFlush so the @PreUpdate callback has run (and updatedAt is set)
        // before the entity is mapped into the response.
        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.developer(id));

        if (request.email() != null) {
            requireEmailAvailable(request.email(), id);
        }
        if (request.phoneNumber() != null) {
            requirePhoneAvailable(request.phoneNumber(), id);
        }

        // null here means "skills was absent" -> leave the stored set alone.
        List<Skill> skills = resolveSkills(request.skills());
        developerMapper.applyPatch(developer, request, skills);

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    /**
     * Turns incoming skill names into managed Skill rows, which is the
     * "resolve related records through a repository before assigning the
     * relationship" step. Existing rows are reused case-insensitively so the
     * vocabulary does not fragment into Java / java / JAVA; names not seen
     * before are inserted. Duplicates within one request are collapsed so the
     * developer_skills join table never gets the same pair twice.
     *
     * @return null when names is null, so PATCH can tell "absent" from "empty"
     */
    private List<Skill> resolveSkills(List<String> names) {
        if (names == null) {
            return null;
        }
        Map<String, Skill> resolved = new LinkedHashMap<>();
        for (String raw : names) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String name = raw.trim();
            String key = name.toLowerCase(Locale.ROOT);
            if (resolved.containsKey(key)) {
                continue;
            }
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            resolved.put(key, skill);
        }
        return new ArrayList<>(resolved.values());
    }

    /** Lets a developer keep their own email, but not take someone else's. */
    private void requireEmailAvailable(String email, Long developerId) {
        Optional<Developer> existing = developerRepository.findByEmail(email);
        if (existing.isPresent() && !existing.get().getId().equals(developerId)) {
            throw new DuplicateResourceException(
                    "Email " + email + " is already used by developer " + existing.get().getId());
        }
    }

    private void requirePhoneAvailable(String phoneNumber, Long developerId) {
        Optional<Developer> existing = developerRepository.findByPhoneNumber(phoneNumber);
        if (existing.isPresent() && !existing.get().getId().equals(developerId)) {
            throw new DuplicateResourceException(
                    "Phone number " + phoneNumber + " is already used by developer "
                            + existing.get().getId());
        }
    }
}
