package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Project module business logic. The in-memory store the starter carried has
 * been removed — every read and write goes through JpaRepository, so data
 * survives an application restart.
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository,
                              ProjectMemberRepository projectMemberRepository,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.projectMapper = projectMapper;
    }

    // ─── Reads ───────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getAllProjects() {
        return projectMapper.toSummaries(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> ResourceNotFoundException.project(projectId));
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        String needle = skill.trim();

        // The model carries two skill collections on Project: the shared
        // techStack relationship and the project's own free-text tags. Search
        // both and merge, keyed by project id so a project that matches in
        // both collections is still returned once.
        Map<Long, Project> merged = new LinkedHashMap<>();
        for (Project project : projectRepository.searchByTechStackSkill(needle)) {
            merged.put(project.getProjectId(), project);
        }
        for (Project project : projectRepository.searchBySkillTag(needle)) {
            merged.putIfAbsent(project.getProjectId(), project);
        }

        return projectMapper.toSummaries(new ArrayList<>(merged.values()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw ResourceNotFoundException.developer(developerId);
        }
        return projectMapper.toSummaries(projectRepository.findAllByDeveloperInvolvement(developerId));
    }

    // ─── Writes ──────────────────────────────────────────────────

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = loadDeveloper(request.ownerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_Id(
                request.projectTitle(), owner.getId())) {
            throw new DuplicateResourceException("Developer " + owner.getId()
                    + " already owns a project titled '" + request.projectTitle() + "'");
        }

        List<Skill> techStack = resolveSkills(request.techStack());
        Project project = projectMapper.toEntity(request, owner, techStack);
        syncMembers(project, request.members());

        // cascade = ALL on Project.members persists the membership rows too.
        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> ResourceNotFoundException.project(projectId));

        Developer owner = loadDeveloper(request.ownerId());
        requireTitleAvailable(request.projectTitle(), owner.getId(), projectId);

        List<Skill> techStack = resolveSkills(request.techStack());
        projectMapper.applyFullUpdate(project, request, owner,
                techStack == null ? List.of() : techStack);

        // PUT replaces the member list; an absent "members" clears it.
        syncMembers(project, request.members() == null ? List.of() : request.members());

        // Flush before mapping so cascaded membership inserts/deletes and their
        // generated ids and joined_at timestamps are reflected in the response.
        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> ResourceNotFoundException.project(projectId));

        // A null ownerId means "not supplied" -> keep the current owner.
        Developer owner = request.ownerId() == null ? null : loadDeveloper(request.ownerId());

        if (request.projectTitle() != null || owner != null) {
            String title = request.projectTitle() != null
                    ? request.projectTitle()
                    : project.getProjectTitle();
            Long ownerId = owner != null ? owner.getId() : project.getProjectOwner().getId();
            requireTitleAvailable(title, ownerId, projectId);
        }

        List<Skill> techStack = resolveSkills(request.techStack());
        projectMapper.applyPatch(project, request, owner, techStack);

        // null members -> untouched; [] -> all memberships removed.
        if (request.members() != null) {
            syncMembers(project, request.members());
        }

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Developer loadDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> ResourceNotFoundException.developer(developerId));
    }

    /**
     * Same name-to-row resolution the developer module uses, so a skill means
     * the same Skill row whether it is attached to a developer or to a
     * project's tech stack.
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

    /**
     * Brings the project's membership rows in line with the requested list.
     *
     * Reconciled as a diff rather than delete-all-then-insert: a developer who
     * stays on the project keeps their membership row (and its joined_at), with
     * only the role updated. That preserves history and avoids tripping the
     * unique (developer_id, project_id) constraint by re-inserting a pair whose
     * delete has not flushed yet.
     */
    private void syncMembers(Project project, List<ProjectMemberRequest> requested) {
        if (requested == null) {
            return;
        }

        // Collapse the request first so one call cannot ask for the same
        // developer twice — the membership table is unique on that pair.
        Map<Long, ProjectMemberRole> wanted = new LinkedHashMap<>();
        for (ProjectMemberRequest member : requested) {
            if (member == null || member.developerId() == null) {
                continue;
            }
            if (wanted.containsKey(member.developerId())) {
                throw new DuplicateResourceException("Developer " + member.developerId()
                        + " is listed more than once in the member list");
            }
            wanted.put(member.developerId(),
                    member.role() == null ? ProjectMemberRole.MEMBER : member.role());
        }

        for (ProjectMember existing : new ArrayList<>(project.getMembers())) {
            Long developerId = existing.getDeveloper().getId();
            if (wanted.containsKey(developerId)) {
                existing.setRole(wanted.remove(developerId));   // retained, role refreshed
            } else {
                project.getMembers().remove(existing);
                projectMemberRepository.delete(existing);       // dropped
            }
        }

        for (Map.Entry<Long, ProjectMemberRole> entry : wanted.entrySet()) {
            Developer developer = loadDeveloper(entry.getKey());
            ProjectMember membership = new ProjectMember();
            membership.setDeveloper(developer);
            membership.setRole(entry.getValue());
            project.addMember(membership);
        }
    }

    /** One owner may not hold two projects with the same title. */
    private void requireTitleAvailable(String title, Long ownerId, Long projectId) {
        Optional<Project> existing =
                projectRepository.findByProjectTitleIgnoreCaseAndProjectOwner_Id(title, ownerId);
        if (existing.isPresent() && !existing.get().getProjectId().equals(projectId)) {
            throw new DuplicateResourceException("Developer " + ownerId
                    + " already owns a project titled '" + title + "'");
        }
    }
}
