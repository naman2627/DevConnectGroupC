package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperRefResponse;
import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.dto.skill.SkillResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between Project entities and the project DTO contracts.
 *
 * As with DeveloperMapper, related rows (the owning Developer, the shared Skill
 * rows, the member Developers) are resolved by the service through its
 * repositories and handed in already-loaded; the mapper only assigns them.
 */
@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    // ─── Request DTO -> entity ───────────────────────────────────

    public Project toEntity(CreateProjectRequest request, Developer owner, List<Skill> techStack) {
        Project project = new Project();
        project.setProjectTitle(request.projectTitle());
        project.setProjectDescription(request.projectDescription());
        project.setProjectOwner(owner);
        project.setSkills(request.skills());
        project.setTechStack(techStack);
        project.setGitHubUrl(request.gitHubUrl());
        return project;
    }

    /**
     * PUT semantics: overwrite every client-owned field, clearing the optional
     * ones the request omits. projectId and projectCreatedAt are preserved.
     * Member rows are handled by the service, which must delete the memberships
     * the new list drops.
     */
    public void applyFullUpdate(Project project,
                                UpdateProjectRequest request,
                                Developer owner,
                                List<Skill> techStack) {
        project.setProjectTitle(request.projectTitle());
        project.setProjectDescription(request.projectDescription());
        project.setProjectOwner(owner);
        project.setSkills(request.skills());
        project.setTechStack(techStack);
        project.setGitHubUrl(request.gitHubUrl());
    }

    /**
     * PATCH semantics: apply only what the client sent. A null owner means
     * "ownerId was absent, keep the current owner"; a null techStack means
     * "techStack was absent, keep the stored skills".
     */
    public void applyPatch(Project project,
                           PatchProjectRequest request,
                           Developer owner,
                           List<Skill> techStack) {
        if (request.projectTitle() != null) {
            project.setProjectTitle(request.projectTitle());
        }
        if (request.projectDescription() != null) {
            project.setProjectDescription(request.projectDescription());
        }
        if (owner != null) {
            project.setProjectOwner(owner);
        }
        if (request.skills() != null) {
            project.setSkills(request.skills());
        }
        if (techStack != null) {
            project.setTechStack(techStack);
        }
        if (request.gitHubUrl() != null) {
            project.setGitHubUrl(request.gitHubUrl());
        }
    }

    // ─── Entity -> response DTO ──────────────────────────────────

    public ProjectResponse toResponse(Project project) {
        if (project == null) {
            return null;
        }

        List<SkillResponse> techStack = new ArrayList<>();
        if (project.getTechStack() != null) {
            for (Skill skill : project.getTechStack()) {
                techStack.add(SkillResponse.from(skill));
            }
        }

        List<ProjectMemberResponse> members = new ArrayList<>();
        if (project.getMembers() != null) {
            for (ProjectMember membership : project.getMembers()) {
                members.add(new ProjectMemberResponse(
                        membership.getId(),
                        developerMapper.toRef(membership.getDeveloper()),
                        membership.getRole(),
                        membership.getJoinedAt()
                ));
            }
        }

        DeveloperRefResponse owner = developerMapper.toRef(project.getProjectOwner());

        return new ProjectResponse(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getProjectDescription(),
                owner,
                new ArrayList<>(project.getSkills() == null ? List.of() : project.getSkills()),
                techStack,
                members,
                project.getGitHubUrl(),
                project.getProjectCreatedAt()
        );
    }

    public ProjectSummaryResponse toSummary(Project project) {
        if (project == null) {
            return null;
        }
        List<String> techStackNames = new ArrayList<>();
        if (project.getTechStack() != null) {
            for (Skill skill : project.getTechStack()) {
                techStackNames.add(skill.getName());
            }
        }
        Developer owner = project.getProjectOwner();
        return new ProjectSummaryResponse(
                project.getProjectId(),
                project.getProjectTitle(),
                owner == null ? null : owner.getId(),
                owner == null ? null : owner.getName(),
                new ArrayList<>(project.getSkills() == null ? List.of() : project.getSkills()),
                techStackNames,
                project.getGitHubUrl()
        );
    }

    public List<ProjectSummaryResponse> toSummaries(List<Project> projects) {
        List<ProjectSummaryResponse> summaries = new ArrayList<>();
        if (projects != null) {
            for (Project project : projects) {
                summaries.add(toSummary(project));
            }
        }
        return summaries;
    }

    public ProjectRefResponse toRef(Project project) {
        if (project == null) {
            return null;
        }
        return new ProjectRefResponse(project.getProjectId(), project.getProjectTitle());
    }
}
